package com.tuiasi.pos.eventmanager.config.assemblers;

import com.tuiasi.pos.eventmanager.controllers.EventController;
import com.tuiasi.pos.eventmanager.controllers.EventPacketController;
import com.tuiasi.pos.eventmanager.controllers.PacketController;
import com.tuiasi.pos.eventmanager.domain.dtos.EventPacketDto;

import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Configuration
public class EventPacketModelAssembler implements RepresentationModelAssembler<EventPacketDto, EntityModel<EventPacketDto>> {


    @Override
    public EntityModel<EventPacketDto> toModel(EventPacketDto eventPacket) {

        EntityModel<EventPacketDto> eventPacketModel = EntityModel.of(eventPacket);

        if (eventPacket.getEventId() != null){
            eventPacketModel.add(linkTo(methodOn(EventController.class)
                    .getEvent(eventPacket.getEventId()))
                    .withRel("event"));
        }

        if (eventPacket.getPacketId() != null){
            eventPacketModel.add(linkTo(methodOn(PacketController.class)
                    .getPacket(eventPacket.getPacketId()))
                    .withRel("packet"));
        }

        eventPacketModel.add(linkTo(
                methodOn(EventPacketController.class)
                        .getAllEventPackets(0, 10))
                .withRel(IanaLinkRelations.COLLECTION));


        return eventPacketModel;
    }
}
