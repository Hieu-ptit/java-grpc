//package com.example.orderservice.service;
//
//import com.example.orderservice.grpc.CreateOrderRequest;
//import com.example.orderservice.grpc.OrderResponse;
//import io.grpc.ManagedChannel;
//import io.grpc.ManagedChannelBuilder;
//
//public class Client {
//    public static void main(String[] args) {
//        ManagedChannel ch = ManagedChannelBuilder.forAddress("localhost", 9090).usePlaintext().build();
//        com.example.orderservice.grpc.OrderServiceGrpc.OrderServiceBlockingStub stub =
//                com.example.orderservice.grpc.OrderServiceGrpc.newBlockingStub(ch);
//
//        CreateOrderRequest req = CreateOrderRequest.newBuilder()
//                .setCustomerName("Nam")
//                .setCustomerEmail("nam@example.com")
//                .setShippingAddress("Hanoi")
//                .build();
//
//        OrderResponse resp = stub.createOrder(req);
//        System.out.println("ID: " + resp.getId() + ", total: " + resp.getTotalAmount());
//        ch.shutdownNow();
//    }
//}
