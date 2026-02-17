package com.baithak.security.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Role entity — lookup table for user roles.
 * Roles: SUPER_ADMIN, ADMIN, NIRUPANKARTE, SADSYA, STAFF
 */
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Integer roleId;

    @Column(name = "role_name", nullable = false, unique = true, length = 50)
    private String roleName;

    // Constants for role names
    public static final String SUPER_ADMIN = "SUPER_ADMIN";
    public static final String ADMIN = "ADMIN";
    public static final String NIRUPANKARTE = "NIRUPANKARTE";
    public static final String SADSYA = "SADSYA";
    public static final String STAFF = "STAFF";
}
