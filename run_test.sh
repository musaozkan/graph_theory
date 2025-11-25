#!/bin/bash
# Compile
javac src/*.java -d bin

# Run with default input (Kevin Bacon)
echo "" | java -cp bin KevinBacon
