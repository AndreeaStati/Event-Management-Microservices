package com.tuiasi.pos.eventmanager.domain.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Data
@Schema(description = "Base DTO containing HATEOAS links")
public abstract class BaseDto {

    @Schema(
            description = "HATEOAS links related to the resource",
            example = """
        {
          "self": { "href": "/api/event-manager/events/1", "type": "GET" },
          "tickets": { "href": "/api/event-manager/events/1/tickets", "type": "GET" }
        }
        """
    )
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    protected Map<String, LinkDto> _links;
}
