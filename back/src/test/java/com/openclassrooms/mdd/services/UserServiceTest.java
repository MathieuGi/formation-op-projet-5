package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.RegisterRequest;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void save_shouldSaveUserWithEncodedPassword_whenEmailAndUsernameAreAvailable() {
        RegisterRequest request = registerRequest();
        User savedUser = new User("test-user", "test@example.com", "encoded-password");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User result = userService.save(request, "encoded-password");

        assertThat(result).isSameAs(savedUser);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getUsername()).isEqualTo(request.getUsername());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo(request.getEmail());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
    }

    @Test
    void save_shouldThrow_whenEmailAlreadyExists() {
        RegisterRequest request = registerRequest();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> userService.save(request, "encoded-password"))
                .isInstanceOf(EntityExistsException.class)
                .hasMessage("This email already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void save_shouldThrow_whenUsernameAlreadyExists() {
        RegisterRequest request = registerRequest();
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

        assertThatThrownBy(() -> userService.save(request, "encoded-password"))
                .isInstanceOf(EntityExistsException.class)
                .hasMessage("This username already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loadUserByUsernameOrEmail_shouldReturnUser_whenIdentifierExists() {
        User user = new User("test-user", "test@example.com", "encoded-password");
        when(userRepository.findByUsernameOrEmail("test-user", "test-user")).thenReturn(Optional.of(user));

        User result = userService.loadUserByUsernameOrEmail("test-user");

        assertThat(result).isSameAs(user);
    }

    @Test
    void loadUserByUsernameOrEmail_shouldThrow_whenIdentifierDoesNotExist() {
        when(userRepository.findByUsernameOrEmail("missing", "missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsernameOrEmail("missing"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found: missing");
    }

    @Test
    void loadUserByUsername_shouldReturnUser_whenUsernameExists() {
        User user = new User("test-user", "test@example.com", "encoded-password");
        when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));

        User result = userService.loadUserByUsername("test-user");

        assertThat(result).isSameAs(user);
    }

    @Test
    void loadUserByUsername_shouldThrow_whenUsernameDoesNotExist() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found: missing");
    }

    private RegisterRequest registerRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("test-user");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        return request;
    }
}
