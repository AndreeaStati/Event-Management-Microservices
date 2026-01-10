package com.tuiasi.pos.clientservice.grpc.client;

import com.tuiasi.pos.idmproto.proto.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class IdmGrpcClient {

    private final AuthServiceGrpc.AuthServiceBlockingStub authStub;

    public IdmGrpcClient(@GrpcClient("idm-service") AuthServiceGrpc.AuthServiceBlockingStub authStub) {
        this.authStub = authStub;
    }

    public String login(String email, String password) {
        LoginResponse res = authStub.login(LoginRequest.newBuilder()
                .setEmail(email)
                .setPassword(password)
                .build());

        if (!res.getSuccess() || res.getToken() == null || res.getToken().isBlank()) {
            throw new RuntimeException("IDM login failed: " + res.getMessage());
        }
        return res.getToken();
    }

    public ValidateTokenResponse validateToken(String token) {
        return authStub.validateToken(ValidateTokenRequest.newBuilder().setToken(token).build());
    }

    public LogoutResponse logout(String token) {
        return authStub.logout(LogoutRequest.newBuilder().setToken(token).build());
    }
}

