package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventDTO;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.services.EventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/event-manager")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService){
        this.eventService = eventService;
    }

    @GetMapping(path="/events")
    public List<EventEntity> getAllEvents() {
        return eventService.findAll();
    }

    @GetMapping(path="events/{eventId}")
    public ResponseEntity<EventEntity>  getEventById(@PathVariable Integer eventId){
        Optional<EventEntity> foundEvent = eventService.findById(eventId);
        if (foundEvent.isPresent()){
            return ResponseEntity.ok(foundEvent.get());
        }
        else{
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping(path="/events")
    public EventEntity createEvent(@RequestBody EventEntity eventEntity){
        return eventService.createEvent(eventEntity);
    }

    @DeleteMapping(path="/events/{eventId}")
    public ResponseEntity<String> deleteEvent(@PathVariable Integer eventId) {
        Optional<EventEntity> foundEvent = eventService.findById(eventId);

        // 404 - NOT FOUND
        if (foundEvent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Evenimentul cu ID " + eventId + " nu exista.");
        }

        // 200 OK sau 202 Accepted
        boolean asyncDelete = false;
        if (asyncDelete) {
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body("Cererea de stergere a evenimentului cu ID " + eventId + " a fost acceptata si va fi procesata ulterior.");
        }

        // stergere efectiva
        EventEntity deletedEvent = foundEvent.get();
        eventService.deleteById(eventId);
        return ResponseEntity.status(HttpStatus.OK)
                .body("Evenimentul sters: " + deletedEvent.toString());
    }


}
