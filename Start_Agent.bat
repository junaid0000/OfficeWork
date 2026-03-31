@echo off
title JAVA RECORDING AGENT - PC FIX
:: This line forces the script to stay in your recorder folder
cd /d "%~dp0"

:: This exactly matches your manual CMD command that works, but `start` launches it natively!
start "JAVA AGENT" java -cp ".;Java-WebSocket-1.5.3.jar" Agent

pause
