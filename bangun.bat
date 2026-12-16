
@echo off
title Build dan Test SIBISA

set "ANT_HOME=C:\Program Files\Apache NetBeans\extide\ant"

echo =====================================
echo       BUILD DAN TEST SIBISA
echo =====================================

call "%ANT_HOME%\bin\ant.bat" clean
if errorlevel 1 goto gagal

call "%ANT_HOME%\bin\ant.bat" test
if errorlevel 1 goto gagal

echo.
echo BUILD DAN TEST BERHASIL!
pause
exit /b 0

:gagal
echo.
echo BUILD ATAU TEST GAGAL!
pause
exit /b 1
