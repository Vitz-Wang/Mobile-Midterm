@echo off
chcp 65001 >nul
rem Cho dien thoai that (cam USB, da bat Go loi USB) ket noi toi Firebase Emulator tren may tinh.
rem Chay lai moi lan rut/cam lai cap hoac khoi dong lai dien thoai.
rem Can dat emulatorHost=127.0.0.1 trong gradle.properties (da bat mac dinh) roi build lai app neu vua thay doi.
set ADB=adb
where adb >nul 2>nul || set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" if not "%ADB%"=="adb" (
  echo Khong tim thay adb. Mo Android Studio ^> SDK Manager ^> SDK Tools, cai "Android SDK Platform-Tools".
  pause & exit /b 1
)
"%ADB%" devices
rem -d: chi nham vao dien thoai that, khong bi loi khi may ao dang chay cung luc
for %%P in (9099 8080 5001) do "%ADB%" -d reverse tcp:%%P tcp:%%P
echo.
"%ADB%" -d reverse --list
echo.
echo Xong. Mo lai app So sinh vien tren dien thoai va dang nhap.
if /i not "%~1"=="--no-pause" pause
