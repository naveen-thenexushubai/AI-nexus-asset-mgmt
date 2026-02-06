#!/bin/bash

# Performance testing script for Asset Management System
# Tests API response times and dashboard load time

BASE_URL="http://localhost:8080"
FRONTEND_URL="http://localhost:3000"

echo "=========================================="
echo "Asset Management System - Performance Test"
echo "=========================================="
echo ""

# Check if backend is running
echo "Checking if backend is running..."
if ! curl -s "$BASE_URL/api/employees" > /dev/null 2>&1; then
    echo "❌ Backend is not running at $BASE_URL"
    echo "Please start the backend first: docker compose up -d"
    exit 1
fi
echo "✅ Backend is running"
echo ""

# Function to measure API response time
measure_response_time() {
    local url=$1
    local start=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    local http_code=$(curl -s -o /dev/null -w "%{http_code}" "$url")
    local end=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    local duration=$((end - start))
    echo "$duration:$http_code"
}

# Function to measure dashboard load time
measure_dashboard_time() {
    local url=$1
    local start=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    curl -s "$url" > /dev/null
    local end=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    local duration=$((end - start))
    echo $duration
}

echo "=========================================="
echo "API Performance Testing"
echo "=========================================="
echo "Requirement: API response time < 500ms"
echo ""

PASS_COUNT=0
FAIL_COUNT=0

# Test GET all employees
RESULT=$(measure_response_time "$BASE_URL/api/employees")
RESPONSE_TIME=$(echo $RESULT | cut -d: -f1)
HTTP_CODE=$(echo $RESULT | cut -d: -f2)
echo "GET /api/employees"
echo "  Response time: ${RESPONSE_TIME}ms"
echo "  HTTP status: $HTTP_CODE"
if [ $RESPONSE_TIME -lt 500 ] && [ "$HTTP_CODE" = "200" ]; then
    echo "  ✅ PASS"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo "  ❌ FAIL"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi
echo ""

# Test GET all assets
RESULT=$(measure_response_time "$BASE_URL/api/assets")
RESPONSE_TIME=$(echo $RESULT | cut -d: -f1)
HTTP_CODE=$(echo $RESULT | cut -d: -f2)
echo "GET /api/assets"
echo "  Response time: ${RESPONSE_TIME}ms"
echo "  HTTP status: $HTTP_CODE"
if [ $RESPONSE_TIME -lt 500 ] && [ "$HTTP_CODE" = "200" ]; then
    echo "  ✅ PASS"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo "  ❌ FAIL"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi
echo ""

# Test GET all assignments
RESULT=$(measure_response_time "$BASE_URL/api/assignments")
RESPONSE_TIME=$(echo $RESULT | cut -d: -f1)
HTTP_CODE=$(echo $RESULT | cut -d: -f2)
echo "GET /api/assignments"
echo "  Response time: ${RESPONSE_TIME}ms"
echo "  HTTP status: $HTTP_CODE"
if [ $RESPONSE_TIME -lt 500 ] && [ "$HTTP_CODE" = "200" ]; then
    echo "  ✅ PASS"
    PASS_COUNT=$((PASS_COUNT + 1))
else
    echo "  ❌ FAIL"
    FAIL_COUNT=$((FAIL_COUNT + 1))
fi
echo ""

# Test GET single employee (if any exist)
EMPLOYEE_ID=$(curl -s "$BASE_URL/api/employees" | grep -o '"id":[0-9]*' | head -1 | grep -o '[0-9]*')
if [ ! -z "$EMPLOYEE_ID" ]; then
    RESULT=$(measure_response_time "$BASE_URL/api/employees/$EMPLOYEE_ID")
    RESPONSE_TIME=$(echo $RESULT | cut -d: -f1)
    HTTP_CODE=$(echo $RESULT | cut -d: -f2)
    echo "GET /api/employees/{id}"
    echo "  Response time: ${RESPONSE_TIME}ms"
    echo "  HTTP status: $HTTP_CODE"
    if [ $RESPONSE_TIME -lt 500 ] && [ "$HTTP_CODE" = "200" ]; then
        echo "  ✅ PASS"
        PASS_COUNT=$((PASS_COUNT + 1))
    else
        echo "  ❌ FAIL"
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
    echo ""
fi

# Test GET single asset (if any exist)
ASSET_ID=$(curl -s "$BASE_URL/api/assets" | grep -o '"id":[0-9]*' | head -1 | grep -o '[0-9]*')
if [ ! -z "$ASSET_ID" ]; then
    RESULT=$(measure_response_time "$BASE_URL/api/assets/$ASSET_ID")
    RESPONSE_TIME=$(echo $RESULT | cut -d: -f1)
    HTTP_CODE=$(echo $RESULT | cut -d: -f2)
    echo "GET /api/assets/{id}"
    echo "  Response time: ${RESPONSE_TIME}ms"
    echo "  HTTP status: $HTTP_CODE"
    if [ $RESPONSE_TIME -lt 500 ] && [ "$HTTP_CODE" = "200" ]; then
        echo "  ✅ PASS"
        PASS_COUNT=$((PASS_COUNT + 1))
    else
        echo "  ❌ FAIL"
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
    echo ""
fi

echo "=========================================="
echo "Dashboard Performance Testing"
echo "=========================================="
echo "Requirement: Dashboard load time < 2000ms"
echo ""

# Check if frontend is accessible
if curl -s "$FRONTEND_URL" > /dev/null 2>&1; then
    DASHBOARD_TIME=$(measure_dashboard_time "$FRONTEND_URL")
    echo "Dashboard load time: ${DASHBOARD_TIME}ms"
    if [ $DASHBOARD_TIME -lt 2000 ]; then
        echo "  ✅ PASS"
        PASS_COUNT=$((PASS_COUNT + 1))
    else
        echo "  ❌ FAIL"
        FAIL_COUNT=$((FAIL_COUNT + 1))
    fi
else
    echo "⚠️  Frontend not accessible at $FRONTEND_URL"
    echo "  Skipping dashboard test"
fi
echo ""

echo "=========================================="
echo "Swagger UI Verification"
echo "=========================================="
echo ""

# Check Swagger UI
SWAGGER_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/swagger-ui.html")
echo "Swagger UI: $BASE_URL/swagger-ui.html"
if [ "$SWAGGER_CODE" = "302" ] || [ "$SWAGGER_CODE" = "200" ]; then
    echo "  ✅ Accessible (HTTP $SWAGGER_CODE)"
else
    echo "  ❌ Not accessible (HTTP $SWAGGER_CODE)"
fi

# Check OpenAPI docs
DOCS_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$BASE_URL/api-docs")
echo "OpenAPI Docs: $BASE_URL/api-docs"
if [ "$DOCS_CODE" = "200" ]; then
    echo "  ✅ Accessible (HTTP $DOCS_CODE)"
    
    # Check if our custom annotations are present
    DOCS_CONTENT=$(curl -s "$BASE_URL/api-docs")
    if echo "$DOCS_CONTENT" | grep -q "Employee Management"; then
        echo "  ✅ Custom Swagger annotations present"
    else
        echo "  ⚠️  Custom Swagger annotations not found"
    fi
else
    echo "  ❌ Not accessible (HTTP $DOCS_CODE)"
fi
echo ""

echo "=========================================="
echo "Data Verification"
echo "=========================================="
echo ""

# Count records
EMPLOYEE_COUNT=$(curl -s "$BASE_URL/api/employees" | grep -o '"id":' | wc -l | tr -d ' ')
ASSET_COUNT=$(curl -s "$BASE_URL/api/assets" | grep -o '"id":' | wc -l | tr -d ' ')
ASSIGNMENT_COUNT=$(curl -s "$BASE_URL/api/assignments" | grep -o '"id":' | wc -l | tr -d ' ')

echo "Current database state:"
echo "  Employees: $EMPLOYEE_COUNT"
echo "  Assets: $ASSET_COUNT"
echo "  Assignments: $ASSIGNMENT_COUNT"
echo ""

echo "=========================================="
echo "Summary"
echo "=========================================="
echo "Tests passed: $PASS_COUNT"
echo "Tests failed: $FAIL_COUNT"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo "✅ All performance requirements met!"
    exit 0
else
    echo "❌ Some performance requirements not met"
    exit 1
fi
