#!/data/data/com.termux/files/usr/bin/bash

# MyFirstApp - Build and Install Script
# This script builds the Android app and installs it on the device

set -e  # Exit on error

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Project directory
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APK_PATH="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}  MyFirstApp - Build and Install${NC}"
echo -e "${BLUE}========================================${NC}"
echo

# Set Android SDK environment variables
export ANDROID_HOME=~/android-sdk
export ANDROID_SDK_ROOT=~/android-sdk

# Navigate to project directory
cd "$PROJECT_DIR"

# Parse command line arguments
CLEAN_BUILD=false
SKIP_INSTALL=false

while [[ $# -gt 0 ]]; do
    case $1 in
        -c|--clean)
            CLEAN_BUILD=true
            shift
            ;;
        -s|--skip-install)
            SKIP_INSTALL=true
            shift
            ;;
        -h|--help)
            echo "Usage: $0 [OPTIONS]"
            echo
            echo "Options:"
            echo "  -c, --clean          Clean build (run gradle clean first)"
            echo "  -s, --skip-install   Build only, skip installation"
            echo "  -h, --help           Show this help message"
            echo
            exit 0
            ;;
        *)
            echo -e "${RED}Unknown option: $1${NC}"
            echo "Use -h or --help for usage information"
            exit 1
            ;;
    esac
done

# Clean build if requested
if [ "$CLEAN_BUILD" = true ]; then
    echo -e "${YELLOW}Cleaning previous build...${NC}"
    gradle clean
    echo
fi

# Build the APK
echo -e "${BLUE}Building debug APK...${NC}"
gradle assembleDebug

# Check if build was successful
if [ ! -f "$APK_PATH" ]; then
    echo -e "${RED}Build failed! APK not found at: $APK_PATH${NC}"
    exit 1
fi

APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
echo
echo -e "${GREEN}Build successful!${NC}"
echo -e "APK created: ${GREEN}$APK_PATH${NC}"
echo -e "APK size: ${GREEN}$APK_SIZE${NC}"
echo

# Install the APK if not skipped
if [ "$SKIP_INSTALL" = false ]; then
    echo -e "${BLUE}Installing APK...${NC}"

    # Check if termux-open is available
    if command -v termux-open &> /dev/null; then
        termux-open "$APK_PATH"
        echo -e "${GREEN}APK installation initiated!${NC}"
        echo -e "Please check your device for the installation prompt."
    else
        echo -e "${YELLOW}termux-open not found. Copying APK to downloads...${NC}"

        # Try to copy to storage
        if [ -d ~/storage/downloads ]; then
            cp "$APK_PATH" ~/storage/downloads/MyFirstApp-debug.apk
            echo -e "${GREEN}APK copied to: ~/storage/downloads/MyFirstApp-debug.apk${NC}"
            echo -e "Please use a file manager to install the APK."
        else
            echo -e "${YELLOW}Storage not setup. Run 'termux-setup-storage' first.${NC}"
            echo -e "Or manually copy the APK from: $APK_PATH"
        fi
    fi
else
    echo -e "${YELLOW}Skipping installation (--skip-install flag used)${NC}"
    echo -e "To install manually, run: termux-open $APK_PATH"
fi

echo
echo -e "${BLUE}========================================${NC}"
echo -e "${GREEN}Done!${NC}"
echo -e "${BLUE}========================================${NC}"
