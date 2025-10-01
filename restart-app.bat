@echo off
echo ========================================
echo  Restarting Voice RAG Assistant
echo ========================================
echo.

echo Stopping any running instances...
taskkill /F /FI "WINDOWTITLE eq Voice RAG*" >nul 2>&1
taskkill /F /FI "IMAGENAME eq java.exe" /FI "WINDOWTITLE eq *spring*" >nul 2>&1
timeout /t 2 /nobreak >nul

echo Starting application...
set JAVA_HOME=C:\Program Files\Java\jdk-17
set OPENAI_API_KEY=sk-test-key-please-replace-with-real-key
start "Voice RAG Assistant" mvnw.cmd spring-boot:run

echo.
echo ========================================
echo  Application is starting...
echo  Please wait 20-30 seconds
echo.
echo  Then open: http://localhost:8762
echo ========================================
echo.
pause

