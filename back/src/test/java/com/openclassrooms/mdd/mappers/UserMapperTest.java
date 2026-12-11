package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.requests.UserRequest;
import com.openclassrooms.mdd.dto.responses.UserResponse;
import com.openclassrooms.mdd.models.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("UserMapperTest")
@DisplayName("User mapper")
class UserMapperTest {
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Nested
    @Tag("UserMapping")
    @DisplayName("Map users")
    class UserMapping {
        @Test
        @DisplayName("Mapping a user should omit the password from the response")
        void toDto_shouldMapPublicUserFields() {
            User user = new User("username", "email@test.fr", "encoded-password");

            UserResponse response = userMapper.toDto(user);

            assertThat(response.getUsername()).isEqualTo("username");
            assertThat(response.getEmail()).isEqualTo("email@test.fr");
        }

        @Test
        @DisplayName("Mapping a request should use the encoded password")
        void toEntity_shouldUseEncodedPassword() {
            UserRequest request = new UserRequest("username", "email@test.fr", "plain-password");

            User user = userMapper.toEntity(request, "encoded-password");

            assertThat(user.getUsername()).isEqualTo("username");
            assertThat(user.getEmail()).isEqualTo("email@test.fr");
            assertThat(user.getPassword()).isEqualTo("encoded-password");
        }

        @Test
        @DisplayName("Updating a user should preserve its ID and relationships")
        void updateEntity_shouldPreserveIdAndRelationships() {
            User user = new User("old-user", "old@test.fr", "encoded-current-password");
            user.setId(5);
            user.setTopics(new ArrayList<>(List.of()));
            UserRequest request = new UserRequest("username", "email@test.fr", "");

            userMapper.updateEntity(request, user);

            assertThat(user.getId()).isEqualTo(5);
            assertThat(user.getUsername()).isEqualTo("username");
            assertThat(user.getEmail()).isEqualTo("email@test.fr");
            assertThat(user.getPassword()).isEqualTo("encoded-current-password");
            assertThat(user.getTopics()).isEmpty();
        }
    }
}
