package com.example.orderservice.KafkaListener;

import com.example.orderservice.grpc.CreateOrderRequest;
import com.example.orderservice.grpc.GrpcOrderService;
import com.example.orderservice.grpc.OrderResponse;
import com.example.orderservice.service.OrderGrpcService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderKafkaListener {

    private final OrderGrpcService orderGrpcService;

    public OrderKafkaListener(OrderGrpcService orderGrpcService) {
        this.orderGrpcService = orderGrpcService;
    }

    @KafkaListener(
            topics = "${kafka.topic.order-events:order-events}",
            groupId = "${kafka.consumer.group-id:order-consumer-group}"
    )
    public void handleOrderEvent(String message) {
        log.info("Received Kafka message: {}", message);

        try {
            // Parse JSON message (dùng Jackson hoặc Gson)
            ObjectMapper mapper = new ObjectMapper();
            CreateOrderRequest event = mapper.readValue(message, CreateOrderRequest.class);

            // Gọi gRPC service
            OrderResponse response = orderGrpcService.createOrder(
                    event.getCustomerName(),
                    event.getCustomerEmail(),
                    event.getShippingAddress()
            );

            log.info("Successfully processed order: {}", response.getId());

        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", e.getMessage(), e);
            // Có thể throw exception để Kafka retry
        }
    }
}
