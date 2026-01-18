package com.tuiasi.pos.idmservice.persistence.domain.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ValidationResponseDto {
    private boolean valid;
    private boolean expired;
    private Long userId;
    private String role;
    private String message;
}
