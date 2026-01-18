// În client-service - pentru răspunsul de la event-manager
package com.tuiasi.pos.clientservice.domain.dtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String message;
    private T data;
}