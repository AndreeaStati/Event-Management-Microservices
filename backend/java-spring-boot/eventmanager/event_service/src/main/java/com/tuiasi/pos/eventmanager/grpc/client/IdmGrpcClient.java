package com.tuiasi.pos.eventmanager.grpc.client;

import com.tuiasi.pos.idmproto.proto.AuthServiceGrpc;
import com.tuiasi.pos.idmproto.proto.ValidateTokenRequest;
import com.tuiasi.pos.idmproto.proto.ValidateTokenResponse;

import io.grpc.StatusRuntimeException;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class IdmGrpcClient {

    @GrpcClient("idm-service")
    private AuthServiceGrpc.AuthServiceBlockingStub authServiceStub;

    public ValidateTokenResponse validateToken(String token) {

        if (authServiceStub == null) {
            throw new IllegalStateException("gRPC stub not injected. Check grpc.client.idm-service.* properties");
        }

        try {
            ValidateTokenRequest request = ValidateTokenRequest.newBuilder()
                    .setToken(token)
                    .build();

            return authServiceStub.validateToken(request);
        } catch (StatusRuntimeException e) {
            throw new RuntimeException("Failed to validate token: " + e.getMessage());
        }
    }
}