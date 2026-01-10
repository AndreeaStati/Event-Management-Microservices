package com.tuiasi.pos.idmservice.grpc;

import com.tuiasi.pos.idmservice.persistence.domain.dtos.LoginRequestDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.TokenResponseDto;
import com.tuiasi.pos.idmservice.persistence.domain.dtos.ValidationResponseDto;
import com.tuiasi.pos.idmservice.services.AuthService;
import com.tuiasi.pos.idmproto.proto.AuthServiceGrpc;
import com.tuiasi.pos.idmproto.proto.LoginRequest;
import com.tuiasi.pos.idmproto.proto.LoginResponse;
import com.tuiasi.pos.idmproto.proto.LogoutRequest;
import com.tuiasi.pos.idmproto.proto.LogoutResponse;
import com.tuiasi.pos.idmproto.proto.ValidateTokenRequest;
import com.tuiasi.pos.idmproto.proto.ValidateTokenResponse;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;

@GrpcService
public class IdmGrpcService extends AuthServiceGrpc.AuthServiceImplBase {

    private final AuthService authService;

    public IdmGrpcService(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void login(LoginRequest request, StreamObserver<LoginResponse> responseObserver) {
        TokenResponseDto dto = authService.login(
                new LoginRequestDto(request.getEmail(), request.getPassword())
        );

        LoginResponse response = LoginResponse.newBuilder()
                .setSuccess(dto.isSuccess())
                .setToken(dto.getToken() == null ? "" : dto.getToken())
                .setMessage(dto.getMessage() == null ? "" : dto.getMessage())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void validateToken(ValidateTokenRequest request,
                              StreamObserver<ValidateTokenResponse> responseObserver) {
        ValidationResponseDto dto = authService.validateToken(request.getToken());

        ValidateTokenResponse response = ValidateTokenResponse.newBuilder()
                .setValid(dto.isValid())
                .setExpired(dto.isExpired())
                .setUserId(dto.getUserId() == null ? 0L : dto.getUserId())
                .setRole(dto.getRole() == null ? "" : dto.getRole())
                .setMessage(dto.getMessage() == null ? "" : dto.getMessage())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void logout(LogoutRequest request, StreamObserver<LogoutResponse> responseObserver) {
        authService.logout(request.getToken());

        LogoutResponse response = LogoutResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Logged out")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
