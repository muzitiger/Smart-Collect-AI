#!/bin/bash

# 前端开发环境启动脚本

echo "🚀 启动AI财务催收管理系统前端..."
echo ""

# 检查Node.js
if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装，请先安装 Node.js"
    exit 1
fi

# 检查npm
if ! command -v npm &> /dev/null; then
    echo "❌ npm 未安装，请先安装 npm"
    exit 1
fi

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo "📦 安装依赖..."
    npm install
    if [ $? -ne 0 ]; then
        echo "❌ 依赖安装失败"
        exit 1
    fi
fi

# 运行环境检查
echo "🔍 检查环境配置..."
node check-setup.js

# 启动开发服务器
echo ""
echo "🌟 启动开发服务器..."
echo "📱 访问地址: http://localhost:5173"
echo "👤 登录账户:"
echo "   管理员: admin / admin"
echo "   财务: finance / finance"  
echo "   销售: sales / sales"
echo "   催收: collector / collector"
echo ""
echo "按 Ctrl+C 停止服务器"
echo ""

npm run dev