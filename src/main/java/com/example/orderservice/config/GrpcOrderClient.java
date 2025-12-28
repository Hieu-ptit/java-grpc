package com.example.orderservice.config;

import com.example.orderservice.grpc.CreateEventOrderRequest;
import com.example.orderservice.grpc.OrderEventResponse;
import com.example.orderservice.grpc.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class GrpcOrderClient implements DisposableBean {

    @Value("${grpc.go-service.host:localhost}")
    private String grpcHost;

    @Value("${grpc.go-service.port:9090}")
    private int grpcPort;

    private volatile ManagedChannel channel;

    private synchronized ManagedChannel getOrCreateChannel() {
        if (channel == null || channel.isShutdown()) {
            log.info("🔗 Creating gRPC channel to {}:{}", grpcHost, grpcPort);

            this.channel = ManagedChannelBuilder
                    .forAddress(grpcHost, grpcPort)
                    .usePlaintext()
                    .keepAliveTime(60, TimeUnit.SECONDS)
                    .keepAliveTimeout(20, TimeUnit.SECONDS)
                    .keepAliveWithoutCalls(true)
                    .idleTimeout(5, TimeUnit.MINUTES)
                    .build();

            log.info("✅ gRPC channel created");
        }
        return channel;
    }

    @Override
    public void destroy() {
        if (channel != null && !channel.isShutdown()) {
            try {
                log.info("🛑 Shutting down gRPC channel");
                channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                channel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    public Mono<OrderEventResponse> sendOrderToGoService(
            String customerName,
            String customerEmail,
            String shippingAddress) {

        return Mono.fromCallable(() -> {
                    log.info("========================================");
                    log.info("📤 Sending order to Go gRPC server");
                    log.info("   Target: {}:{}", grpcHost, grpcPort);
                    log.info("   Customer: {}", customerName);
                    log.info("========================================");

                    // Tạo stub mới với deadline mới
                    OrderServiceGrpc.OrderServiceBlockingStub stub =
                            OrderServiceGrpc.newBlockingStub(getOrCreateChannel())
                                    .withDeadlineAfter(15, TimeUnit.SECONDS);

                    CreateEventOrderRequest request = CreateEventOrderRequest.newBuilder()
                            .setCustomerName(customerName)
                            .setCustomerEmail(customerEmail)
                            .setShippingAddress(shippingAddress)
                            .build();

                    log.info("🔄 Calling Go service...");
                    long startTime = System.currentTimeMillis();

                    try {
                        OrderEventResponse response = stub.createOrder(request);

                        long duration = System.currentTimeMillis() - startTime;
                        log.info("========================================");
                        log.info("✅ Go service responded in {}ms", duration);
                        log.info("   Order ID: {}", response.getId());
                        log.info("   Status: {}", response.getStatus());
                        log.info("   Amount: {}", response.getTotalAmount());
                        log.info("========================================");

                        return response;

                    } catch (Exception e) {
                        log.error("========================================");
                        log.error("❌ gRPC call failed after {}ms",
                                System.currentTimeMillis() - startTime);
                        log.error("   Error: {}", e.getMessage());
                        log.error("========================================");
                        throw e;
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(20))
                .doOnError(e ->
                        log.error("❌ Final error: {}", e.getMessage())
                );
    }
}