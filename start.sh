#!/bin/bash

# Student Management System - Startup Script for Linux/MacOS
# This script starts the Student Management System with proper environment setup

set -e  # Exit on any error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Banner
echo -e "${PURPLE}╔══════════════════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${PURPLE}║${NC}                    ${CYAN}🎓 Student Management System${NC}                       ${PURPLE}║${NC}"
echo -e "${PURPLE}║${NC}                        ${BLUE}Startup Script v1.0${NC}                           ${PURPLE}║${NC}"
echo -e "${PURPLE}╚══════════════════════════════════════════════════════════════════════════════╝${NC}"
echo

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to get Java version (compatible with both GNU and BSD grep)
get_java_version() {
    local version_string=$(java -version 2>&1 | head -1)
    if [[ $version_string =~ version\ \"1\.([0-9]+) ]]; then
        # Java 8 format: "1.8.0_XXX"
        echo "${BASH_REMATCH[1]}"
    elif [[ $version_string =~ version\ \"([0-9]+) ]]; then
        # Java 9+ format: "17.0.1", "21.0.8", etc.
        echo "${BASH_REMATCH[1]}"
    else
        echo "0"
    fi
}

# Function to get Maven version (compatible with both GNU and BSD grep)
get_maven_version() {
    mvn -version 2>&1 | grep "Apache Maven" | sed -E 's/.*Apache Maven ([0-9]+\.[0-9]+\.[0-9]+).*/\1/'
}

# Check Java installation
echo -e "${BLUE}🔍 Checking Java installation...${NC}"
if command_exists java; then
    JAVA_VERSION=$(get_java_version)
    if [ "$JAVA_VERSION" -ge 21 ]; then
        echo -e "${GREEN}✅ Java $JAVA_VERSION found${NC}"
    else
        echo -e "${RED}❌ Java 21+ required, found Java $JAVA_VERSION${NC}"
        echo -e "${YELLOW}📥 Please install Java 21 or higher:${NC}"
        echo -e "   • ${CYAN}Oracle JDK:${NC} https://www.oracle.com/java/technologies/downloads/"
        echo -e "   • ${CYAN}OpenJDK:${NC} https://adoptium.net/"
        echo -e "   • ${CYAN}macOS (Homebrew):${NC} brew install openjdk@21"
        echo -e "   • ${CYAN}Ubuntu/Debian:${NC} sudo apt install openjdk-21-jdk"
        exit 1
    fi
else
    echo -e "${RED}❌ Java not found${NC}"
    echo -e "${YELLOW}📥 Please install Java 21+${NC}"
    exit 1
fi

# Check Maven installation
echo -e "${BLUE}🔍 Checking Maven installation...${NC}"
if command_exists mvn; then
    MAVEN_VERSION=$(get_maven_version)
    echo -e "${GREEN}✅ Maven $MAVEN_VERSION found${NC}"
else
    echo -e "${RED}❌ Maven not found${NC}"
    echo -e "${YELLOW}📥 Please install Maven 3.8+:${NC}"
    echo -e "   • ${CYAN}Download:${NC} https://maven.apache.org/download.cgi"
    echo -e "   • ${CYAN}macOS (Homebrew):${NC} brew install maven"
    echo -e "   • ${CYAN}Ubuntu/Debian:${NC} sudo apt install maven"
    exit 1
fi

# Check if we're in the right directory
if [ ! -f "pom.xml" ]; then
    echo -e "${RED}❌ pom.xml not found${NC}"
    echo -e "${YELLOW}⚠️  Please run this script from the project root directory${NC}"
    exit 1
fi

# Check MySQL connection (optional check)
echo -e "${BLUE}🔍 Checking database configuration...${NC}"
if [ -f "src/main/resources/application.properties" ]; then
    echo -e "${GREEN}✅ Configuration file found${NC}"
    echo -e "${YELLOW}💡 Make sure your MySQL database is running and configured properly${NC}"
else
    echo -e "${YELLOW}⚠️  Configuration file not found, using defaults${NC}"
fi

echo

# Build and start the application
echo -e "${BLUE}🔨 Building application...${NC}"
if mvn clean compile -q; then
    echo -e "${GREEN}✅ Build successful${NC}"
else
    echo -e "${RED}❌ Build failed${NC}"
    echo -e "${YELLOW}🔧 Try running: mvn clean compile${NC}"
    exit 1
fi

echo
echo -e "${BLUE}🚀 Starting Student Management System...${NC}"
echo -e "${CYAN}📝 Note: The application will automatically create database tables on first run${NC}"
echo -e "${CYAN}🛑 Press Ctrl+C to stop the application${NC}"
echo

# Start the application
exec mvn exec:java -Dexec.mainClass="ro.***REMOVED***.alinmiron.App" -q
