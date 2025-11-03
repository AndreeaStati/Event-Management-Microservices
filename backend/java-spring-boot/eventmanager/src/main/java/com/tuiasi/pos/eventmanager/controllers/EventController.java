package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/event-manager/")   // Adaugă prefixul pentru toate endpoint-urile
public class EventController {

    private final EventService eventService;
    private final Mapper<EventEntity, EventDto> eventMapper;

    @Autowired
    public EventController(EventService eventService, Mapper<EventEntity, EventDto> eventMapper){
        this.eventService = eventService;
        this.eventMapper = eventMapper;
    }

    @PostMapping(path="/events")
    public ResponseEntity<Object> createEvent(@RequestBody EventDto eventDto) {

        // Validare payload obligatoriu
        if (eventDto.getName() == null || eventDto.getName().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Event name is required");
            return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY); // 422
        }

        //  Vrificare unicitate nume eveniment
        if (eventService.existsByName(eventDto.getName())) {
            Map<String, Object> conflictResponse = new HashMap<>();
            conflictResponse.put("status", "error");
            conflictResponse.put("message", "An event with this name already exists");
            return new ResponseEntity<>(conflictResponse, HttpStatus.CONFLICT); // 409
        }

        //  Mapare DTO -> Entity
        EventEntity eventEntity = eventMapper.mapFrom(eventDto);

        //  Salvare in baza de date
        EventEntity savedEvent = eventService.createEvent(eventEntity);

        //  Pregatire raspuns detaliat
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Event created successfully");
        response.put("event", eventMapper.mapTo(savedEvent));

        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201
    }


    @GetMapping(path="/events")
    public List<EventDto> getAllEvents() {
        List<EventEntity> eventEntities = eventService.findAll();
        return eventEntities.stream()
                .map(eventMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping(path="events/{eventId}")
    public ResponseEntity<EventDto>  getEvent(@PathVariable("eventId") Integer eventId){
        Optional<EventEntity> foundEvent = eventService.findById(eventId);

        if (foundEvent.isPresent())
        {
            EventDto eventDto = eventMapper.mapTo(foundEvent.get());

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Event found successfully");
            response.put("data", eventDto);

            return new ResponseEntity<>(eventDto, HttpStatus.OK);
        }
        else {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("meesage", "Event not found with ID " + eventId);

            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping(path="/events/{eventId}")
    public ResponseEntity<Object> deleteEvent(@PathVariable Integer eventId) {
        Optional<EventEntity> foundEvent = eventService.findById(eventId);

        if (foundEvent.isEmpty()) {
            // Resursa nu exista
            Map<String, Object> notFoundResponse = new HashMap<>();
            notFoundResponse.put("status", "error");
            notFoundResponse.put("message", "Event not found with ID " + eventId);
            return new ResponseEntity<>(notFoundResponse, HttpStatus.NOT_FOUND);
        }

        // Resursa exista
        EventDto eventDto = eventMapper.mapTo(foundEvent.get());

        eventService.deleteById(eventId);

        // Raspuns detaliat
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Event deleted successfully");
        response.put("deletedEvent", eventDto);

        return new ResponseEntity<>(response, HttpStatus.OK); // sau 204 No Content fara corp de mesaj
    }



}
