#!/bin/bash

echo "Building JAR files for all platforms..."

# Clean first
echo "Cleaning..."
./mvnw clean

# Remove any existing JAR files from previous builds
echo "Removing existing JAR files..."
rm -f target/*.jar
rm -rf target/jars
mkdir -p target/jars

# Build for Mac x86
echo "Building Mac x86..."
./mvnw package -Pmac-x86 -q
if [ -f "target/server_x86.jar" ]; then
    cp target/server_x86.jar target/jars/server_mac_x86.jar
fi
if [ -f "target/client_x86.jar" ]; then
    cp target/client_x86.jar target/jars/client_mac_x86.jar
fi
# Clean intermediate files
rm -f target/*.jar target/temp-*.jar

# Build for Mac ARM
echo "Building Mac ARM..."
./mvnw package -Pmac-arm -q
if [ -f "target/server_arm.jar" ]; then
    cp target/server_arm.jar target/jars/server_mac_arm.jar
fi
if [ -f "target/client_arm.jar" ]; then
    cp target/client_arm.jar target/jars/client_mac_arm.jar
fi
# Clean intermediate files
rm -f target/*.jar target/temp-*.jar

# Build for Windows x86
echo "Building Windows x86..."
./mvnw package -Pwin-x86 -q
if [ -f "target/server_x86.jar" ]; then
    cp target/server_x86.jar target/jars/server_win_x86.jar
fi
if [ -f "target/client_x86.jar" ]; then
    cp target/client_x86.jar target/jars/client_win_x86.jar
fi
# Clean intermediate files
rm -f target/*.jar target/temp-*.jar

# Build for Linux x86
echo "Building Linux x86..."
./mvnw package -Plinux-x86 -q
if [ -f "target/server_x86.jar" ]; then
    cp target/server_x86.jar target/jars/server_linux_x86.jar
fi
if [ -f "target/client_x86.jar" ]; then
    cp target/client_x86.jar target/jars/client_linux_x86.jar
fi
# Clean intermediate files
rm -f target/*.jar target/temp-*.jar

echo "Build complete! JAR files available in target/jars/"
ls -la target/jars/