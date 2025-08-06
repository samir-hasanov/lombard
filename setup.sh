#!/bin/bash

# Lombard System Setup Script
# This script sets up the complete Lombard system

echo "🚀 Lombard System Setup Starting..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if PostgreSQL is running
check_postgres() {
    print_status "Checking PostgreSQL connection..."
    if pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
        print_success "PostgreSQL is running"
        return 0
    else
        print_error "PostgreSQL is not running. Please start PostgreSQL first."
        return 1
    fi
}

# Check if Redis is running
check_redis() {
    print_status "Checking Redis connection..."
    if redis-cli ping > /dev/null 2>&1; then
        print_success "Redis is running"
        return 0
    else
        print_warning "Redis is not running. Some features may not work optimally."
        return 1
    fi
}

# Create database and run migrations
setup_database() {
    print_status "Setting up database..."
    
    # Create database if it doesn't exist
    psql -h localhost -U postgres -c "CREATE DATABASE lombard;" 2>/dev/null || print_warning "Database 'lombard' already exists or could not be created"
    
    # Run migration scripts
    print_status "Running database migrations..."
    
    # Create indexes
    psql -h localhost -U postgres -d lombard -f src/main/resources/db/migration/V1__Create_Indexes.sql
    if [ $? -eq 0 ]; then
        print_success "Database indexes created successfully"
    else
        print_error "Failed to create database indexes"
    fi
    
    # Insert initial data
    psql -h localhost -U postgres -d lombard -f src/main/resources/db/migration/V2__Create_Initial_Data.sql
    if [ $? -eq 0 ]; then
        print_success "Initial data inserted successfully"
    else
        print_error "Failed to insert initial data"
    fi
}

# Build the application
build_application() {
    print_status "Building Lombard application..."
    
    # Clean and build
    ./gradlew clean build -x test
    if [ $? -eq 0 ]; then
        print_success "Application built successfully"
    else
        print_error "Failed to build application"
        exit 1
    fi
}

# Start the application
start_application() {
    print_status "Starting Lombard application..."
    
    # Run the application
    ./gradlew bootRun &
    APP_PID=$!
    
    # Wait for application to start
    sleep 10
    
    # Check if application is running
    if curl -s http://localhost:8085/actuator/health > /dev/null; then
        print_success "Application started successfully on http://localhost:8085"
        echo "PID: $APP_PID"
    else
        print_error "Application failed to start"
        kill $APP_PID 2>/dev/null
        exit 1
    fi
}

# Setup frontend
setup_frontend() {
    print_status "Setting up frontend..."
    
    cd ../lombardpanel
    
    # Install dependencies
    npm install
    if [ $? -eq 0 ]; then
        print_success "Frontend dependencies installed"
    else
        print_error "Failed to install frontend dependencies"
        exit 1
    fi
    
    # Start frontend
    print_status "Starting frontend..."
    npm start &
    FRONTEND_PID=$!
    
    sleep 5
    
    if curl -s http://localhost:3000 > /dev/null; then
        print_success "Frontend started successfully on http://localhost:3000"
        echo "Frontend PID: $FRONTEND_PID"
    else
        print_warning "Frontend may not be accessible yet"
    fi
    
    cd ../lombard
}

# Main setup function
main() {
    echo "=========================================="
    echo "    Lombard System Setup Script"
    echo "=========================================="
    
    # Check prerequisites
    check_postgres
    check_redis
    
    # Setup database
    setup_database
    
    # Build and start backend
    build_application
    start_application
    
    # Setup frontend
    setup_frontend
    
    echo ""
    echo "=========================================="
    echo "    Setup Complete!"
    echo "=========================================="
    echo ""
    echo "🌐 Frontend: http://localhost:3000"
    echo "🔧 Backend API: http://localhost:8085"
    echo "📊 Health Check: http://localhost:8085/actuator/health"
    echo "📈 Metrics: http://localhost:8085/actuator/metrics"
    echo ""
    echo "👤 Default Admin User:"
    echo "   Username: admin"
    echo "   Password: admin123"
    echo ""
    echo "📝 Next Steps:"
    echo "1. Open http://localhost:3000 in your browser"
    echo "2. Login with admin/admin123"
    echo "3. Start adding customers, credits, and pledges"
    echo ""
    echo "🛠️  To stop the application:"
    echo "   Backend: kill $APP_PID"
    echo "   Frontend: kill $FRONTEND_PID"
    echo ""
}

# Run main function
main "$@" 