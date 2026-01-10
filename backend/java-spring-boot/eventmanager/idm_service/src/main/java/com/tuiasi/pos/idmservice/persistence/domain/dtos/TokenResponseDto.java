package com.tuiasi.pos.idmservice.persistence.domain.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TokenResponseDto {
    private String token;
    private boolean success;
    private String message;
}
