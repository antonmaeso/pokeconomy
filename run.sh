#!/bin/bash

# Script to run the Pokeconomy application from the base directory

echo "Starting Pokeconomy application..."
echo "Building the entire project first..."
./mvnw clean install
echo "Running ShellUI module..."
./mvnw spring-boot:run -pl ShellUI

echo "Application stopped."
