package com.FinTrack.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponseDTO {

    private String token;
    private String email;
    private String fullName;
}