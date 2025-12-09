package com.tuiasi.pos.eventmanager;

import lombok.*;

@Getter
@AllArgsConstructor
public class ApiResponse<T> {
    private String message;
    private T data;
}
