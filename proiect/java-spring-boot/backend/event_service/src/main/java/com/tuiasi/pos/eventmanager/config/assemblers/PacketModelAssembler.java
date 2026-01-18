package com.tuiasi.pos.eventmanager.config.assemblers;

import com.tuiasi.pos.eventmanager.controllers.PacketController;
import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Configuration
public class PacketModelAssembler implements RepresentationModelAssembler<PacketDto, EntityModel<PacketDto>>
{
    @Override
    public EntityModel<PacketDto> toModel(PacketDto packet) {

        EntityModel<PacketDto> packetModel = EntityModel.of(packet);

        packetModel.add(linkTo(methodOn(PacketController.class)
                .getPacket(packet.getPacketId()))
                .withSelfRel());

        packetModel.add(linkTo(methodOn(PacketController.class)
                .getAllPackets())
                .withRel(IanaLinkRelations.COLLECTION));

        return packetModel;
    }

    @Override
    public CollectionModel<EntityModel<PacketDto>> toCollectionModel(Iterable<? extends PacketDto> dtos) {
        List<EntityModel<PacketDto>> models =
                StreamSupport.stream(dtos.spliterator(), false)
                        .map(this::toModel)
                        .collect(Collectors.toList());

        return CollectionModel.of(
                models,
                linkTo(methodOn(PacketController.class)
                        .getAllPackets())
                        .withSelfRel()
        );
    }

}
