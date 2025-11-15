@echo off
title InkSync Client
echo ========================================
echo   Starting InkSync Client...
echo ========================================
echo.
cd /d D:\InkSync\InkSync_Logic\collab-client
echo Current directory: %CD%
echo.
echo Starting client GUI...
echo Make sure the server is running first!
echo.
mvn exec:java
pause

