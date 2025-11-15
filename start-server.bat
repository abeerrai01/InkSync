@echo off
title InkSync Server
echo ========================================
echo   Starting InkSync Server...
echo ========================================
echo.
cd /d D:\InkSync\InkSync_Logic
echo Current directory: %CD%
echo.
echo Starting server on port 5000...
echo Keep this window open while server is running.
echo.
mvn exec:java
pause

