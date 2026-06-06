@echo off
chcp 65001 >nul
echo ======================================
echo   NoteApp - Git 推送脚本
echo ======================================
echo.

cd /d "%~dp0"

echo [1/6] 检查 Git 是否已初始化...
if not exist ".git" (
    echo      初始化 Git 仓库...
    git init
    echo      ✓ Git 仓库初始化完成
) else (
    echo      ✓ Git 仓库已存在
)
echo.

echo [2/6] 配置远程仓库...
git remote remove origin 2>nul
git remote add origin https://github.com/ban-code-art/NoteBook.git
echo      ✓ 远程仓库配置完成
echo.

echo [3/6] 检查当前分支...
git branch -M main
echo      ✓ 已切换到 main 分支
echo.

echo [4/6] 添加所有文件...
git add .
echo      ✓ 文件添加完成
echo.

echo [5/6] 创建提交...
git commit -m "✨ Add notebook feature: organize notes with cover colors and icons

Features:
- 📔 Notebook management with customizable covers
- 🎨 10 color themes + 6 icon options
- 📝 Support for regular notebooks and diaries
- 🔍 Independent search within notebooks
- 🗑️ Cascade delete: removing notebook deletes all notes inside
- 📱 Beautiful grid layout with Material Design 3

Technical:
- Room database migration (v2 → v3)
- Added Notebook entity with TypeConverter
- Cascade delete implementation
- URL-encoded navigation for Chinese characters
- Repository pattern with proper dependency injection"

if errorlevel 1 (
    echo      ⚠ 没有新的更改需要提交
) else (
    echo      ✓ 提交创建完成
)
echo.

echo [6/6] 推送到 GitHub...
echo      正在推送，请等待...
git push -u origin main

if errorlevel 1 (
    echo.
    echo ❌ 推送失败！
    echo.
    echo 可能的原因：
    echo   1. 需要输入 GitHub 用户名和密码/Token
    echo   2. 仓库不存在或没有权限
    echo   3. 网络连接问题
    echo.
    echo 解决方案：
    echo   - 确保已在 GitHub 创建 NoteBook 仓库
    echo   - 使用 Personal Access Token 代替密码
    echo   - 检查网络连接
    echo.
    pause
    exit /b 1
) else (
    echo.
    echo ======================================
    echo   ✓ 推送成功！
    echo ======================================
    echo.
    echo 仓库地址: https://github.com/ban-code-art/NoteBook
    echo.
)

pause
