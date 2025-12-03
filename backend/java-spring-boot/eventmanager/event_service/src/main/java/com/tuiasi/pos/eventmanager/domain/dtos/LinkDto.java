package com.tuiasi.pos.eventmanager.domain.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LinkDto {
    private String href;
    private String type;
}
