package com.example.orderservice.config;

import com.example.orderservice.grpc.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class GrpcClientConfig {

    @Value("${grpc.order.host:localhost}")
    private String grpcHost;

    @Value("${grpc.order.port:9090}")
    private int grpcPort;

    @Bean(name = "orderServiceChannel")  // Đặt tên cho bean
    public ManagedChannel orderServiceChannel() {
        return ManagedChannelBuilder
                .forAddress(grpcHost, grpcPort)
                .usePlaintext()
                .build();
    }

    @Bean
    public OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub(
            @Qualifier("orderServiceChannel") ManagedChannel channel) {  // Chỉ định bean
        return OrderServiceGrpc.newBlockingStub(channel);
    }

    @PreDestroy
    public void shutdown() {
        ManagedChannel channel = orderServiceChannel();
        if (channel != null && !channel.isShutdown()) {
            channel.shutdown();
            try {
                if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                    channel.shutdownNow();
                }
            } catch (InterruptedException e) {
                channel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Bean(destroyMethod = "shutdownNow")
    ManagedChannel orderEventChannel() {
        // TLS: .useTransportSecurity();  Demo: plaintext
        return io.grpc.netty.NettyChannelBuilder
                .forAddress("order-event-svc", 6565)
                .enableRetry()
                .maxRetryAttempts(3)
                .usePlaintext()
                .build();
    }
}
