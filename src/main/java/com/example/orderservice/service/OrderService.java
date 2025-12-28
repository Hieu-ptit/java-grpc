package com.example.orderservice.service;

import com.example.orderservice.config.GrpcOrderClient;
import com.example.orderservice.dto.*;
import com.example.orderservice.model.Order;
import com.example.orderservice.repository.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GrpcOrderClient grpcOrderClient;

    public Mono<OrderDto> getOrder(Long id) {
        log.info("Fetching order with ID: {}", id);
        return orderRepository.findById(id)
                .map(this::mapToDto)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found with id: " + id)));
    }


    public Mono<OrderDto> createOrder(CreateOrderRequestApi request) {
        log.info("📝 Creating order for: {}", request.getCustomerName());
        Order order = Order.builder()
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .status("PENDING")
                .shippingAddress(request.getShippingAddress())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return orderRepository.save(order)
                .doOnSuccess(o -> log.info("✅ Order saved to DB: ID={}", o.getId()))
                .map(this::mapToDto)
                .flatMap(orderDto -> {
                    log.info("📡 Calling Go service via gRPC...");

                    // GỌI gRPC - KHÔNG RETRY
                    return grpcOrderClient.sendOrderToGoService(
                                    orderDto.getCustomerName(),
                                    orderDto.getCustomerEmail(),
                                    orderDto.getShippingAddress()
                            )
                            .map(grpcResponse -> {
                                log.info("✅ Go service call successful");
                                return orderDto;
                            })
                            .onErrorResume(error -> {
                                log.error("⚠️ gRPC failed but order was saved: {}",
                                        error.getMessage());
                                // Vẫn trả về order đã tạo
                                return Mono.just(orderDto);
                            });
                });
    }

    public Mono<OrderDto> updateOrder(Long id, UpdateOrderRequest request) {
        log.info("Updating order with ID: {}", id);

        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Order not found with id: " + id)))
                .flatMap(order -> {
                    if (request.getCustomerName() != null) {
                        order.setCustomerName(request.getCustomerName());
                    }
                    if (request.getCustomerEmail() != null) {
                        order.setCustomerEmail(request.getCustomerEmail());
                    }
                    if (request.getItems() != null && !request.getItems().isEmpty()) {
                        order.setItems(serializeItems(request.getItems()));
                        double totalAmount = request.getItems().stream()
                                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                                .sum();
                        order.setTotalAmount(totalAmount);
                    }
                    if (request.getShippingAddress() != null) {
                        order.setShippingAddress(request.getShippingAddress());
                    }
                    if (request.getStatus() != null) {
                        order.setStatus(request.getStatus());
                    }
                    order.setUpdatedAt(LocalDateTime.now());

                    return orderRepository.save(order);
                })
                .map(this::mapToDto)
                .doOnSuccess(o -> log.info("Order updated: {}", o.getId()));
    }

    public Mono<Boolean> deleteOrder(Long id) {
        log.info("Deleting order with ID: {}", id);
        return orderRepository.existsById(id)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new RuntimeException("Order not found with id: " + id));
                    }
                    return orderRepository.deleteById(id).thenReturn(true);
                })
                .doOnSuccess(result -> log.info("Order deleted: {}", id));
    }

    public Flux<OrderDto> listOrders(int page, int size) {
        log.info("Listing orders - page: {}, size: {}", page, size);
        return orderRepository.findAll()
                .skip((long) page * size)
                .take(size)
                .map(this::mapToDto);
    }

    public Mono<Long> countOrders() {
        return orderRepository.count();
    }

    private String serializeItems(Object items) {
        // Implementation của serialization
        return items.toString();
    }

    private OrderDto mapToDto(Order order) {
        return OrderDto.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .status(order.getStatus())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private String serializeItems(List<OrderItemDto> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing items", e);
        }
    }

    private List<OrderItemDto> deserializeItems(String itemsJson) {
        try {
            return objectMapper.readValue(itemsJson, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error deserializing items", e);
        }
    }
}
