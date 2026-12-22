package com.example.identify.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    @NotBlank
    @Email(message = "Invalid email address")
    String email;

    @NotBlank
    String firstName;

    @NotBlank
    String lastName;

    @NotBlank
    String password;
}
