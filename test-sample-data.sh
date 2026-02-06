#!/bin/bash

# Test script to populate the database with sample data and verify performance
# Creates 25 employees, 50 assets, and 30 assignments

BASE_URL="http://localhost:8080"
API_EMPLOYEES="$BASE_URL/api/employees"
API_ASSETS="$BASE_URL/api/assets"
API_ASSIGNMENTS="$BASE_URL/api/assignments"

echo "=========================================="
echo "Asset Management System - Sample Data Test"
echo "=========================================="
echo ""

# Check if backend is running
echo "Checking if backend is running..."
if ! curl -s "$API_EMPLOYEES" > /dev/null 2>&1; then
    echo "❌ Backend is not running at $BASE_URL"
    echo "Please start the backend first: docker compose up -d"
    exit 1
fi
echo "✅ Backend is running"
echo ""

# Arrays for generating sample data
FIRST_NAMES=("John" "Jane" "Michael" "Sarah" "David" "Emily" "Robert" "Lisa" "James" "Mary" "William" "Patricia" "Richard" "Jennifer" "Thomas" "Linda" "Charles" "Barbara" "Daniel" "Elizabeth" "Matthew" "Susan" "Anthony" "Jessica" "Mark")
LAST_NAMES=("Smith" "Johnson" "Williams" "Brown" "Jones" "Garcia" "Miller" "Davis" "Rodriguez" "Martinez" "Hernandez" "Lopez" "Gonzalez" "Wilson" "Anderson" "Thomas" "Taylor" "Moore" "Jackson" "Martin" "Lee" "Perez" "Thompson" "White" "Harris")
DEPARTMENTS=("Engineering" "Marketing" "Sales" "HR" "Finance" "Operations" "IT" "Design" "Product" "Support")
DESIGNATIONS=("Software Engineer" "Senior Engineer" "Manager" "Director" "Analyst" "Specialist" "Coordinator" "Lead" "Associate" "Executive")

ASSET_CATEGORIES=("LAPTOP" "MONITOR" "PHONE" "KEYBOARD" "MOUSE" "HEADSET" "LICENSE" "OTHER")
BRANDS_LAPTOP=("Apple" "Dell" "HP" "Lenovo" "Microsoft")
BRANDS_MONITOR=("Dell" "LG" "Samsung" "BenQ" "ASUS")
BRANDS_PHONE=("Apple" "Samsung" "Google" "OnePlus")
BRANDS_OTHER=("Logitech" "Microsoft" "Apple" "Razer" "Corsair")

# Function to measure API response time
measure_response_time() {
    local url=$1
    local start=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    curl -s -o /dev/null -w "%{http_code}" "$url" > /dev/null
    local end=$(perl -MTime::HiRes=time -e 'printf "%.0f\n", time * 1000')
    local duration=$((end - start))
    echo $duration
}

# Create 25 employees
echo "Creating 25 employees..."
EMPLOYEE_IDS=()
for i in {1..25}; do
    FIRST_NAME=${FIRST_NAMES[$((i-1))]}
    LAST_NAME=${LAST_NAMES[$((i-1))]}
    EMAIL=$(echo "${FIRST_NAME}.${LAST_NAME}@company.com" | tr '[:upper:]' '[:lower:]')
    DEPARTMENT=${DEPARTMENTS[$((RANDOM % ${#DEPARTMENTS[@]}))]}
    DESIGNATION=${DESIGNATIONS[$((RANDOM % ${#DESIGNATIONS[@]}))]}
    JOINING_DATE="2024-0$((RANDOM % 9 + 1))-$((RANDOM % 28 + 1))"
    
    RESPONSE=$(curl -s -X POST "$API_EMPLOYEES" \
        -H "Content-Type: application/json" \
        -d "{
            \"firstName\": \"$FIRST_NAME\",
            \"lastName\": \"$LAST_NAME\",
            \"email\": \"$EMAIL\",
            \"department\": \"$DEPARTMENT\",
            \"designation\": \"$DESIGNATION\",
            \"joiningDate\": \"$JOINING_DATE\",
            \"status\": \"ACTIVE\"
        }")
    
    EMPLOYEE_ID=$(echo $RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -1)
    if [ ! -z "$EMPLOYEE_ID" ]; then
        EMPLOYEE_IDS+=($EMPLOYEE_ID)
        echo "  ✅ Created employee $i: $FIRST_NAME $LAST_NAME (ID: $EMPLOYEE_ID)"
    else
        echo "  ❌ Failed to create employee $i"
    fi
done
echo "✅ Created ${#EMPLOYEE_IDS[@]} employees"
echo ""

# Create 50 assets
echo "Creating 50 assets..."
ASSET_IDS=()
for i in {1..50}; do
    CATEGORY=${ASSET_CATEGORIES[$((RANDOM % ${#ASSET_CATEGORIES[@]}))]}
    
    case $CATEGORY in
        "LAPTOP")
            BRAND=${BRANDS_LAPTOP[$((RANDOM % ${#BRANDS_LAPTOP[@]}))]}
            NAME="$BRAND Laptop"
            MODEL="Model-$((RANDOM % 10 + 1))"
            ;;
        "MONITOR")
            BRAND=${BRANDS_MONITOR[$((RANDOM % ${#BRANDS_MONITOR[@]}))]}
            NAME="$BRAND Monitor"
            MODEL="$((RANDOM % 3 + 24))inch-4K"
            ;;
        "PHONE")
            BRAND=${BRANDS_PHONE[$((RANDOM % ${#BRANDS_PHONE[@]}))]}
            NAME="$BRAND Phone"
            MODEL="Model-$((RANDOM % 15 + 1))"
            ;;
        *)
            BRAND=${BRANDS_OTHER[$((RANDOM % ${#BRANDS_OTHER[@]}))]}
            NAME="$BRAND $CATEGORY"
            MODEL="Standard"
            ;;
    esac
    
    ASSET_TAG=$(printf "AST-%03d" $i)
    SERIAL_NUMBER="SN$(date +%s)$RANDOM"
    PURCHASE_DATE="2024-0$((RANDOM % 9 + 1))-$((RANDOM % 28 + 1))"
    PURCHASE_PRICE=$((RANDOM % 2000 + 500))
    
    RESPONSE=$(curl -s -X POST "$API_ASSETS" \
        -H "Content-Type: application/json" \
        -d "{
            \"assetTag\": \"$ASSET_TAG\",
            \"name\": \"$NAME\",
            \"category\": \"$CATEGORY\",
            \"brand\": \"$BRAND\",
            \"model\": \"$MODEL\",
            \"serialNumber\": \"$SERIAL_NUMBER\",
            \"purchaseDate\": \"$PURCHASE_DATE\",
            \"purchasePrice\": $PURCHASE_PRICE,
            \"status\": \"AVAILABLE\"
        }")
    
    ASSET_ID=$(echo $RESPONSE | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -1)
    if [ ! -z "$ASSET_ID" ]; then
        ASSET_IDS+=($ASSET_ID)
        echo "  ✅ Created asset $i: $NAME (ID: $ASSET_ID)"
    else
        echo "  ❌ Failed to create asset $i"
    fi
done
echo "✅ Created ${#ASSET_IDS[@]} assets"
echo ""

# Create 30 assignments
echo "Creating 30 assignments..."
ASSIGNMENT_COUNT=0
for i in {1..30}; do
    # Pick random employee and asset
    if [ ${#EMPLOYEE_IDS[@]} -eq 0 ] || [ ${#ASSET_IDS[@]} -eq 0 ]; then
        echo "  ⚠️  Cannot create assignments: no employees or assets available"
        break
    fi
    
    EMPLOYEE_ID=${EMPLOYEE_IDS[$((RANDOM % ${#EMPLOYEE_IDS[@]}))]}
    ASSET_ID=${ASSET_IDS[$((RANDOM % ${#ASSET_IDS[@]}))]}
    
    NOTES="Assignment for project work - Test assignment $i"
    
    RESPONSE=$(curl -s -X POST "$API_ASSIGNMENTS" \
        -H "Content-Type: application/json" \
        -d "{
            \"employeeId\": $EMPLOYEE_ID,
            \"assetId\": $ASSET_ID,
            \"notes\": \"$NOTES\"
        }")
    
    if echo $RESPONSE | grep -q '"id"'; then
        ASSIGNMENT_COUNT=$((ASSIGNMENT_COUNT + 1))
        echo "  ✅ Created assignment $i: Employee $EMPLOYEE_ID -> Asset $ASSET_ID"
    else
        echo "  ⚠️  Assignment $i skipped (asset may already be assigned)"
    fi
done
echo "✅ Created $ASSIGNMENT_COUNT assignments"
echo ""

# Performance Testing
echo "=========================================="
echo "Performance Testing"
echo "=========================================="
echo ""

# Test API response times
echo "Testing API response times (requirement: < 500ms)..."

# Test GET all employees
RESPONSE_TIME=$(measure_response_time "$API_EMPLOYEES")
echo "  GET /api/employees: ${RESPONSE_TIME}ms"
if [ $RESPONSE_TIME -lt 500 ]; then
    echo "    ✅ PASS (< 500ms)"
else
    echo "    ❌ FAIL (>= 500ms)"
fi

# Test GET all assets
RESPONSE_TIME=$(measure_response_time "$API_ASSETS")
echo "  GET /api/assets: ${RESPONSE_TIME}ms"
if [ $RESPONSE_TIME -lt 500 ]; then
    echo "    ✅ PASS (< 500ms)"
else
    echo "    ❌ FAIL (>= 500ms)"
fi

# Test GET all assignments
RESPONSE_TIME=$(measure_response_time "$API_ASSIGNMENTS")
echo "  GET /api/assignments: ${RESPONSE_TIME}ms"
if [ $RESPONSE_TIME -lt 500 ]; then
    echo "    ✅ PASS (< 500ms)"
else
    echo "    ❌ FAIL (>= 500ms)"
fi

# Test GET single employee
if [ ${#EMPLOYEE_IDS[@]} -gt 0 ]; then
    RESPONSE_TIME=$(measure_response_time "$API_EMPLOYEES/${EMPLOYEE_IDS[0]}")
    echo "  GET /api/employees/{id}: ${RESPONSE_TIME}ms"
    if [ $RESPONSE_TIME -lt 500 ]; then
        echo "    ✅ PASS (< 500ms)"
    else
        echo "    ❌ FAIL (>= 500ms)"
    fi
fi

echo ""
echo "=========================================="
echo "Summary"
echo "=========================================="
echo "✅ Employees created: ${#EMPLOYEE_IDS[@]}/25"
echo "✅ Assets created: ${#ASSET_IDS[@]}/50"
echo "✅ Assignments created: $ASSIGNMENT_COUNT/30"
echo ""
echo "Access the application:"
echo "  Frontend: http://localhost:3000"
echo "  Backend API: http://localhost:8080"
echo "  Swagger UI: http://localhost:8080/swagger-ui.html"
echo ""
echo "Test completed successfully! ✅"
