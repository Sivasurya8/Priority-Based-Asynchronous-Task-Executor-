@echo off
echo Cleaning previous build...
rmdir /s /q out
mkdir out

echo Compiling...
javac -d out src/main/java/com/scheduler/*.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b %errorlevel%
)

echo Running Main Demo...
echo ========================================================
java -cp out com.scheduler.Main
echo ========================================================
pause
