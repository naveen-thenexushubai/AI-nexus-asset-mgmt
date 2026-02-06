#!/bin/bash

# Ai Nexus Asset Management System - Service Manager
# This script helps you manage local development services

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_info() {
    echo -e "${BLUE}ℹ ${1}${NC}"
}

print_success() {
    echo -e "${GREEN}✓ ${1}${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ ${1}${NC}"
}

print_error() {
    echo -e "${RED}✗ ${1}${NC}"
}

# Function to check if a port is in use
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        return 0  # Port is in use
    else
        return 1  # Port is free
    fi
}

# Function to get PID using a port
get_pid_on_port() {
    local port=$1
    lsof -ti:$port 2>/dev/null || echo ""
}

# Function to check service status
check_status() {
    print_info "Checking service status..."
    echo ""
    
    # Check PostgreSQL (port 5433)
    if check_port 5433; then
        local pid=$(get_pid_on_port 5433)
        print_success "PostgreSQL is running on port 5433 (PID: $pid)"
    else
        print_warning "PostgreSQL is NOT running on port 5433"
    fi
    
    # Check Backend (port 8080)
    if check_port 8080; then
        local pid=$(get_pid_on_port 8080)
        print_success "Backend is running on port 8080 (PID: $pid)"
    else
        print_warning "Backend is NOT running on port 8080"
    fi
    
    # Check Frontend (port 3000)
    if check_port 3000; then
        local pid=$(get_pid_on_port 3000)
        print_success "Frontend is running on port 3000 (PID: $pid)"
    else
        print_warning "Frontend is NOT running on port 3000"
    fi
    
    echo ""
}

# Function to stop a service by port
stop_service() {
    local port=$1
    local service_name=$2
    
    if check_port $port; then
        local pid=$(get_pid_on_port $port)
        print_info "Stopping $service_name (PID: $pid)..."
        kill -9 $pid 2>/dev/null || true
        sleep 1
        
        if ! check_port $port; then
            print_success "$service_name stopped successfully"
        else
            print_error "Failed to stop $service_name"
        fi
    else
        print_warning "$service_name is not running"
    fi
}

# Function to stop all services
stop_all() {
    print_info "Stopping all services..."
    echo ""
    
    stop_service 3000 "Frontend"
    stop_service 8080 "Backend"
    stop_service 5433 "PostgreSQL"
    
    echo ""
    print_success "All services stopped"
}

# Function to start PostgreSQL
start_postgres() {
    print_info "Starting PostgreSQL..."
    
    if check_port 5433; then
        print_warning "PostgreSQL is already running on port 5433"
        return
    fi
    
    # Check if Docker is available
    if command -v docker &> /dev/null; then
        print_info "Starting PostgreSQL via Docker..."
        docker compose up postgres -d
        sleep 3
        
        if check_port 5433; then
            print_success "PostgreSQL started successfully"
        else
            print_error "Failed to start PostgreSQL"
        fi
    else
        print_warning "Docker not found. Please start PostgreSQL manually:"
        echo "  brew services start postgresql@15"
    fi
}

# Function to start backend
start_backend() {
    print_info "Starting Backend..."
    
    if check_port 8080; then
        print_warning "Backend is already running on port 8080"
        return
    fi
    
    if ! check_port 5433; then
        print_error "PostgreSQL is not running. Start it first with: $0 start-postgres"
        return 1
    fi
    
    print_info "Backend will start in a new terminal window..."
    print_info "Command: cd backend && SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run"
    echo ""
    print_warning "Please run the above command in a new terminal window"
}

# Function to start frontend
start_frontend() {
    print_info "Starting Frontend..."
    
    if check_port 3000; then
        print_warning "Frontend is already running on port 3000"
        return
    fi
    
    print_info "Frontend will start in a new terminal window..."
    print_info "Command: cd frontend && npm start"
    echo ""
    print_warning "Please run the above command in a new terminal window"
}

# Function to start all services
start_all() {
    print_info "Starting all services..."
    echo ""
    
    start_postgres
    echo ""
    
    print_info "To start Backend and Frontend, run these commands in separate terminals:"
    echo ""
    echo "Terminal 1 (Backend):"
    echo "  cd backend && SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/assetdb mvn spring-boot:run"
    echo ""
    echo "Terminal 2 (Frontend):"
    echo "  cd frontend && npm start"
    echo ""
}

# Function to restart all services
restart_all() {
    print_info "Restarting all services..."
    echo ""
    
    stop_all
    sleep 2
    start_all
}

# Function to show help
show_help() {
    echo "Ai Nexus Asset Management System - Service Manager"
    echo ""
    echo "Usage: $0 [command]"
    echo ""
    echo "Commands:"
    echo "  status          Check status of all services"
    echo "  start           Start all services"
    echo "  stop            Stop all services"
    echo "  restart         Restart all services"
    echo "  start-postgres  Start only PostgreSQL"
    echo "  start-backend   Show command to start Backend"
    echo "  start-frontend  Show command to start Frontend"
    echo "  stop-postgres   Stop only PostgreSQL"
    echo "  stop-backend    Stop only Backend"
    echo "  stop-frontend   Stop only Frontend"
    echo "  help            Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 status       # Check what's running"
    echo "  $0 stop         # Stop all services"
    echo "  $0 start        # Start all services"
    echo ""
}

# Main script logic
case "${1:-help}" in
    status)
        check_status
        ;;
    start)
        start_all
        ;;
    stop)
        stop_all
        ;;
    restart)
        restart_all
        ;;
    start-postgres)
        start_postgres
        ;;
    start-backend)
        start_backend
        ;;
    start-frontend)
        start_frontend
        ;;
    stop-postgres)
        stop_service 5433 "PostgreSQL"
        ;;
    stop-backend)
        stop_service 8080 "Backend"
        ;;
    stop-frontend)
        stop_service 3000 "Frontend"
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        print_error "Unknown command: $1"
        echo ""
        show_help
        exit 1
        ;;
esac
