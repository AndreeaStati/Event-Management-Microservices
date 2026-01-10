package com.tuiasi.pos.clientservice.domain.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Client profile data")
public class ClientDto {

    @Schema(description = "Client unique identifier", example = "64f1a2c9a0b12345")
    private String id;

    @Schema(description = "Client email address", example = "user@email.com")
    private String email;

    @Schema(description = "Client first name", example = "Ana")
    @JsonProperty("first_name")
    private String firstName;

    @Schema(description = "Client last name", example = "Popescu")
    @JsonProperty("last_name")
    private String lastName;

    @Schema(description = "Client social media links")
    @JsonProperty("social_links")
    private Map<String, String> socialLinks;

    @Schema(description = "Tickets owned by the client")
    private List<TicketInfoDto> tickets;
}
