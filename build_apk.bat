@echo off
chcp 65001 >nul
echo ======================================
echo   NoteApp - APK 构建脚本
echo ======================================
echo.

cd /d "%~dp0"

echo [1/3] 清理旧的构建文件...
call gradlew.bat clean
if errorlevel 1 (
    echo ❌ 清理失败！
    pause
    exit /b 1
)
echo      ✓ 清理完成
echo.

echo [2/3] 构建 Debug APK...
echo      这可能需要几分钟，请耐心等待...
echo.
call gradlew.bat assembleDebug
if errorlevel 1 (
    echo.
    echo ❌ 构建失败！
    echo.
    echo 请检查：
    echo   1. Android SDK 是否正确配置
    echo   2. 项目是否有编译错误
    echo   3. 网络连接（需要下载依赖）
    echo.
    pause
    exit /b 1
)
echo.
echo      ✓ APK 构建完成
echo.

echo [3/3] 定位 APK 文件...
set APK_PATH=app\build\outputs\apk\debug\app-debug.apk
if exist "%APK_PATH%" (
    echo      ✓ APK 文件位置:
    echo        %CD%\%APK_PATH%
    echo.

    REM 复制到项目根目录并重命名
    set VERSION=1.0.0
    set OUTPUT_NAME=NoteApp-v%VERSION%.apk
    copy "%APK_PATH%" "%OUTPUT_NAME%" >nul

    if exist "%OUTPUT_NAME%" (
        echo      ✓ APK 已复制到项目根目录:
        echo        %CD%\%OUTPUT_NAME%
        echo.

        REM 获取文件大小
        for %%A in ("%OUTPUT_NAME%") do set SIZE=%%~zA
        set /a SIZE_MB=%SIZE% / 1048576
        echo      📦 文件大小: %SIZE_MB% MB
    )

    echo.
    echo ======================================
    echo   ✓ 构建成功！
    echo ======================================
    echo.
    echo 下一步：
    echo   1. 将 APK 安装到手机进行测试
    echo   2. 创建 GitHub Release 并上传 APK
    echo.

    REM 询问是否打开文件夹
    set /p OPEN="是否打开 APK 所在文件夹？(Y/N): "
    if /i "%OPEN%"=="Y" explorer "%CD%"
) else (
    echo ❌ 找不到 APK 文件！
)
echo.

pause
