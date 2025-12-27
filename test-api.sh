#!/bin/bash

echo "======================================"
echo "Order Service - API Testing"
echo "======================================"
echo ""

BASE_URL="http://localhost:8080/api/orders"

echo "1. Testing CREATE Order..."
echo "----------------------------"
curl -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Nguyen Van Test",
    "customerEmail": "test@example.com",
    "items": [
      {
        "productName": "MacBook Pro M3",
        "quantity": 1,
        "price": 2500.0
      },
      {
        "productName": "Magic Mouse",
        "quantity": 1,
        "price": 99.0
      }
    ],
    "shippingAddress": "123 Tech Street, Silicon Valley"
  }'
echo -e "\n"

echo "2. Testing GET Order by ID (ID=1)..."
echo "----------------------------"
curl $BASE_URL/1
echo -e "\n"

echo "3. Testing LIST Orders..."
echo "----------------------------"
curl "$BASE_URL?page=0&size=10"
echo -e "\n"

echo "4. Testing UPDATE Order (ID=1)..."
echo "----------------------------"
curl -X PUT $BASE_URL/1 \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PROCESSING",
    "customerName": "Nguyen Van Updated"
  }'
echo -e "\n"

echo "5. Testing GET Updated Order (ID=1)..."
echo "----------------------------"
curl $BASE_URL/1
echo -e "\n"

echo ""
echo "======================================"
echo "Testing completed!"
echo "======================================"
echo ""
echo "Note: To test DELETE, run:"
echo "curl -X DELETE $BASE_URL/{id}"
echo ""
