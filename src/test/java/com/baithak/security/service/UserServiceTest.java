package com.baithak.security.service;

import com.baithak.common.exception.BusinessException;
import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.security.entity.Role;
import com.baithak.security.entity.User;
import com.baithak.security.dto.UserResponse;
import com.baithak.security.repository.RoleRepository;
import com.baithak.security.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService — role assignment and revocation.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private User superAdminUser;
    private User targetUser;

    private Role adminRole;
    private Role superAdminRole;
    private Role sadsyaRole;
    private Role staffRole;

    @BeforeEach
    void setUp() {
        // --- Roles ---
        adminRole = new Role();
        adminRole.setRoleId(2);
        adminRole.setRoleName(Role.ADMIN);

        superAdminRole = new Role();
        superAdminRole.setRoleId(1);
        superAdminRole.setRoleName(Role.SUPER_ADMIN);

        sadsyaRole = new Role();
        sadsyaRole.setRoleId(4);
        sadsyaRole.setRoleName(Role.SADSYA);

        staffRole = new Role();
        staffRole.setRoleId(5);
        staffRole.setRoleName(Role.STAFF);

        // --- ADMIN user (current user for most tests) ---
        adminUser = new User();
        adminUser.setUserId(1);
        adminUser.setEmail("admin@baithak.com");
        adminUser.setFirstName("Admin");
        adminUser.setIsActive(true);
        adminUser.setRoles(new HashSet<>(Set.of(adminRole)));

        // --- SUPER_ADMIN user ---
        superAdminUser = new User();
        superAdminUser.setUserId(2);
        superAdminUser.setEmail("superadmin@baithak.com");
        superAdminUser.setFirstName("Super");
        superAdminUser.setIsActive(true);
        superAdminUser.setRoles(new HashSet<>(Set.of(superAdminRole, adminRole)));

        // --- Target user (a SADSYA member) ---
        targetUser = new User();
        targetUser.setUserId(10);
        targetUser.setEmail("member@baithak.com");
        targetUser.setFirstName("Member");
        targetUser.setIsActive(true);
        targetUser.setRoles(new HashSet<>(Set.of(sadsyaRole)));
    }

    // ─── assignRoles ─────────────────────────────────────────────────

    @Nested
    @DisplayName("assignRoles")
    class AssignRolesTests {

        @Test
        @DisplayName("ADMIN assigns STAFF role to SADSYA user — succeeds")
        void assignRoles_adminAssignsStaff_success() {
            Set<String> roleNames = Set.of(Role.STAFF);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));
            when(roleRepository.findByRoleNameIn(roleNames)).thenReturn(Set.of(staffRole));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse response = userService.assignRoles(10, roleNames, adminUser);

            assertNotNull(response);
            assertTrue(response.roles().contains(Role.STAFF));
            assertTrue(response.roles().contains(Role.SADSYA));
            verify(userRepository).save(any(User.class));
        }

        @Test
        @DisplayName("SUPER_ADMIN assigns SUPER_ADMIN role — succeeds")
        void assignRoles_superAdminAssignsSuperAdmin_success() {
            Set<String> roleNames = Set.of(Role.SUPER_ADMIN);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));
            when(roleRepository.findByRoleNameIn(roleNames)).thenReturn(Set.of(superAdminRole));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse response = userService.assignRoles(10, roleNames, superAdminUser);

            assertNotNull(response);
            assertTrue(response.roles().contains(Role.SUPER_ADMIN));
        }

        @Test
        @DisplayName("ADMIN tries to assign SUPER_ADMIN role — forbidden")
        void assignRoles_adminAssignsSuperAdmin_forbidden() {
            Set<String> roleNames = Set.of(Role.SUPER_ADMIN);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.assignRoles(10, roleNames, adminUser));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
            assertTrue(ex.getMessage().contains("SUPER_ADMIN"));
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("ADMIN tries to modify SUPER_ADMIN user's roles — forbidden")
        void assignRoles_adminModifiesSuperAdminUser_forbidden() {
            // Target user is a SUPER_ADMIN
            User superAdminTarget = new User();
            superAdminTarget.setUserId(20);
            superAdminTarget.setEmail("sa@baithak.com");
            superAdminTarget.setFirstName("SA");
            superAdminTarget.setIsActive(true);
            superAdminTarget.setRoles(new HashSet<>(Set.of(superAdminRole)));

            Set<String> roleNames = Set.of(Role.STAFF);
            when(userRepository.findById(20)).thenReturn(Optional.of(superAdminTarget));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.assignRoles(20, roleNames, adminUser));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
            assertTrue(ex.getMessage().contains("SUPER_ADMIN"));
        }

        @Test
        @DisplayName("cannot modify your own roles — bad request")
        void assignRoles_selfModification_badRequest() {
            Set<String> roleNames = Set.of(Role.STAFF);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.assignRoles(1, roleNames, adminUser));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
            assertTrue(ex.getMessage().contains("own roles"));
        }

        @Test
        @DisplayName("invalid role name — bad request")
        void assignRoles_invalidRole_badRequest() {
            Set<String> roleNames = Set.of("NONEXISTENT_ROLE");
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));
            when(roleRepository.findByRoleNameIn(roleNames)).thenReturn(Set.of()); // empty — not found

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.assignRoles(10, roleNames, adminUser));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
            assertTrue(ex.getMessage().contains("invalid role"));
        }

        @Test
        @DisplayName("user not found — 404")
        void assignRoles_userNotFound_404() {
            Set<String> roleNames = Set.of(Role.STAFF);
            when(userRepository.findById(999)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> userService.assignRoles(999, roleNames, adminUser));
        }
    }

    // ─── revokeRoles ─────────────────────────────────────────────────

    @Nested
    @DisplayName("revokeRoles")
    class RevokeRolesTests {

        @Test
        @DisplayName("ADMIN revokes SADSYA role (user has SADSYA + STAFF) — succeeds")
        void revokeRoles_adminRevokes_success() {
            // Give target user two roles so one remains after revocation
            targetUser.setRoles(new HashSet<>(Set.of(sadsyaRole, staffRole)));

            Set<String> roleNames = Set.of(Role.SADSYA);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse response = userService.revokeRoles(10, roleNames, adminUser);

            assertNotNull(response);
            assertFalse(response.roles().contains(Role.SADSYA));
            assertTrue(response.roles().contains(Role.STAFF));
        }

        @Test
        @DisplayName("SUPER_ADMIN revokes SUPER_ADMIN role — succeeds")
        void revokeRoles_superAdminRevokesSuperAdmin_success() {
            // Target has SUPER_ADMIN + ADMIN
            User target = new User();
            target.setUserId(30);
            target.setEmail("other-sa@baithak.com");
            target.setFirstName("OtherSA");
            target.setIsActive(true);
            target.setRoles(new HashSet<>(Set.of(superAdminRole, adminRole)));

            Set<String> roleNames = Set.of(Role.SUPER_ADMIN);
            when(userRepository.findById(30)).thenReturn(Optional.of(target));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse response = userService.revokeRoles(30, roleNames, superAdminUser);

            assertFalse(response.roles().contains(Role.SUPER_ADMIN));
            assertTrue(response.roles().contains(Role.ADMIN));
        }

        @Test
        @DisplayName("ADMIN tries to revoke SUPER_ADMIN role — forbidden")
        void revokeRoles_adminRevokesSuperAdmin_forbidden() {
            User target = new User();
            target.setUserId(30);
            target.setEmail("sa@baithak.com");
            target.setFirstName("SA");
            target.setIsActive(true);
            target.setRoles(new HashSet<>(Set.of(superAdminRole, adminRole)));

            Set<String> roleNames = Set.of(Role.SUPER_ADMIN);
            when(userRepository.findById(30)).thenReturn(Optional.of(target));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.revokeRoles(30, roleNames, adminUser));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        }

        @Test
        @DisplayName("ADMIN tries to modify SUPER_ADMIN user — forbidden")
        void revokeRoles_adminModifiesSuperAdminUser_forbidden() {
            User target = new User();
            target.setUserId(30);
            target.setEmail("sa@baithak.com");
            target.setFirstName("SA");
            target.setIsActive(true);
            target.setRoles(new HashSet<>(Set.of(superAdminRole, adminRole)));

            Set<String> roleNames = Set.of(Role.ADMIN); // trying to remove ADMIN from a SUPER_ADMIN user
            when(userRepository.findById(30)).thenReturn(Optional.of(target));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.revokeRoles(30, roleNames, adminUser));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
            assertTrue(ex.getMessage().contains("SUPER_ADMIN"));
        }

        @Test
        @DisplayName("cannot revoke all roles — at least one must remain")
        void revokeRoles_revokeAll_badRequest() {
            // Target user has only SADSYA
            Set<String> roleNames = Set.of(Role.SADSYA);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.revokeRoles(10, roleNames, adminUser));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
            assertTrue(ex.getMessage().contains("at least one role"));
        }

        @Test
        @DisplayName("revoke role user doesn't have — bad request")
        void revokeRoles_userDoesNotHaveRole_badRequest() {
            // Target has only SADSYA, trying to revoke STAFF
            Set<String> roleNames = Set.of(Role.STAFF);
            when(userRepository.findById(10)).thenReturn(Optional.of(targetUser));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.revokeRoles(10, roleNames, adminUser));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
            assertTrue(ex.getMessage().contains("does not have roles"));
        }

        @Test
        @DisplayName("cannot modify your own roles — bad request")
        void revokeRoles_selfModification_badRequest() {
            Set<String> roleNames = Set.of(Role.ADMIN);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> userService.revokeRoles(1, roleNames, adminUser));

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
            assertTrue(ex.getMessage().contains("own roles"));
        }

        @Test
        @DisplayName("user not found — 404")
        void revokeRoles_userNotFound_404() {
            Set<String> roleNames = Set.of(Role.STAFF);
            when(userRepository.findById(999)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> userService.revokeRoles(999, roleNames, adminUser));
        }
    }
}
