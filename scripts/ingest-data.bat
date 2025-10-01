@echo off
REM Data Ingestion Script for Voice RAG Assistant (Windows)

set API_URL=%1
if "%API_URL%"=="" set API_URL=http://localhost:8762

echo ================================================
echo Voice RAG Assistant - Data Ingestion
echo ================================================
echo.
echo API URL: %API_URL%
echo.

echo Checking if service is running...
curl -s -o NUL -w "%%{http_code}" "%API_URL%/api/health" > temp.txt
set /p response=<temp.txt
del temp.txt

if not "%response%"=="200" (
    echo Error: Service is not running at %API_URL%
    echo Please start the application first with: mvn spring-boot:run
    exit /b 1
)

echo Service is running
echo.

echo Current document count:
curl -s "%API_URL%/api/admin/stats"
echo.

echo Triggering document reingestion...
curl -s -X POST "%API_URL%/api/admin/reingest"
echo.

echo Updated document count:
curl -s "%API_URL%/api/admin/stats"
echo.

echo ================================================
echo Ingestion complete!
echo ================================================

