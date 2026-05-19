@echo off
chcp 65001 >nul
echo ============================================
echo 蜜雪点单系统 - 一键初始化
echo ============================================
echo.

REM 检查 MySQL 是否安装
where mysql >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未找到 MySQL 命令，请确保 MySQL 已安装并添加到环境变量
    pause
    exit /b 1
)

echo [1/3] 正在初始化数据库...
echo.

REM 执行 SQL 脚本
mysql -u root -p < database\quick_init.sql

if %errorlevel% equ 0 (
    echo.
    echo ✅ 数据库初始化成功！
    echo.
) else (
    echo.
    echo ❌ 数据库初始化失败，请检查 MySQL 连接
    pause
    exit /b 1
)

echo [2/3] 请确保后端服务已启动...
echo.
echo 如果还未启动，请在新窗口执行: mvn spring-boot:run
echo.
pause

echo [3/3] 正在通过 API 注册管理员账号...
echo.

REM 检查 Python 是否安装
where python >nul 2>nul
if %errorlevel% neq 0 (
    echo ⚠️  未找到 Python，跳过 API 注册步骤
    echo 你可以稍后手动运行: python init_database.py
    goto end
)

REM 检查依赖
python -c "import requests" 2>nul
if %errorlevel% neq 0 (
    echo 📦 正在安装 Python 依赖...
    pip install requests pycryptodome
)

REM 执行 Python 脚本
python init_database.py

:end
echo.
echo ============================================
echo 初始化完成！
echo ============================================
echo.
echo 📋 默认账号:
echo   管理员: admin / admin123
echo.
echo 🔗 测试接口:
echo   http://localhost:8080/test/timestamp
echo   http://localhost:8080/test/token
echo   http://localhost:8080/auth/public-key
echo.
pause
