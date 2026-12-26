package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.exceptions.BadRequestException;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User save(RegisterRequest registerRequest, String encodedPassword) {
        log.info("Starting user registration");
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("EMAIL_EXISTS", "This email already exists");
        } else if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BadRequestException("USERNAME_EXISTS", "This username already exists");
        }

        User user = new User(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                encodedPassword
        );

        User savedUser = userRepository.save(user);
        log.info("User registration completed");
        return savedUser;
    }

    /**
     * Updates the profile of the currently authenticated user.
     * The password is re-encoded only when a new value is provided.
     *
     * @param request updated profile details
     * @return the updated user
     * @throws jakarta.persistence.EntityExistsException
     * if the email address or username is already used
     */
    @Transactional
    public User updateMe(UserRequest request) {
        log.info("Starting current user profile update");
        User user = me();

        if (!user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())) {
            throw new EntityExistsException("This email already exists");
        }
        if (!user.getUsername().equals(request.getUsername())
                && userRepository.existsByUsernameAndIdNot(request.getUsername(), user.getId())) {
            throw new EntityExistsException("This username already exists");
        }

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User savedUser = userRepository.save(user);
        log.info("Current user profile update completed");
        return savedUser;
    }

    /**
     * Retrieves the currently authenticated user from the Spring Security context.
     *
     * @return the current user, or {@code null} if no user is authenticated
     */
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
