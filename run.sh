#!/usr/bin/env bash

set -e

cd "$(dirname "$0")"

echo "================================"
echo " Starting Theater Application"
echo "================================"

if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed."
    exit 1
fi

echo "Java version:"
java -version

if [ ! -f "./mvnw" ]; then
    echo "Error: Maven Wrapper not found."
    exit 1
fi

echo "Starting Spring Boot application..."

./mvnw spring-boot:run
