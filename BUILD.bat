@echo off
REM ═══════════════════════════════════════════════════════════════════
REM Sentinel — One-Command APK Builder for Windows
REM Run from PowerShell or CMD in this project folder
REM Prerequisites: Java 17+, internet connection
REM ═══════════════════════════════════════════════════════════════════

echo.
echo  ███████╗███████╗███╗   ██╗████████╗██╗███╗   ██╗███████╗██╗
echo  ██╔════╝██╔════╝████╗  ██║╚══██╔══╝██║████╗  ██║██╔════╝██║
echo  ███████╗█████╗  ██╔██╗ ██║   ██║   ██║██╔██╗ ██║█████╗  ██║
echo  ╚════██║██╔══╝  ██║╚██╗██║   ██║   ██║██║╚██╗██║██╔══╝  ██║
echo  ███████║███████╗██║ ╚████║   ██║   ██║██║ ╚████║███████╗███████╗
echo  ╚══════╝╚══════╝╚═╝  ╚═══╝   ╚═╝   ╚═╝╚═╝  ╚═══╝╚══════╝╚══════╝
echo.
echo  Privacy Protocol v1.0 - APK Builder (Windows)
echo.

REM Check Java
echo [1/5] Checking Java...
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java not found.
    echo Install from: https://adoptium.net/
    pause
    exit /b 1
)
echo   OK: Java found

REM Set Android SDK path
set ANDROID_SDK=%USERPROFILE%\android-sdk
set ANDROID_HOME=%ANDROID_SDK%

REM Download SDK if needed
if not exist "%ANDROID_SDK%\cmdline-tools\latest\bin\sdkmanager.bat" (
    echo [2/5] Downloading Android Command Line Tools...
    
    if not exist "%ANDROID_SDK%\cmdline-tools" mkdir "%ANDROID_SDK%\cmdline-tools"
    
    powershell -Command "Invoke-WebRequest -Uri 'https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip' -OutFile '%TEMP%\cmdline-tools.zip'"
    powershell -Command "Expand-Archive -Path '%TEMP%\cmdline-tools.zip' -DestinationPath '%TEMP%\cmdline-extract' -Force"
    move "%TEMP%\cmdline-extract\cmdline-tools" "%ANDROID_SDK%\cmdline-tools\latest"
    echo   OK: Command Line Tools installed
) else (
    echo [2/5] Android SDK already present
)

set PATH=%PATH%;%ANDROID_SDK%\cmdline-tools\latest\bin;%ANDROID_SDK%\platform-tools

REM Install SDK components
echo [3/5] Installing SDK components...
echo y | sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" --sdk_root="%ANDROID_SDK%" >nul
echo   OK: SDK components ready

REM Write local.properties
echo [4/5] Writing local.properties...
echo sdk.dir=%ANDROID_SDK:\=\\% > local.properties
echo   OK: local.properties written

REM Build
echo [5/5] Building APK...
echo       First build downloads Gradle + all dependencies (~500MB)
echo       This takes 3-8 minutes. Please wait...
echo.

call gradlew.bat assembleDebug

REM Find APK
for /r %%f in (*.apk) do (
    echo.
    echo ╔══════════════════════════════════════════════╗
    echo ║  SUCCESS: APK Built!                        ║
    echo ╠══════════════════════════════════════════════╣
    echo ║  %%f
    echo ╚══════════════════════════════════════════════╝
    echo.
    echo Install on device:
    echo   adb install "%%f"
    goto :done
)

echo ERROR: APK not found. Check output above.
:done
pause
