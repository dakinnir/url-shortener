package com.dakinnir.authservice.dao;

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
