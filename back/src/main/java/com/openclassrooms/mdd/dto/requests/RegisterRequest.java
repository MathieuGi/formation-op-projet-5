package com.openclassrooms.mdd.dto.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    @Size(max = 50, message = "Email shouldn't exceed 50 characters")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank
    @Size(min = 4, max = 25, message = "Username should be between 4 and 25 characters")
    @Pattern(regexp = "^[^@]+$", message = "Username must not contain @")
    private String username;

    @NotBlank(message = "Password shouldn't be empty")
    @Size(min = 8, max = 60, message = "Password should be between 8 and 60 characters")
    @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s]).+$",
            message = "Le mot de passe doit contenir un chiffre, une minuscule, une majuscule et un caractère spécial")
    private String password;
}
