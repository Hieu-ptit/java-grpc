package com.example.orderservice.service;

import com.example.orderservice.grpc.CreateOrderRequest;
import com.example.orderservice.grpc.OrderResponse;
import com.example.orderservice.grpc.OrderServiceGrpc;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderGrpcService {

    private final OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;

    public OrderGrpcService(OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub) {
        this.orderServiceStub = orderServiceStub;
    }

    public OrderResponse createOrder(String customerName, String customerEmail, String shippingAddress) {
        try {
            CreateOrderRequest request = CreateOrderRequest.newBuilder()
                    .setCustomerName(customerName)
                    .setCustomerEmail(customerEmail)
                    .setShippingAddress(shippingAddress)
                    .build();

            OrderResponse response = orderServiceStub.createOrder(request);
            log.info("Order created - ID: {}, Total: {}", response.getId(), response.getTotalAmount());
            return response;

        } catch (StatusRuntimeException e) {
            log.error("gRPC call failed: {}", e.getStatus());
            throw new RuntimeException("Failed to create order via gRPC", e);
        }
    }
}
