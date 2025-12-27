package com.example.orderservice.grpc;

import com.example.orderservice.dto.CreateOrderRequestApi;
import com.example.orderservice.dto.OrderDto;
import com.example.orderservice.dto.OrderItemDto;
import com.example.orderservice.service.OrderService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class GrpcOrderService extends com.example.orderservice.grpc.OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orderService;

    @Override
    public void createOrder(com.example.orderservice.grpc.CreateOrderRequest request,
                            StreamObserver<com.example.orderservice.grpc.OrderResponse> responseObserver) {
        log.info("gRPC: Creating order for customer: {}", request.getCustomerName());

        CreateOrderRequestApi dto =
                CreateOrderRequestApi.builder()
                        .customerName(request.getCustomerName())
                        .customerEmail(request.getCustomerEmail())
                        .items(convertGrpcItemsToDto(request.getItemsList()))
                        .shippingAddress(request.getShippingAddress())
                        .build();

        handleMonoResponse(orderService.createOrder(dto), responseObserver);
    }

    @Override
    public void getOrder(com.example.orderservice.grpc.GetOrderRequest request,
                         StreamObserver<com.example.orderservice.grpc.OrderResponse> responseObserver) {
        log.info("gRPC: Getting order with ID: {}", Optional.of(request.getId()));
        handleMonoResponse(orderService.getOrder(request.getId()), responseObserver);
    }

    @Override
    public void updateOrder(com.example.orderservice.grpc.UpdateOrderRequest request,
                            StreamObserver<com.example.orderservice.grpc.OrderResponse> responseObserver) {
        log.info("gRPC: Updating order with ID: {}", request.getId());

        com.example.orderservice.dto.UpdateOrderRequest dto = com.example.orderservice.dto.UpdateOrderRequest.builder()
                .customerName(request.getCustomerName())
                .customerEmail(request.getCustomerEmail())
                .items(convertGrpcItemsToDto(request.getItemsList()))
                .shippingAddress(request.getShippingAddress())
                .status(request.getStatus())
                .build();

        handleMonoResponse(orderService.updateOrder(request.getId(), dto), responseObserver);
    }

    @Override
    public void deleteOrder(com.example.orderservice.grpc.DeleteOrderRequest request,
                            StreamObserver<com.example.orderservice.grpc.DeleteOrderResponse> responseObserver) {
        log.info("gRPC: Deleting order with ID: {}", request.getId());

        orderService.deleteOrder(request.getId())
                .subscribe(
                        success -> {
                            com.example.orderservice.grpc.DeleteOrderResponse response = com.example.orderservice.grpc.DeleteOrderResponse.newBuilder()
                                    .setSuccess(true)
                                    .setMessage("Order deleted successfully")
                                    .build();
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        error -> {
                            log.error("Error deleting order", error);
                            com.example.orderservice.grpc.DeleteOrderResponse response = com.example.orderservice.grpc.DeleteOrderResponse.newBuilder()
                                    .setSuccess(false)
                                    .setMessage("Error: " + error.getMessage())
                                    .build();
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        }
                );
    }

    @Override
    public void listOrders(com.example.orderservice.grpc.ListOrdersRequest request,
                           StreamObserver<com.example.orderservice.grpc.ListOrdersResponse> responseObserver) {
        log.info("gRPC: Listing orders - page: {}, size: {}", request.getPage(), request.getSize());

        Mono.zip(
                orderService.listOrders(request.getPage(), request.getSize()).collectList(),
                orderService.countOrders()
        ).subscribe(
                tuple -> {
                    List<OrderDto> orders = tuple.getT1();
                    Long total = tuple.getT2();

                    com.example.orderservice.grpc.ListOrdersResponse response = com.example.orderservice.grpc.ListOrdersResponse.newBuilder()
                            .addAllOrders(orders.stream()
                                    .map(this::convertDtoToGrpcResponse)
                                    .collect(Collectors.toList()))
                            .setTotal(total.intValue())
                            .build();

                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                },
                error -> {
                    log.error("Error listing orders", error);
                    responseObserver.onError(error);
                }
        );
    }

    private void handleMonoResponse(Mono<OrderDto> mono,
                                    StreamObserver<com.example.orderservice.grpc.OrderResponse> responseObserver) {
        // chạy cả khi Mono hoàn tất: có thể là sau onNext, hoặc rỗng (empty)
        mono.map(this::convertDtoToGrpcResponse).subscribe(
                responseObserver::onNext,
                error -> {
                    log.error("Error processing order", error);
                    responseObserver.onError(error);
                },
                responseObserver::onCompleted
        );
    }

    private com.example.orderservice.grpc.OrderResponse convertDtoToGrpcResponse(OrderDto dto) {
        return com.example.orderservice.grpc.OrderResponse.newBuilder()
                .setId(dto.getId())
                .setCustomerName(dto.getCustomerName())
                .setCustomerEmail(dto.getCustomerEmail())
                .addAllItems(convertDtoItemsToGrpc(dto.getItems()))
                .setTotalAmount(dto.getTotalAmount())
                .setStatus(dto.getStatus())
                .setShippingAddress(dto.getShippingAddress())
                .setCreatedAt(dto.getCreatedAt().toString())
                .setUpdatedAt(dto.getUpdatedAt().toString())
                .build();
    }

    private List<OrderItemDto> convertGrpcItemsToDto(List<com.example.orderservice.grpc.OrderItem> grpcItems) {
        return grpcItems.stream()
                .map(item -> OrderItemDto.builder()
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());
    }

    private List<com.example.orderservice.grpc.OrderItem> convertDtoItemsToGrpc(List<OrderItemDto> dtoItems) {
        return dtoItems.stream()
                .map(item -> com.example.orderservice.grpc.OrderItem.newBuilder()
                        .setProductName(item.getProductName())
                        .setQuantity(item.getQuantity())
                        .setPrice(item.getPrice())
                        .build())
                .collect(Collectors.toList());
    }
}
