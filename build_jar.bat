@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

if not exist "libs\*.jar" (
    echo [ERROR] Please place 1.6.4-MITE.jar, FishModLoader-v3.4.2.jar, and TConstruct-MITE-1.7.0.jar inside the libs\ folder!
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build\stubs_cls build\classes build\libs

dir /s /b src\compileStubs\java\*.java > build\stubs_sources.txt
javac --release 17 -encoding UTF-8 -proc:none -cp "libs\*" -d build\stubs_cls @build\stubs_sources.txt || exit /b 1

dir /s /b src\main\java\*.java > build\main_sources.txt
javac --release 17 -encoding UTF-8 -proc:none -cp "libs\*;build\stubs_cls" -d build\classes @build\main_sources.txt || exit /b 1

xcopy /s /e /y /q src\main\resources\* build\classes\ >nul
copy /y LICENSE build\classes\ >nul
copy /y COPYING.GPL3 build\classes\ >nul
copy /y COPYING.LESSER build\classes\ >nul
copy /y COPYRIGHT_AND_MODIFICATION_NOTICE.txt build\classes\ >nul
jar --create --file build\libs\ConArm-MITE-1.7.0.jar -C build\classes . || exit /b 1
echo Done -^> build\libs\ConArm-MITE-1.7.0.jar
