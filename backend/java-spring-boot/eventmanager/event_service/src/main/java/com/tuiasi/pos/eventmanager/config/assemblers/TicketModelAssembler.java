package com.tuiasi.pos.eventmanager.config.assemblers;

import com.tuiasi.pos.eventmanager.controllers.EventController;
import com.tuiasi.pos.eventmanager.controllers.PacketController;
import com.tuiasi.pos.eventmanager.controllers.TicketController;
import com.tuiasi.pos.eventmanager.domain.dtos.TicketDto;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Configuration
public class TicketModelAssembler implements RepresentationModelAssembler<TicketDto, EntityModel<TicketDto>> {

    @Override
    public EntityModel<TicketDto> toModel(TicketDto ticket) {

        EntityModel<TicketDto> ticketModel = EntityModel.of(ticket);

        if (ticket.getPacketId() != null){
            ticketModel.add(linkTo(methodOn(PacketController.class)
                    .getPacket(ticket.getPacketId()))
                    .withRel("packet"));
        }

        if (ticket.getEventId() != null){
            ticketModel.add(linkTo(methodOn(EventController.class)
                    .getEvent(ticket.getEventId()))
                    .withRel("event"));
        }

        ticketModel.add(linkTo(methodOn(TicketController.class)
                .getTicket(ticket.getTicketCode()))
                .withSelfRel());

        ticketModel.add(linkTo(methodOn(TicketController.class)
                .getAllTickets())
                .withRel(IanaLinkRelations.COLLECTION));

        return ticketModel;
    }
}
