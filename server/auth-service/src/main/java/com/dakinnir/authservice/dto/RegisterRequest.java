package com.dakinnir.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import lombok.*;

@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Builder
public class RegisterRequest {
    @NonNull
    @Email(message = "Email should be valid", regexp = "^[A-Za-z0-9+_.-]+@(.+)$")
    private String email;

    @NonNull
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
            message = "Password must be at least 8 characters long and contain upper and lower case letters and a number"
    )
    private String password;

}
