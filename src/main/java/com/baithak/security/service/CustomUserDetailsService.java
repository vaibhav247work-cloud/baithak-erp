package com.baithak.security.service;

import com.baithak.common.exception.ResourceNotFoundException;
import com.baithak.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom UserDetailsService — loads by email (used as username).
 * Fetches roles + credential eagerly in one query for auth performance.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmailWithRolesAndCredential(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }
}
