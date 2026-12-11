package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;

    @Transactional
    public User save(RegisterRequest registerRequest, String encodedPassword) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new EntityExistsException("This email already exists");
        } else if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new EntityExistsException("This username already exists");
        }

        User user = new User(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                encodedPassword
        );

        return userRepository.save(user);
    }

    public User me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        String currentUsername = authentication.getName();
        return userRepository.findByUsername(currentUsername).orElseThrow(
                () -> new UsernameNotFoundException("This user doesn't exist")
        );
    }

    public User loadUserByUsernameOrEmail(String identifier) throws UsernameNotFoundException {
        return userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + identifier));
    }

    @Override
    public User loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

}
