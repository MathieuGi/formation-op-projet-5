package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.RegisterRequest;
import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.exceptions.BadRequestException;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("UserServiceTest")
@DisplayName("User service")
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Nested
    @Tag("UserSave")
    @DisplayName("Test user save")
    class UserSave {
        @Test
        @DisplayName("Save should store the user with the encoded password")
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
        @DisplayName("Save should throw when email already exists")
        void save_shouldThrow_whenEmailAlreadyExists() {
            RegisterRequest request = registerRequest();
            when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

            assertThatThrownBy(() -> userService.save(request, "encoded-password"))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("This email already exists");

            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("Save should throw when username already exists")
        void save_shouldThrow_whenUsernameAlreadyExists() {
            RegisterRequest request = registerRequest();
            when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
            when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

            assertThatThrownBy(() -> userService.save(request, "encoded-password"))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("This username already exists");

            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @Tag("UserLoadByUsernameOrEmail")
    @DisplayName("Test user load by username or email")
    class UserLoadByUsernameOrEmail {
        @Test
        @DisplayName("Load should return the user when identifier exists")
        void loadUserByUsernameOrEmail_shouldReturnUser_whenIdentifierExists() {
            User user = new User("test-user", "test@example.com", "encoded-password");
            when(userRepository.findByUsernameOrEmail("test-user", "test-user")).thenReturn(Optional.of(user));

            User result = userService.loadUserByUsernameOrEmail("test-user");

            assertThat(result).isSameAs(user);
        }

        @Test
        @DisplayName("Load should throw when identifier does not exist")
        void loadUserByUsernameOrEmail_shouldThrow_whenIdentifierDoesNotExist() {
            when(userRepository.findByUsernameOrEmail("missing", "missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.loadUserByUsernameOrEmail("missing"))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("User not found: missing");
        }
    }

    @Nested
    @Tag("UserLoadByUsername")
    @DisplayName("Test user load by username")
    class UserLoadByUsername {
        @Test
        @DisplayName("Load should return the user when username exists")
        void loadUserByUsername_shouldReturnUser_whenUsernameExists() {
            User user = new User("test-user", "test@example.com", "encoded-password");
            when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));

            User result = userService.loadUserByUsername("test-user");

            assertThat(result).isSameAs(user);
        }

        @Test
        @DisplayName("Load should throw when username does not exist")
        void loadUserByUsername_shouldThrow_whenUsernameDoesNotExist() {
            when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.loadUserByUsername("missing"))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("User not found: missing");
        }
    }

    @Nested
    @Tag("UserMe")
    @DisplayName("Test current user lookup")
    class UserMe {
        @Test
        @DisplayName("Me should return the authenticated user")
        void me_shouldReturnAuthenticatedUser() {
            Authentication authentication = mock(Authentication.class);
            User user = new User("test-user", "test@example.com", "encoded-password");
            when(authentication.getName()).thenReturn("test-user");
            when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User result = userService.me();

            assertThat(result).isSameAs(user);
            verify(userRepository).findByUsername("test-user");
        }

        @Test
        @DisplayName("Me should return null when authentication is missing")
        void me_shouldReturnNull_whenAuthenticationIsMissing() {
            SecurityContextHolder.clearContext();

            User result = userService.me();

            assertThat(result).isNull();
            verifyNoInteractions(userRepository);
        }

        @Test
        @DisplayName("Me should return null for an anonymous user")
        void me_shouldReturnNull_whenAuthenticationIsAnonymous() {
            Authentication authentication = new AnonymousAuthenticationToken(
                    "test-key",
                    "anonymousUser",
                    List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User result = userService.me();

            assertThat(result).isNull();
            verifyNoInteractions(userRepository);
        }

        @Test
        @DisplayName("Me should throw when authenticated user does not exist")
        void me_shouldThrow_whenAuthenticatedUserDoesNotExist() {
            Authentication authentication = mock(Authentication.class);
            when(authentication.getName()).thenReturn("missing");
            when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            assertThatThrownBy(() -> userService.me())
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("This user doesn't exist");
        }
    }

    @Nested
    @Tag("UserUpdate")
    @DisplayName("Update current user")
    class UserUpdate {
        @Test
        @DisplayName("Update should encode the password and save the current user")
        void updateMe_shouldSaveUpdatedUser() {
            User user = new User("test-user", "test@example.com", "old-password");
            user.setId(7);
            UserRequest request = new UserRequest("new-user", "new@test.fr", "Password1!");
            Authentication authentication = mock(Authentication.class);
            when(authentication.getName()).thenReturn("test-user");
            when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));
            when(userRepository.existsByEmailAndIdNot("new@test.fr", 7)).thenReturn(false);
            when(userRepository.existsByUsernameAndIdNot("new-user", 7)).thenReturn(false);
            when(passwordEncoder.encode("Password1!")).thenReturn("encoded-password");
            when(userRepository.save(user)).thenReturn(user);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User result = userService.updateMe(request);

            assertThat(result).isSameAs(user);
            assertThat(user.getUsername()).isEqualTo("new-user");
            assertThat(user.getEmail()).isEqualTo("new@test.fr");
            assertThat(user.getPassword()).isEqualTo("encoded-password");
            verify(passwordEncoder).encode("Password1!");
            verify(userRepository).save(user);
        }

        @Test
        @DisplayName("Update should keep the existing password when the request password is blank")
        void updateMe_shouldKeepPassword_whenPasswordIsBlank() {
            User user = new User("test-user", "test@example.com", "encoded-current-password");
            user.setId(7);
            UserRequest request = new UserRequest("new-user", "new@test.fr", "  ");
            Authentication authentication = mock(Authentication.class);
            when(authentication.getName()).thenReturn("test-user");
            when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));
            when(userRepository.existsByEmailAndIdNot("new@test.fr", 7)).thenReturn(false);
            when(userRepository.existsByUsernameAndIdNot("new-user", 7)).thenReturn(false);
            when(userRepository.save(user)).thenReturn(user);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User result = userService.updateMe(request);

            assertThat(user.getUsername()).isEqualTo("new-user");
            assertThat(user.getEmail()).isEqualTo("new@test.fr");
            assertThat(result.getPassword()).isEqualTo("encoded-current-password");
            verifyNoInteractions(passwordEncoder);
        }

        @Test
        @DisplayName("Update should throw when the email belongs to another user")
        void updateMe_shouldThrow_whenEmailAlreadyExists() {
            User user = new User("test-user", "test@example.com", "old-password");
            user.setId(7);
            UserRequest request = new UserRequest("test-user", "other@test.fr", "Password1!");
            Authentication authentication = mock(Authentication.class);
            when(authentication.getName()).thenReturn("test-user");
            when(userRepository.findByUsername("test-user")).thenReturn(Optional.of(user));
            when(userRepository.existsByEmailAndIdNot("other@test.fr", 7)).thenReturn(true);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            assertThatThrownBy(() -> userService.updateMe(request))
                    .isInstanceOf(EntityExistsException.class)
                    .hasMessage("This email already exists");

            verifyNoInteractions(passwordEncoder);
            verify(userRepository, never()).save(any(User.class));
        }
    }

    private RegisterRequest registerRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("test-user");
        request.setEmail("test@example.com");
        request.setPassword("Password1!");
        return request;
    }
}
