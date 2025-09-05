#!/bin/bash

# E6Data Coding Challenge - Runner Script
# Starts 3 engine instances and the driver program

set -e

# Check if input.txt argument is provided
if [ $# -ne 1 ]; then
    echo "Usage: $0 input.txt"
    exit 1
fi

INPUT_FILE="$1"

# Check if input file exists
if [ ! -f "$INPUT_FILE" ]; then
    echo "Error: Input file '$INPUT_FILE' not found"
    exit 1
fi

# Build the project if needed
echo "Building project..."
mvn clean package -q > /dev/null 2>&1

# Check if JARs exist (use the main Spring Boot JAR for both)
MAIN_JAR="target/distributed-join-agg-challenge-1.0.0.jar"
ENGINE_JAR="$MAIN_JAR"
DRIVER_JAR="$MAIN_JAR"

if [ ! -f "$MAIN_JAR" ]; then
    echo "Error: Main JAR not found at $MAIN_JAR"
    exit 1
fi

# Function to cleanup background processes on exit
cleanup() {
    echo "Shutting down engines..." >&2
    kill $ENGINE1_PID $ENGINE2_PID $ENGINE3_PID 2>/dev/null || true
    wait 2>/dev/null || true
}
trap cleanup EXIT INT TERM

# Start 3 engine instances in background  
echo "Starting engine instances..." >&2

SPRING_PROFILES_ACTIVE=engine java -Dserver.port=8081 -jar "$ENGINE_JAR" 1 > engine1.log 2>&1 &
ENGINE1_PID=$!

SPRING_PROFILES_ACTIVE=engine java -Dserver.port=8082 -jar "$ENGINE_JAR" 2 > engine2.log 2>&1 &
ENGINE2_PID=$!

SPRING_PROFILES_ACTIVE=engine java -Dserver.port=8083 -jar "$ENGINE_JAR" 3 > engine3.log 2>&1 &
ENGINE3_PID=$!

# Give engines more time to start up (Spring Boot needs time)
echo "Waiting for engines to start up..." >&2
sleep 15

# Check if engines are running
if ! kill -0 $ENGINE1_PID 2>/dev/null; then
    echo "Error: Engine 1 failed to start" >&2
    exit 1
fi

if ! kill -0 $ENGINE2_PID 2>/dev/null; then
    echo "Error: Engine 2 failed to start" >&2
    exit 1
fi

if ! kill -0 $ENGINE3_PID 2>/dev/null; then
    echo "Error: Engine 3 failed to start" >&2
    exit 1
fi

echo "All engines started successfully" >&2

# Run the driver program (output goes to stdout)  
java -Dspring.main.class=com.e6data.challenge.DriverProgram -jar "$DRIVER_JAR" "$INPUT_FILE"

# Exit code from driver program
EXIT_CODE=$?

# Cleanup will happen automatically due to trap
exit $EXIT_CODE
