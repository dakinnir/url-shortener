package com.dakinnir.authservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Builder
public class LoginRequest {
    @NonNull
    private String email;
    @NonNull
    private String password;
}
