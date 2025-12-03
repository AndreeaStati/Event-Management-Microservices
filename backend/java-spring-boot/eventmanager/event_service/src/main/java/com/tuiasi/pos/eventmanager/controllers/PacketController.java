package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResponse;
import com.tuiasi.pos.eventmanager.config.assemblers.PacketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.PacketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/event-manager/")
public class PacketController {

    private final PacketService packetService;
    private final Mapper<PacketEntity, PacketDto> packetMapper;

    private final PacketModelAssembler packetAssembler;

    @Autowired
    public PacketController(PacketService packetService,
                            Mapper<PacketEntity, PacketDto> packetMapper,
                            PacketModelAssembler packetAssembler){
        this.packetService = packetService;
        this.packetMapper = packetMapper;
        this.packetAssembler = packetAssembler;
    }

    @GetMapping(path = "/packets")
    public ResponseEntity<ApiResponse<CollectionModel<EntityModel<PacketDto>>>> getAllPackets()
    {
        List<PacketEntity> packets = packetService.findAll();

        if (packets.isEmpty()){
            new ApiResponse<>("No packets found", null);
        }

        List<PacketDto> dtos = packets.stream()
                .map(packetMapper::mapTo)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<PacketDto>> collectionModel =
                packetAssembler.toCollectionModel(dtos);

        ApiResponse<CollectionModel<EntityModel<PacketDto>>> response =
                new ApiResponse<>("Packets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/packets/{packetId}")
    public ResponseEntity<ApiResponse<EntityModel<PacketDto>>> getPacket(
            @PathVariable("packetId") Integer packetId)
    {

        Optional<PacketEntity> foundPacket = packetService.findById(packetId);

        if (foundPacket.isEmpty()){
            ApiResponse<EntityModel<PacketDto>> response =
                    new ApiResponse<>("Packet not found with ID " + packetId, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        PacketDto dto = packetMapper.mapTo(foundPacket.get());

        EntityModel<PacketDto> model = packetAssembler.toModel(dto);

        ApiResponse<EntityModel<PacketDto>> response =
                new ApiResponse<>("Packet found successfully", model);

        return ResponseEntity.ok(response);
    }


    @PostMapping(path="/packets")
    public ResponseEntity<ApiResponse<EntityModel<PacketDto>>> createPacket(
            @RequestBody PacketDto packetDto) {

        if (packetDto.getName() == null || packetDto.getName().isEmpty()) {
            ApiResponse<EntityModel<PacketDto>> errorResponse =
                    new ApiResponse<>("Packet name is required", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        if (packetService.existsByName(packetDto.getName())) {
            ApiResponse<EntityModel<PacketDto>> conflictResponse =
                    new ApiResponse<>("A packet with this name already exists", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse); // 409
        }

        PacketEntity packetEntity = packetMapper.mapFrom(packetDto);
        PacketEntity savePacket = packetService.createPacket(packetEntity);

        PacketDto savedDto = packetMapper.mapTo(savePacket);
        EntityModel<PacketDto> entityModel = packetAssembler.toModel(savedDto);

        ApiResponse<EntityModel<PacketDto>> response =
                new ApiResponse<>("Packet created successfully", entityModel);

        return ResponseEntity.created(
                        linkTo(methodOn(PacketController.class).getPacket(savedDto.getPacketId())).toUri())
                .body(response); // 201
    }

    @DeleteMapping(path = "/packets/{packetId}")
    public ResponseEntity<ApiResponse<EntityModel<PacketDto>>> deletePacket(
            @PathVariable Integer packetId) {
        Optional<PacketEntity> foundPacket = packetService.findById(packetId);

        if (foundPacket.isEmpty()) {
            ApiResponse<EntityModel<PacketDto>> notFoundResponse =
                    new ApiResponse<>("Packet not found with ID " + packetId + ". Please check the event ID and try again.", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404 Not Found
        }

        try {
            packetService.deleteById(packetId);

            PacketDto deletedDto = packetMapper.mapTo(foundPacket.get());
            EntityModel<PacketDto> entityModel = packetAssembler.toModel(deletedDto);

            ApiResponse<EntityModel<PacketDto>> successResponse =
                    new ApiResponse<>("Packet deleted successfully", entityModel);

            return ResponseEntity.ok(successResponse); // 200 OK


        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            ApiResponse<EntityModel<PacketDto>> conflictResponse =
                    new ApiResponse<>("Cannot delete packet with ID " + packetId
                            + " because there are related tickets or event-packets. Please delete those first.", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse); // 409 Conflict

        } catch (Exception e) {
            ApiResponse<EntityModel<PacketDto>> errorResponse =
                    new ApiResponse<>("Unexpected error while deleting packet: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
