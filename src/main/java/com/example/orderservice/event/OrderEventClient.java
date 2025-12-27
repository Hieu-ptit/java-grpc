package com.example.orderservice.event;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class OrderEventClient {

    @GrpcClient("order-event")
    private com.example.orderservice.event.OrderEventServiceGrpc.OrderEventServiceBlockingStub blockingStub;

    public com.example.orderservice.event.CreateOrderEventResponse createEvent(com.example.orderservice.event.CreateOrderEventRequest req) {
        return blockingStub.createOrderEvent(req);
    }
}
