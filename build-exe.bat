@echo off
echo ============================================
echo Building E-Banking Windows Executable
echo ============================================

REM Clean previous builds
if exist bin rmdir /s /q bin
if exist dist rmdir /s /q dist
mkdir bin

echo.
echo [1/4] Compiling Java files...

REM Create a list of all Java files
dir /s /B src\*.java > sources.txt

REM Compile all Java files
javac -d bin -cp "lib/*" @sources.txt
if errorlevel 1 (
    echo ERROR: Compilation failed!
    del sources.txt
    pause
    exit /b 1
)

REM Clean up
del sources.txt

echo [2/4] Creating JAR file...
cd bin
jar cfe e-banking.jar ebanking.Main .
if errorlevel 1 (
    echo ERROR: JAR creation failed!
    cd ..
    pause
    exit /b 1
)
cd ..

REM Copy data and dependencies
echo [3/4] Copying resources...
REM Copy data files for development mode (inside JAR as resources)
if not exist bin\data mkdir bin\data
xcopy /Y src\ebanking\data\*.json bin\data\

REM Also copy to src path for backward compatibility
if not exist bin\src\ebanking\data mkdir bin\src\ebanking\data
xcopy /Y src\ebanking\data\*.json bin\src\ebanking\data\

REM Copy dependencies
if not exist bin\lib mkdir bin\lib
xcopy /Y lib\*.jar bin\lib\

echo [4/4] Creating Windows executable...
jpackage ^
    --input bin ^
    --name "E-Banking-TUC" ^
    --main-jar e-banking.jar ^
    --main-class ebanking.Main ^
    --type app-image ^
    --app-version 1.0 ^
    --description "E-Banking System - Technical University of Crete" ^
    --vendor "TUC" ^
    --win-console ^
    --dest dist

REM Copy data folder to the executable directory for production mode
echo.
echo Copying data files to executable directory...
if not exist dist\E-Banking-TUC\data mkdir dist\E-Banking-TUC\data
xcopy /Y src\ebanking\data\*.json dist\E-Banking-TUC\data\

if errorlevel 1 (
    echo ERROR: jpackage failed!
    echo Make sure you have JDK 14 or later installed.
    pause
    exit /b 1
)

echo.
echo ============================================
echo SUCCESS! Executable created in dist folder
echo ============================================
echo.
echo Run: dist\E-Banking-TUC\E-Banking-TUC.exe
echo.
echo The entire "E-Banking-TUC" folder is portable.
echo You can copy it anywhere or compress it to ZIP.
echo.
pause
