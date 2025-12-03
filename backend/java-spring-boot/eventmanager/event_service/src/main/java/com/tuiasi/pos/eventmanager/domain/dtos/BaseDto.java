package com.tuiasi.pos.eventmanager.domain.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.Map;

@Data
public abstract class BaseDto {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    protected Map<String, LinkDto> _links;
}
