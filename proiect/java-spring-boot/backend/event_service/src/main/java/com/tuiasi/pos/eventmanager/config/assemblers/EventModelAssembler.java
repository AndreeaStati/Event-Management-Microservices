package com.tuiasi.pos.eventmanager.config.assemblers;

import com.tuiasi.pos.eventmanager.controllers.EventController;
import com.tuiasi.pos.eventmanager.domain.dtos.EventDto;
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
public class EventModelAssembler implements RepresentationModelAssembler<EventDto, EntityModel<EventDto>> {

    @Override
    public EntityModel<EventDto> toModel(EventDto event) {
        EntityModel<EventDto> eventModel = EntityModel.of(event);

        eventModel.add(linkTo(methodOn(EventController.class)
                .getEvent(event.getEventId()))
                .withSelfRel());

        eventModel.add(linkTo(methodOn(EventController.class)
                .getAllEvents(null, null))
                .withRel(IanaLinkRelations.COLLECTION));

        return eventModel;
    }

    public CollectionModel<EntityModel<EventDto>> toCollectionModel(
            Iterable<EventDto> dtos,
            String location,
            String name
    ) {
        List<EntityModel<EventDto>> models =
                StreamSupport.stream(dtos.spliterator(), false)
                        .map(this::toModel)
                        .collect(Collectors.toList());

        return CollectionModel.of(
                models,
                linkTo(methodOn(EventController.class)
                        .getAllEvents(location, name))
                        .withSelfRel()
        );
    }
}
