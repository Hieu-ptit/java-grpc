//package com.example.orderservice.grpc;
//
//import com.example.orderservice.dto.CreateOrderRequestApi;
//import com.example.orderservice.dto.OrderDto;
//import com.example.orderservice.dto.OrderItemDto;
//import com.example.orderservice.service.OrderService;
//import io.grpc.stub.StreamObserver;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import net.devh.boot.grpc.server.service.GrpcService;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.stream.Collectors;
//
////@GrpcService
//@RequiredArgsConstructor
//@Slf4j
//public class GrpcOrderService extends com.example.orderservice.grpc.OrderServiceGrpc.OrderServiceImplBase {
//
//    private final OrderService orderService;
//
//    @Override
//    public void createOrder(com.example.orderservice.grpc.CreateEventOrderRequest request,
//                            StreamObserver<com.example.orderservice.grpc.OrderEventResponse> responseObserver) {
//        log.info("gRPC: Creating order for customer: {}", request.getCustomerName());
//
//        CreateOrderRequestApi dto =
//                CreateOrderRequestApi.builder()
//                        .customerName(request.getCustomerName())
//                        .customerEmail(request.getCustomerEmail())
//                        .shippingAddress(request.getShippingAddress())
//                        .build();
//
//        handleMonoResponse(orderService.createOrder(dto), responseObserver);
//    }
//
//    @Override
//    public void getOrder(com.example.orderservice.grpc.GetOrderEventRequest request,
//                         StreamObserver<com.example.orderservice.grpc.OrderEventResponse> responseObserver) {
//        log.info("gRPC: Getting order with ID: {}", Optional.of(request.getId()));
//        handleMonoResponse(orderService.getOrder(request.getId()), responseObserver);
//    }
//
//    private void handleMonoResponse(Mono<OrderDto> mono,
//                                    StreamObserver<com.example.orderservice.grpc.OrderEventResponse> responseObserver) {
//        // chạy cả khi Mono hoàn tất: có thể là sau onNext, hoặc rỗng (empty)
//        mono.map(this::convertDtoToGrpcResponse).subscribe(
//                responseObserver::onNext,
//                error -> {
//                    log.error("Error processing order", error);
//                    responseObserver.onError(error);
//                },
//                responseObserver::onCompleted
//        );
//    }
//
//    private com.example.orderservice.grpc.OrderEventResponse convertDtoToGrpcResponse(OrderDto dto) {
//        return com.example.orderservice.grpc.OrderEventResponse.newBuilder()
//                .setId(dto.getId())
//                .setCustomerName(dto.getCustomerName())
//                .setCustomerEmail(dto.getCustomerEmail())
//                .setStatus(dto.getStatus())
//                .setShippingAddress(dto.getShippingAddress())
//                .setCreatedAt(dto.getCreatedAt().toString())
//                .setUpdatedAt(dto.getUpdatedAt().toString())
//                .build();
//    }
//
//    private List<OrderItemDto> convertGrpcItemsToDto(List<com.example.orderservice.grpc.OrderItem> grpcItems) {
//        return grpcItems.stream()
//                .map(item -> OrderItemDto.builder()
//                        .productName(item.getProductName())
//                        .quantity(item.getQuantity())
//                        .price(item.getPrice())
//                        .build())
//                .collect(Collectors.toList());
//    }
//
//    private List<com.example.orderservice.grpc.OrderItem> convertDtoItemsToGrpc(List<OrderItemDto> dtoItems) {
//        return dtoItems.stream()
//                .map(item -> com.example.orderservice.grpc.OrderItem.newBuilder()
//                        .setProductName(item.getProductName())
//                        .setQuantity(item.getQuantity())
//                        .setPrice(item.getPrice())
//                        .build())
//                .collect(Collectors.toList());
//    }
//}
