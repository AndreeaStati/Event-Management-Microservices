package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.EventDTO;
import com.tuiasi.pos.eventmanager.domain.dto.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.EventEntity;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.PacketService;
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
@RequestMapping("/api/event-manager/")
public class PacketController {

    private final PacketService packetService;
    private final Mapper<PacketEntity, PacketDto> packetMapper;

    @Autowired
    public PacketController(PacketService packetService, Mapper<PacketEntity, PacketDto> packetMapper){
        this.packetService = packetService;
        this.packetMapper = packetMapper;
    }

    @PostMapping(path="/packets")
    public ResponseEntity<Object> createPacket(@RequestBody PacketDto packetDto) {

        // Validare payload obligatoriu
        if (packetDto.getName() == null || packetDto.getName().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Packet name is required");
            return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY); // 422
        }

        //  Vrificare unicitate nume eveniment
        if (packetService.existsByName(packetDto.getName())) {
            Map<String, Object> conflictResponse = new HashMap<>();
            conflictResponse.put("status", "error");
            conflictResponse.put("message", "A packet with this name already exists");
            return new ResponseEntity<>(conflictResponse, HttpStatus.CONFLICT); // 409
        }

        //  Mapare DTO -> Entity
        PacketEntity packetEntity = packetMapper.mapFrom(packetDto);

        //  Salvare in baza de date
        PacketEntity savedPacket = packetService.createPacket(packetEntity);

        //  Pregatire raspuns detaliat
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Packet created successfully");
        response.put("event", packetMapper.mapTo(savedPacket));

        return new ResponseEntity<>(response, HttpStatus.CREATED); // 201
    }

    @GetMapping(path = "/packets")
    public List<PacketDto> getAllPackets()
    {
        List<PacketEntity> packetEntities = packetService.findAll();

        return packetEntities.stream()
                .map(packetMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping(path = "/packets/{packetId}")
    public ResponseEntity<PacketDto>  getPacket(@PathVariable("packetId") Integer packetId) {
        Optional<PacketEntity> foundPacket = packetService.findById(packetId);

        if (foundPacket.isPresent()) {
            PacketDto packetDto = packetMapper.mapTo(foundPacket.get());

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Packet found successfully");
            response.put("data", packetDto);

            return new ResponseEntity<>(packetDto, HttpStatus.OK);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("meesage", "Packet not found with ID " + packetId);

            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

        @DeleteMapping(path="/packets/{packetId}")
        public ResponseEntity<Object> deletePacket(@PathVariable Integer packetId) {
            Optional<PacketEntity> foundPacket = packetService.findById(packetId);

            if (foundPacket.isEmpty()) {
                // Resursa nu exista
                Map<String, Object> notFoundResponse = new HashMap<>();
                notFoundResponse.put("status", "error");
                notFoundResponse.put("message", "Packet not found with ID " + packetId);
                return new ResponseEntity<>(notFoundResponse, HttpStatus.NOT_FOUND);
            }

            // Resursa exista
            PacketDto packetDto = packetMapper.mapTo(foundPacket.get());

            packetService.deleteById(packetId);

            // Raspuns detaliat
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Packet deleted successfully");
            response.put("deletedPacket", packetDto);

            return new ResponseEntity<>(response, HttpStatus.OK); // sau 204 No Content fara corp de mesaj
        }


}
