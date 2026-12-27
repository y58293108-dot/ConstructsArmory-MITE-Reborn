@echo off
setlocal
cd /d "%~dp0"
call build_jar.bat || exit /b 1
if not "%~1"=="" (
    if not exist "%~1" mkdir "%~1"
    del /q "%~1\ConArm-MITE-*.jar" 2>nul
    copy /y "build\libs\ConArm-MITE-1.7.1.jar" "%~1\ConArm-MITE-1.7.1.jar" >nul
    echo [LGPLv3 Relink] Installed modified ConArm-MITE-1.7.1.jar into "%~1"
)
