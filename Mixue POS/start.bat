@echo off
chcp 65001 >nul
echo ============================================
echo 蜜雪点单系统 - 一键启动脚本
echo ============================================
echo.

REM 检查 Node.js 是否安装
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未找到 Node.js，请先安装 Node.js 16+
    pause
    exit /b 1
)

REM 检查 Java 是否安装
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ❌ 未找到 Java，请先安装 Java 17+
    pause
    exit /b 1
)

REM 检查 MySQL 是否安装
where mysql >nul 2>nul
if %errorlevel% neq 0 (
    echo ⚠️  未找到 MySQL 命令，请确保数据库已初始化
    echo    如果数据库已初始化，可以按任意键继续...
    pause
) else (
    echo [1/4] 检查数据库...
    mysql -u root -e "USE mixue_pos; SELECT COUNT(*) as table_count FROM information_schema.tables WHERE table_schema='mixue_pos';" 2>nul
    if %errorlevel% equ 0 (
        echo ✅ 数据库检查通过
    ) else (
        echo ⚠️  数据库可能未初始化，建议先执行：
        echo    mysql -u root ^< database\schema.sql
        echo    mysql -u root ^< database\insert_init_data.sql
        echo.
        choice /C YN /M "是否继续启动"
        if errorlevel 2 exit /b 1
    )
)

echo.
echo [2/4] 正在启动后端服务...
echo.
echo 💡 提示：后端将在新窗口中启动，请勿关闭该窗口
echo.

REM 在新窗口启动后端
start "蜜雪点单-后端" cmd /k "cd /d "%~dp0mixue-pos-backend" && mvn spring-boot:run"

echo 等待后端启动...
timeout /t 10 /nobreak >nul

echo.
echo [3/4] 正在启动前端服务...
echo.

REM 检查前端依赖是否已安装
if not exist "mixue-pos-frontend\node_modules" (
    echo 📦 首次运行，正在安装前端依赖...
    cd /d "%~dp0mixue-pos-frontend"
    call npm install
    if %errorlevel% neq 0 (
        echo ❌ 前端依赖安装失败
        pause
        exit /b 1
    )
)

REM 在新窗口启动前端
start "蜜雪点单-前端" cmd /k "cd /d "%~dp0mixue-pos-frontend" && npm run dev"

echo.
echo [4/4] 启动完成！
echo.
echo ============================================
echo 🎉 蜜雪点单系统已启动
echo ============================================
echo.
echo 📍 访问地址：
echo    前端：http://localhost:3000
echo    后端：http://localhost:8080
echo.
echo 🔐 默认账号：
echo    用户名：admin
echo    密码：admin123
echo.
echo 💡 提示：
echo    - 两个命令行窗口正在运行，请勿关闭
echo    - 按 Ctrl+C 可停止服务
echo    - 查看日志请切换到对应窗口
echo.
echo ============================================

pause
