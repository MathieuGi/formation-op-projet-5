package com.openclassrooms.mdd.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    @NotBlank
    @Size(min = 4, max = 25, message = "Username should be between 4 and 25 characters")
    @Pattern(regexp = "^[^@]+$", message = "Username must not contain @")
    private String username;

    @NotBlank
    @Size(max = 50, message = "Email shouldn't exceed 50 characters")
    @Email(message = "Invalid email format")
    private String email;

    @Size(max = 60, message = "Password shouldn't exceed 60 characters")
    @Pattern(regexp = "^(?:\\s*|(?=.{8,60}$)(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).+)$",
            message = "Le mot de passe doit contenir un chiffre, une minuscule, une majuscule et un caractère spécial")
    private String password;
}
