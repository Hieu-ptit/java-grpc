package com.example.orderservice.grpc;

import com.example.orderservice.event.CreateOrderEventRequest;
import com.example.orderservice.event.CreateOrderEventResponse;
import com.example.orderservice.event.OrderEventServiceGrpc;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class OrderEventGrpcService extends OrderEventServiceGrpc.OrderEventServiceImplBase {

    @Override
    public void createOrderEvent(CreateOrderEventRequest request,
                                 StreamObserver<CreateOrderEventResponse> responseObserver) {

        // TODO: validate + xử lý nghiệp vụ
        String orderId = request.getOrderId();
        String userId = request.getUserId();
        double amount = request.getAmount();
        String idemKey = request.getIdempotencyKey();

        // ví dụ trả ACK
        CreateOrderEventResponse response = CreateOrderEventResponse.newBuilder()
                .setStatus("ACK")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}