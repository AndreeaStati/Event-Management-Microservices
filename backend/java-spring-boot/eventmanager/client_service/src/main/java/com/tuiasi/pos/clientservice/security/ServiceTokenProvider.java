package com.tuiasi.pos.clientservice.security;

import com.tuiasi.pos.clientservice.grpc.client.IdmGrpcClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ServiceTokenProvider {

    private final IdmGrpcClient idmGrpcClient;
    private final String email;
    private final String password;

    private volatile String token;

    public ServiceTokenProvider(IdmGrpcClient idmGrpcClient,
                                @Value("${idm.service.email}") String email,
                                @Value("${idm.service.password}") String password) {
        this.idmGrpcClient = idmGrpcClient;
        this.email = email;
        this.password = password;
    }

    public String getToken() {
        if (token == null || token.isBlank()) {
            refreshToken();
        }
        return token;
    }

    public synchronized void refreshToken() {
        token = idmGrpcClient.login(email, password);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("IDM login failed: token is null/blank");
        }
    }
}
