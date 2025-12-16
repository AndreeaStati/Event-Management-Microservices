package com.tuiasi.pos.eventmanager;

import lombok.*;

@Getter
@AllArgsConstructor
public class ApiResult<T> {
    private String message;
    private T data;
}
