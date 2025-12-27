#!/bin/bash

echo "======================================"
echo "Order Service - Quick Start"
echo "======================================"
echo ""

# Check Java version
echo "Checking Java version..."
java -version

if [ $? -ne 0 ]; then
    echo "Error: Java not found. Please install Java 21 or higher."
    exit 1
fi

echo ""
echo "Building project..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Error: Build failed. Please check the error messages above."
    exit 1
fi

echo ""
echo "======================================"
echo "Starting Order Service..."
echo "======================================"
echo ""
echo "REST API will be available at: http://localhost:8080"
echo "gRPC Server will be available at: localhost:9090"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

java -jar target/order-service-1.0.0.jar
