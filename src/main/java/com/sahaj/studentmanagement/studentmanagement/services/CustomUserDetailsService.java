package com.sahaj.studentmanagement.studentmanagement.services;

import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("----------------------------------------------");
        System.out.println("🔍 LOGIN ATTEMPT: " + email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    System.out.println("❌ USER NOT FOUND: " + email);
                    return new UsernameNotFoundException("User not found");
                });

        System.out.println("✅ USER FOUND! ROLE: " + user.getRole());
        System.out.println("📍 PASSWORD HASH IN DB: " + user.getPassword());
        System.out.println("----------------------------------------------");

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                Collections.singleton(new SimpleGrantedAuthority(user.getRole()))
        );
    }
}