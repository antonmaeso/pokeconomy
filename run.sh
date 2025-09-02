#!/bin/bash

# Script to run the Pokeconomy application from the base directory

echo "Starting Pokeconomy application..."
echo "Building the entire project first..."
./mvnw clean package
echo "Running ShellUI module..."
java -jar ./ShellUI/target/ShellUI-0.0.1-SNAPSHOT.jar
echo "Application stopped."
