package com.example.orderservice.KafkaListener;

import com.example.orderservice.grpc.CreateEventOrderRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class OrderKafkaListener {

    @KafkaListener(
            topics = "${kafka.topic.order-events}",
            groupId = "order-consumer-group"
    )
    public void handleOrderEvent(String message) {
        log.info("Received Kafka message: {}", message);

        try {
            // Parse JSON message (dùng Jackson hoặc Gson)
            ObjectMapper mapper = new ObjectMapper();
            CreateEventOrderRequest event = mapper.readValue(message, CreateEventOrderRequest.class);

            // Gọi gRPC service
//            OrderResponse response = orderGrpcService.createOrder(
//                    event.getCustomerName(),
//                    event.getCustomerEmail(),
//                    event.getShippingAddress()
//            );

//            log.info("Successfully processed order: {}", response.getId());

        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", e.getMessage(), e);
            // Có thể throw exception để Kafka retry
        }
    }
}
