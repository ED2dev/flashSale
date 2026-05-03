package com.flashsale.system.security.service;

import com.flashsale.system.users.enity.UserEntity;
import com.flashsale.system.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepo;

    public UserDetails loadUserByUsername(String input){
        UserEntity user = userRepo.findByEmail(input)
//                .or(() -> userRepo.findByUsername(input))
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + input
                ));
        // Thêm dòng này để debug
        System.out.println(">>> passwordHash: " + user.getPasswordHash());
        return User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
