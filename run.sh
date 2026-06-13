#!/bin/bash
# run.sh — Compile and run the Library Management System
# Usage: chmod +x run.sh && ./run.sh

echo "=== Library Management System ==="
echo ""

# Create output directory
mkdir -p out
mkdir -p data

# Compile
echo "Compiling..."
javac -sourcepath src -d out $(find src -name "*.java")

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "Running..."
    echo "────────────────────────────────"
    java -cp out library.Main
else
    echo "Compilation failed. Check errors above."
    exit 1
fi
