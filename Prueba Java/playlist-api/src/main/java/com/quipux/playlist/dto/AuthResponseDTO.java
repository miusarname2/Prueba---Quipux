package com.quipux.playlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

    private String token;
    private String type;
    private String username;

    public AuthResponseDTO(String token, String username) {
        this.token = token;
        this.type = "Bearer";
        this.username = username;
    }
}
