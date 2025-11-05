package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.domain.dto.PacketDto;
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

        if (packetDto.getName() == null || packetDto.getName().isEmpty()) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Packet name is required");
            return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY); // 422
        }

        if (packetService.existsByName(packetDto.getName())) {
            Map<String, Object> conflictResponse = new HashMap<>();
            conflictResponse.put("status", "error");
            conflictResponse.put("message", "A packet with this name already exists");
            return new ResponseEntity<>(conflictResponse, HttpStatus.CONFLICT); // 409
        }

        try {
            PacketEntity packetEntity = packetMapper.mapFrom(packetDto);

            PacketEntity savedPacket = packetService.createPacket(packetEntity);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Packet created successfully");
            response.put("packet", packetMapper.mapTo(savedPacket));

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");

            if (e.getCause() != null && e.getCause().getMessage() != null &&
                    e.getCause().getMessage().toLowerCase().contains("foreign key")) {
                errorResponse.put("message",
                        "Cannot create packet because one or more referenced entities (like event or owner) do not exist. Please verify the IDs in your request.");
            } else {
                errorResponse.put("message", "Invalid data. Please check your request payload.");
            }

            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Unexpected error while creating packet: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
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

    @DeleteMapping(path = "/packets/{packetId}")
    public ResponseEntity<Object> deletePacket(@PathVariable Integer packetId) {
        Optional<PacketEntity> foundPacket = packetService.findById(packetId);

        if (foundPacket.isEmpty()) {
            Map<String, Object> notFoundResponse = new HashMap<>();
            notFoundResponse.put("status", "error");
            notFoundResponse.put("message", "Packet not found with ID " + packetId + ". Please check the ID and try again.");
            return new ResponseEntity<>(notFoundResponse, HttpStatus.NOT_FOUND);
        }

        try {
            packetService.deleteById(packetId);

            PacketDto deletedPacketDto = packetMapper.mapTo(foundPacket.get());

            Map<String, Object> successResponse = new HashMap<>();
            successResponse.put("status", "success");
            successResponse.put("message", "Packet deleted successfully");
            successResponse.put("deletedPacket", deletedPacketDto);

            return new ResponseEntity<>(successResponse, HttpStatus.OK);

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            Map<String, Object> conflictResponse = new HashMap<>();
            conflictResponse.put("status", "error");
            conflictResponse.put("message",
                    "Cannot delete packet with ID " + packetId +
                            " because there are related events or tickets depending on it. " +
                            "Please delete those first.");
            return new ResponseEntity<>(conflictResponse, HttpStatus.CONFLICT);

        } catch (Exception e) {
            // 🔹 4. Orice altă eroare neprevăzută
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Unexpected error while deleting packet: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



}
