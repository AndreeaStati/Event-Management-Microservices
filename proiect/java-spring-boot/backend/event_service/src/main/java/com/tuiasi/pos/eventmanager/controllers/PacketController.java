package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.ApiResult;
import com.tuiasi.pos.eventmanager.config.assemblers.PacketModelAssembler;
import com.tuiasi.pos.eventmanager.domain.dtos.PacketDto;
import com.tuiasi.pos.eventmanager.domain.entities.PacketEntity;
import com.tuiasi.pos.eventmanager.mappers.Mapper;
import com.tuiasi.pos.eventmanager.services.PacketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Tag(name = "Packets", description = "CRUD operations and related resources for packets")
@RestController
@RequestMapping("/api/event-manager/")
public class PacketController {

    private final PacketService packetService;
    private final PacketModelAssembler packetAssembler;

    @Autowired
    public PacketController(PacketService packetService,
                            PacketModelAssembler packetAssembler){
        this.packetService = packetService;
        this.packetAssembler = packetAssembler;
    }

    @Operation(summary = "Get all packets", description = "Retrieve packets")
    @GetMapping(path = "/packets")
    public ResponseEntity<ApiResult<CollectionModel<EntityModel<PacketDto>>>> getAllPackets()
    {
        List<PacketDto> packets = packetService.findAll();

        if (packets.isEmpty()) {
            return ResponseEntity.ok(
                    new ApiResult<>("No packets found", null)
            );
        }

        CollectionModel<EntityModel<PacketDto>> collectionModel =
                packetAssembler.toCollectionModel(packets);

        ApiResult<CollectionModel<EntityModel<PacketDto>>> response =
                new ApiResult<>("Packets retrieved successfully", collectionModel);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get packet by ID",
            description = "Returns details about a specific packet using its ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Packet retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Packet not found")
    })
    @GetMapping(path = "/packets/{packetId}")
    public ResponseEntity<ApiResult<EntityModel<PacketDto>>> getPacket(
            @PathVariable("packetId") Integer packetId)
    {

        Optional<PacketDto> foundPacket = packetService.findById(packetId);

        if (foundPacket.isEmpty()){
            ApiResult<EntityModel<PacketDto>> response =
                    new ApiResult<>("Packet not found with ID " + packetId, null);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        EntityModel<PacketDto> model = packetAssembler.toModel(foundPacket.get());

        ApiResult<EntityModel<PacketDto>> response =
                new ApiResult<>("Packet found successfully", model);

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Create a new packet")
    @PostMapping(path="/packets")
    public ResponseEntity<ApiResult<EntityModel<PacketDto>>> createPacket(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "The packet details",
                    required = true
            )
            @RequestBody PacketDto packetDto) {

        if (packetDto.getName() == null || packetDto.getName().isEmpty()) {
            ApiResult<EntityModel<PacketDto>> errorResponse =
                    new ApiResult<>("Packet name is required", null);
            return ResponseEntity.unprocessableEntity().body(errorResponse); // 422
        }

        if (packetService.existsByName(packetDto.getName())) {
            ApiResult<EntityModel<PacketDto>> conflictResponse =
                    new ApiResult<>("A packet with this name already exists", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse); // 409
        }

        PacketDto savedDto = packetService.createPacket(packetDto);

        EntityModel<PacketDto> entityModel = packetAssembler.toModel(savedDto);

        ApiResult<EntityModel<PacketDto>> response =
                new ApiResult<>("Packet created successfully", entityModel);

        return ResponseEntity.created(
                        linkTo(methodOn(PacketController.class).getPacket(savedDto.getPacketId())).toUri())
                .body(response); // 201
    }

    @Operation(
            summary = "Delete packet by ID",
            description = "Deletes an packet identified by its ID. The packet cannot be deleted if it has related tickets or event-packets."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Packet deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Packet not found"),
            @ApiResponse(responseCode = "409", description = "Packet cannot be deleted due to existing related data"),
            @ApiResponse(responseCode = "500", description = "Unexpected internal server error")
    })
    @DeleteMapping(path = "/packets/{packetId}")
    public ResponseEntity<ApiResult<EntityModel<PacketDto>>> deletePacket(
            @PathVariable Integer packetId)
    {
        Optional<PacketDto> foundPacket = packetService.findById(packetId);

        if (foundPacket.isEmpty()) {
            ApiResult<EntityModel<PacketDto>> notFoundResponse =
                    new ApiResult<>("Packet not found with ID " + packetId + ". Please check the event ID and try again.", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundResponse); // 404 Not Found
        }

        try {
            packetService.deleteById(packetId);

            EntityModel<PacketDto> entityModel = packetAssembler.toModel(foundPacket.get());

            ApiResult<EntityModel<PacketDto>> successResponse =
                    new ApiResult<>("Packet deleted successfully", entityModel);

            return ResponseEntity.ok(successResponse); // 200 OK

        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            ApiResult<EntityModel<PacketDto>> conflictResponse =
                    new ApiResult<>("Cannot delete packet with ID " + packetId
                            + " because there are related tickets or event-packets. Please delete those first.", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse); // 409 Conflict

        } catch (Exception e) {
            ApiResult<EntityModel<PacketDto>> errorResponse =
                    new ApiResult<>("Unexpected error while deleting packet: " + e.getMessage(), null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
