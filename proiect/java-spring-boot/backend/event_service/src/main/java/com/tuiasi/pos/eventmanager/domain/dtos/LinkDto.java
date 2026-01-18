package com.tuiasi.pos.eventmanager.domain.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Hypermedia link representation (HATEOAS)")
public class LinkDto {

    @Schema(
            description = "Target URL of the link",
            example = "/api/event-manager/events/1"
    )
    private String href;

    @Schema(
            description = "Type of the link relation",
            example = "self"
    )
    private String type;
}
