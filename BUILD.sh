#!/usr/bin/env bash
# ═══════════════════════════════════════════════════════════════════
# Sentinel — One-Command APK Builder
# Run this script on your local machine (macOS / Linux / WSL)
# Prerequisites: Java 17+, internet connection (for SDK + Gradle)
# ═══════════════════════════════════════════════════════════════════

set -e
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; CYAN='\033[0;36m'; NC='\033[0m'

echo -e "${CYAN}"
echo "  ███████╗███████╗███╗   ██╗████████╗██╗███╗   ██╗███████╗██╗     "
echo "  ██╔════╝██╔════╝████╗  ██║╚══██╔══╝██║████╗  ██║██╔════╝██║     "
echo "  ███████╗█████╗  ██╔██╗ ██║   ██║   ██║██╔██╗ ██║█████╗  ██║     "
echo "  ╚════██║██╔══╝  ██║╚██╗██║   ██║   ██║██║╚██╗██║██╔══╝  ██║     "
echo "  ███████║███████╗██║ ╚████║   ██║   ██║██║ ╚████║███████╗███████╗ "
echo "  ╚══════╝╚══════╝╚═╝  ╚═══╝   ╚═╝   ╚═╝╚═╝  ╚═══╝╚══════╝╚══════╝"
echo -e "${NC}"
echo -e "${CYAN}  Privacy Protocol v1.0 — APK Builder${NC}"
echo ""

# ── Check Java ──────────────────────────────────────────────────────
echo -e "${YELLOW}[1/6] Checking Java...${NC}"
if ! command -v java &> /dev/null; then
    echo -e "${RED}✗ Java not found. Install Java 17+ first:${NC}"
    echo "    macOS:  brew install openjdk@17"
    echo "    Ubuntu: sudo apt install openjdk-17-jdk"
    exit 1
fi
JAVA_VER=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
echo -e "${GREEN}  ✓ Java $JAVA_VER found${NC}"

# ── Install Android SDK (Command Line Tools) ────────────────────────
echo -e "${YELLOW}[2/6] Setting up Android SDK...${NC}"
ANDROID_SDK_ROOT="$HOME/android-sdk"

if [ ! -d "$ANDROID_SDK_ROOT/cmdline-tools/latest" ]; then
    echo "  Downloading Android Command Line Tools..."
    mkdir -p "$ANDROID_SDK_ROOT/cmdline-tools"
    
    if [[ "$OSTYPE" == "darwin"* ]]; then
        CLI_URL="https://dl.google.com/android/repository/commandlinetools-mac-11076708_latest.zip"
    else
        CLI_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
    fi
    
    curl -L "$CLI_URL" -o /tmp/cmdline-tools.zip
    unzip -q /tmp/cmdline-tools.zip -d /tmp/cmdline-extract
    mv /tmp/cmdline-extract/cmdline-tools "$ANDROID_SDK_ROOT/cmdline-tools/latest"
    rm /tmp/cmdline-tools.zip
    echo -e "${GREEN}  ✓ Command Line Tools installed${NC}"
fi

export ANDROID_HOME="$ANDROID_SDK_ROOT"
export PATH="$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin:$ANDROID_SDK_ROOT/platform-tools"

# ── Accept licenses & install SDK packages ──────────────────────────
echo -e "${YELLOW}[3/6] Installing SDK components (build-tools, platform)...${NC}"
yes | sdkmanager --licenses > /dev/null 2>&1 || true
sdkmanager \
    "platform-tools" \
    "platforms;android-35" \
    "build-tools;35.0.0" \
    --sdk_root="$ANDROID_SDK_ROOT" > /dev/null

echo -e "${GREEN}  ✓ SDK components installed${NC}"

# ── Configure build ─────────────────────────────────────────────────
echo -e "${YELLOW}[4/6] Configuring build...${NC}"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Write local.properties
cat > local.properties << LOCALPROPS
sdk.dir=$ANDROID_SDK_ROOT
LOCALPROPS

echo -e "${GREEN}  ✓ local.properties written${NC}"

# ── Build debug APK ─────────────────────────────────────────────────
echo -e "${YELLOW}[5/6] Building debug APK (this takes 2-5 minutes on first run)...${NC}"
echo "      Gradle will download dependencies automatically."
echo ""

chmod +x gradlew
./gradlew assembleDebug --stacktrace 2>&1 | tail -30

# ── Output ──────────────────────────────────────────────────────────
echo -e "${YELLOW}[6/6] Locating APK...${NC}"
APK_PATH=$(find . -name "*.apk" | head -1)

if [ -n "$APK_PATH" ]; then
    APK_SIZE=$(du -sh "$APK_PATH" | cut -f1)
    echo ""
    echo -e "${GREEN}╔══════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║  ✓  APK BUILT SUCCESSFULLY                          ║${NC}"
    echo -e "${GREEN}╠══════════════════════════════════════════════════════╣${NC}"
    echo -e "${GREEN}║  File: $APK_PATH${NC}"
    echo -e "${GREEN}║  Size: $APK_SIZE${NC}"
    echo -e "${GREEN}╚══════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo -e "${CYAN}To install on a connected device:${NC}"
    echo "  adb install $APK_PATH"
    echo ""
    echo -e "${CYAN}To build a RELEASE APK (requires signing key):${NC}"
    echo "  ./gradlew assembleRelease"
else
    echo -e "${RED}✗ APK not found — check build output above${NC}"
    exit 1
fi
