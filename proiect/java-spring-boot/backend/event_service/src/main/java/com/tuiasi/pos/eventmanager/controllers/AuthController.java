package com.tuiasi.pos.eventmanager.controllers;

import com.tuiasi.pos.eventmanager.grpc.client.IdmGrpcClient;
import com.tuiasi.pos.idmproto.proto.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IdmGrpcClient idmGrpcClient;

    public AuthController(IdmGrpcClient idmGrpcClient) {
        this.idmGrpcClient = idmGrpcClient;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        LoginResponse r = idmGrpcClient.login(email, password);

        return ResponseEntity.ok(Map.of(
                "token", r.getToken(),
                "message", r.getMessage(),
                "success", r.getSuccess()
        ));
    }
}
