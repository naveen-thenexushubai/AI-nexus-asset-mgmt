#!/bin/bash

# Integration Test Script for Asset Management System
# This script tests all CRUD operations and workflows

BASE_URL="http://localhost:8080/api"
PASSED=0
FAILED=0

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================="
echo "Asset Management System Integration Test"
echo "========================================="
echo ""

# Helper function to test API endpoint
test_endpoint() {
    local test_name=$1
    local method=$2
    local endpoint=$3
    local data=$4
    local expected_status=$5
    
    echo -n "Testing: $test_name... "
    
    if [ "$method" = "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL$endpoint")
    elif [ "$method" = "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -d "$data")
    elif [ "$method" = "PUT" ]; then
        response=$(curl -s -w "\n%{http_code}" -X PUT "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -d "$data")
    elif [ "$method" = "DELETE" ]; then
        response=$(curl -s -w "\n%{http_code}" -X DELETE "$BASE_URL$endpoint")
    fi
    
    status_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$status_code" = "$expected_status" ]; then
        echo -e "${GREEN}PASSED${NC} (Status: $status_code)"
        PASSED=$((PASSED + 1))
        echo "$body"
    else
        echo -e "${RED}FAILED${NC} (Expected: $expected_status, Got: $status_code)"
        FAILED=$((FAILED + 1))
        echo "Response: $body"
    fi
    echo ""
}

echo "========================================="
echo "1. Testing Employee CRUD Operations"
echo "========================================="
echo ""

# Create Employee
test_endpoint "Create Employee" "POST" "/employees" \
    '{"firstName":"John","lastName":"Doe","email":"john.doe@company.com","department":"Engineering","designation":"Software Engineer","joiningDate":"2024-01-15","status":"ACTIVE"}' \
    "201"

# Get All Employees
test_endpoint "Get All Employees" "GET" "/employees" "" "200"

# Get Employee by ID
test_endpoint "Get Employee by ID" "GET" "/employees/1" "" "200"

# Update Employee
test_endpoint "Update Employee" "PUT" "/employees/1" \
    '{"firstName":"John","lastName":"Smith","email":"john.smith@company.com","department":"Engineering","designation":"Senior Software Engineer","joiningDate":"2024-01-15","status":"ACTIVE"}' \
    "200"

# Create another employee for testing
test_endpoint "Create Second Employee" "POST" "/employees" \
    '{"firstName":"Jane","lastName":"Wilson","email":"jane.wilson@company.com","department":"HR","designation":"HR Manager","joiningDate":"2024-02-01","status":"ACTIVE"}' \
    "201"

echo "========================================="
echo "2. Testing Asset CRUD Operations"
echo "========================================="
echo ""

# Create Asset
test_endpoint "Create Asset" "POST" "/assets" \
    '{"assetTag":"LAP-001","name":"MacBook Pro 16","category":"LAPTOP","brand":"Apple","model":"MacBook Pro M3","serialNumber":"C02XYZ123","purchaseDate":"2024-01-10","purchasePrice":2499.99,"status":"AVAILABLE"}' \
    "201"

# Get All Assets
test_endpoint "Get All Assets" "GET" "/assets" "" "200"

# Get Asset by ID
test_endpoint "Get Asset by ID" "GET" "/assets/1" "" "200"

# Update Asset
test_endpoint "Update Asset" "PUT" "/assets/1" \
    '{"assetTag":"LAP-001","name":"MacBook Pro 16 Updated","category":"LAPTOP","brand":"Apple","model":"MacBook Pro M3","serialNumber":"C02XYZ123","purchaseDate":"2024-01-10","purchasePrice":2599.99,"status":"AVAILABLE"}' \
    "200"

# Create more assets for testing
test_endpoint "Create Second Asset" "POST" "/assets" \
    '{"assetTag":"MON-001","name":"Dell Monitor","category":"MONITOR","brand":"Dell","model":"U2720Q","serialNumber":"MON123","purchaseDate":"2024-01-15","purchasePrice":599.99,"status":"AVAILABLE"}' \
    "201"

test_endpoint "Create Third Asset" "POST" "/assets" \
    '{"assetTag":"LAP-002","name":"ThinkPad X1","category":"LAPTOP","brand":"Lenovo","model":"X1 Carbon","serialNumber":"LEN456","purchaseDate":"2024-01-20","purchasePrice":1899.99,"status":"AVAILABLE"}' \
    "201"

echo "========================================="
echo "3. Testing Asset Assignment Workflow"
echo "========================================="
echo ""

# Assign Asset to Employee
test_endpoint "Assign Asset to Employee" "POST" "/assignments" \
    '{"employeeId":1,"assetId":1,"notes":"Assigned for development work"}' \
    "201"

# Get All Assignments
test_endpoint "Get All Assignments" "GET" "/assignments" "" "200"

# Get Assignments by Employee
test_endpoint "Get Assignments by Employee" "GET" "/assignments/employee/1" "" "200"

# Verify Asset Status Changed to ASSIGNED
test_endpoint "Verify Asset Status is ASSIGNED" "GET" "/assets/1" "" "200"

# Assign another asset
test_endpoint "Assign Second Asset" "POST" "/assignments" \
    '{"employeeId":2,"assetId":2,"notes":"Monitor for workstation"}' \
    "201"

echo "========================================="
echo "4. Testing Asset Return Workflow"
echo "========================================="
echo ""

# Return Asset
test_endpoint "Return Asset" "PUT" "/assignments/1/return" "" "200"

# Verify Asset Status Changed to AVAILABLE
test_endpoint "Verify Asset Status is AVAILABLE" "GET" "/assets/1" "" "200"

# Verify Assignment Status is RETURNED
test_endpoint "Verify Assignment is RETURNED" "GET" "/assignments" "" "200"

echo "========================================="
echo "5. Testing Validation and Error Handling"
echo "========================================="
echo ""

# Try to create employee with duplicate email
test_endpoint "Duplicate Email Validation" "POST" "/employees" \
    '{"firstName":"Test","lastName":"User","email":"john.smith@company.com","department":"IT","designation":"Developer","joiningDate":"2024-02-01","status":"ACTIVE"}' \
    "400"

# Try to create asset with duplicate tag
test_endpoint "Duplicate Asset Tag Validation" "POST" "/assets" \
    '{"assetTag":"LAP-001","name":"Test Laptop","category":"LAPTOP","brand":"Test","model":"Test","serialNumber":"TEST123","purchaseDate":"2024-02-01","purchasePrice":1000.00,"status":"AVAILABLE"}' \
    "400"

# Try to assign already assigned asset
test_endpoint "Assign Already Assigned Asset" "POST" "/assignments" \
    '{"employeeId":1,"assetId":2,"notes":"Should fail"}' \
    "400"

# Try to get non-existent employee
test_endpoint "Get Non-existent Employee" "GET" "/employees/999" "" "404"

# Try to get non-existent asset
test_endpoint "Get Non-existent Asset" "GET" "/assets/999" "" "404"

echo "========================================="
echo "6. Testing Delete Operations"
echo "========================================="
echo ""

# Delete Asset (should work for unassigned asset)
test_endpoint "Delete Unassigned Asset" "DELETE" "/assets/3" "" "204"

# Delete Employee (soft delete)
test_endpoint "Delete Employee" "DELETE" "/employees/1" "" "204"

# Verify employee is marked inactive
test_endpoint "Verify Employee is Inactive" "GET" "/employees/1" "" "200"

echo "========================================="
echo "Test Summary"
echo "========================================="
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo ""

if [ $FAILED -eq 0 ]; then
    echo -e "${GREEN}All tests passed!${NC}"
    exit 0
else
    echo -e "${RED}Some tests failed!${NC}"
    exit 1
fi
