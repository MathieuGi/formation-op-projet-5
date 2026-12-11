package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.responses.UserResponse;
import com.openclassrooms.mdd.models.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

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

    }
}
