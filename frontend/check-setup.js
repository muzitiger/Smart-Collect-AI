#!/usr/bin/env node

// 检查前端开发环境设置

const fs = require('fs');
const path = require('path');

console.log('🔍 检查前端开发环境设置...\n');

// 检查必要文件
const requiredFiles = [
  'package.json',
  'vite.config.ts',
  '.env.development',
  'src/main.tsx',
  'src/App.tsx',
];

let allFilesExist = true;

requiredFiles.forEach(file => {
  if (fs.existsSync(file)) {
    console.log(`✅ ${file} - 存在`);
  } else {
    console.log(`❌ ${file} - 缺失`);
    allFilesExist = false;
  }
});

// 检查环境变量
console.log('\n🔧 检查环境变量配置:');
if (fs.existsSync('.env.development')) {
  const envContent = fs.readFileSync('.env.development', 'utf8');
  
  if (envContent.includes('VITE_USE_MOCK_AUTH=true')) {
    console.log('✅ 模拟认证已启用');
  } else {
    console.log('⚠️  模拟认证未启用，请确保 VITE_USE_MOCK_AUTH=true');
  }
  
  if (envContent.includes('VITE_API_BASE_URL')) {
    console.log('✅ API基础URL已配置');
  } else {
    console.log('❌ API基础URL未配置');
  }
} else {
  console.log('❌ .env.development 文件不存在');
  allFilesExist = false;
}

// 检查依赖
console.log('\n📦 检查依赖安装:');
if (fs.existsSync('node_modules')) {
  console.log('✅ node_modules 目录存在');
  
  // 检查关键依赖
  const keyDeps = ['react', 'antd', 'zustand', '@tanstack/react-query'];
  keyDeps.forEach(dep => {
    if (fs.existsSync(`node_modules/${dep}`)) {
      console.log(`✅ ${dep} - 已安装`);
    } else {
      console.log(`❌ ${dep} - 未安装`);
      allFilesExist = false;
    }
  });
} else {
  console.log('❌ node_modules 目录不存在，请运行 npm install');
  allFilesExist = false;
}

// 检查模拟数据服务
console.log('\n🎭 检查模拟数据服务:');
const mockFiles = [
  'src/services/api/mockAuth.ts',
  'src/services/api/mockData.ts',
];

mockFiles.forEach(file => {
  if (fs.existsSync(file)) {
    console.log(`✅ ${file} - 存在`);
  } else {
    console.log(`❌ ${file} - 缺失`);
    allFilesExist = false;
  }
});

// 总结
console.log('\n' + '='.repeat(50));
if (allFilesExist) {
  console.log('🎉 环境检查通过！可以启动开发服务器了');
  console.log('\n启动命令:');
  console.log('  npm run dev');
  console.log('\n登录信息:');
  console.log('  用户名: admin, finance, sales, collector');
  console.log('  密码: 任意3个字符以上');
} else {
  console.log('❌ 环境检查失败，请修复上述问题后重试');
  console.log('\n修复建议:');
  console.log('  1. 运行 npm install 安装依赖');
  console.log('  2. 确保所有必要文件存在');
  console.log('  3. 检查环境变量配置');
}
console.log('='.repeat(50));