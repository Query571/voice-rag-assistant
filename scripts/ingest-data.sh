#!/bin/bash

# Data Ingestion Script for Voice RAG Assistant
# This script triggers the document ingestion process

API_URL="${1:-http://localhost:8762}"

echo "================================================"
echo "Voice RAG Assistant - Data Ingestion"
echo "================================================"
echo ""
echo "API URL: $API_URL"
echo ""

# Check if the service is running
echo "Checking if service is running..."
response=$(curl -s -o /dev/null -w "%{http_code}" "$API_URL/api/health")

if [ "$response" != "200" ]; then
    echo "❌ Error: Service is not running at $API_URL"
    echo "   Please start the application first with: mvn spring-boot:run"
    exit 1
fi

echo "✅ Service is running"
echo ""

# Get current stats
echo "Current document count:"
curl -s "$API_URL/api/admin/stats" | grep -o '"documentCount":[0-9]*' || echo "N/A"
echo ""

# Trigger reingestion
echo "Triggering document reingestion..."
result=$(curl -s -X POST "$API_URL/api/admin/reingest")

if echo "$result" | grep -q "success"; then
    echo "✅ Documents reingested successfully!"
else
    echo "❌ Error during reingestion"
    echo "$result"
    exit 1
fi

echo ""
echo "Updated document count:"
curl -s "$API_URL/api/admin/stats" | grep -o '"documentCount":[0-9]*' || echo "N/A"
echo ""
echo "================================================"
echo "✅ Ingestion complete!"
echo "================================================"

