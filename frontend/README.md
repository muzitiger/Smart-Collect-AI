# AI财务催收管理系统 - 前端

基于React + TypeScript + Ant Design构建的现代化财务催收管理系统前端界面。该系统为财务专员、销售代表、法务人员和系统管理员提供直观、高效的操作界面，实现对后端AI催收系统的全面管理和监控。

## 🚀 功能特性

- **综合仪表板**: 实时显示关键业务指标和风险情况
- **客户信用管理**: 查看和管理客户信用等级、信用分和付款条件
- **逾期客户跟进**: 销售代表跟进逾期客户并记录跟进结果
- **系统监控**: 监控AI服务状态、系统性能和数据同步情况
- **报表分析**: 生成各种业务报表和进行数据分析
- **实时通知**: WebSocket实时数据推送和状态更新
- **权限管理**: 基于角色的访问控制和操作权限

## 🛠 技术栈

- **前端框架**: React 18 + TypeScript
- **UI组件库**: Ant Design 5.x
- **状态管理**: Zustand + React Query
- **路由管理**: React Router v6
- **图表库**: Apache ECharts + echarts-for-react
- **实时通信**: Socket.IO Client
- **构建工具**: Vite
- **代码规范**: ESLint + Prettier + Husky
- **测试框架**: Jest + React Testing Library

## 📁 项目结构

```
src/
├── components/           # 通用组件
│   ├── auth/            # 认证相关组件
│   ├── customer/        # 客户管理组件
│   ├── dashboard/       # 仪表板组件
│   ├── layout/          # 布局组件
│   └── overdue/         # 逾期跟进组件
├── pages/               # 页面组件
│   ├── Dashboard.tsx    # 仪表板页面
│   ├── CustomerCredit.tsx # 客户信用管理页面
│   ├── OverdueFollow.tsx  # 逾期客户跟进页面
│   ├── SystemMonitor.tsx  # 系统监控页面
│   └── ReportAnalysis.tsx # 报表分析页面
├── hooks/               # 自定义Hooks
│   ├── useCustomerCredit.ts # 客户信用管理Hook
│   ├── useDashboard.ts     # 仪表板Hook
│   ├── useOverdueFollow.ts # 逾期跟进Hook
│   └── useTokenRefresh.ts  # Token刷新Hook
├── services/            # API服务
│   └── api/            # API接口定义
│       ├── auth.ts     # 认证API
│       ├── dashboard.ts # 仪表板API
│       ├── customerCredit.ts # 客户信用API
│       ├── overdueFollow.ts  # 逾期跟进API
│       └── systemMonitor.ts  # 系统监控API
├── store/               # 状态管理
│   ├── authStore.ts    # 认证状态
│   └── index.ts        # Store入口
├── types/               # TypeScript类型定义
│   ├── api.ts          # API类型
│   ├── user.ts         # 用户类型
│   ├── customer.ts     # 客户类型
│   ├── credit.ts       # 信用类型
│   └── overdue.ts      # 逾期类型
├── utils/               # 工具函数
│   └── dateUtils.ts    # 日期工具
├── router/              # 路由配置
└── assets/              # 静态资源
```

## 🚀 快速开始

### 环境要求

- Node.js >= 16.0.0
- npm >= 8.0.0

### 安装和运行

```bash
# 克隆项目
git clone <repository-url>
cd frontend

# 安装依赖
npm install

# 配置环境变量
cp .env.example .env.development

# 启动开发服务器
npm run dev
```

### 开发命令

```bash
# 启动开发服务器 (默认端口: 5173)
npm run dev

# 构建生产版本
npm run build

# 预览构建结果
npm run preview

# 代码检查
npm run lint

# 代码格式化
npm run format

# 运行测试
npm run test

# 运行测试并生成覆盖率报告
npm run test:coverage

# 类型检查
npm run type-check
```

## ⚙️ 环境配置

### 环境变量

复制 `.env.example` 到 `.env.development` 并配置相应的环境变量：

```bash
# API配置
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws

# 认证配置
VITE_AUTH_TOKEN_KEY=auth_token
VITE_REFRESH_TOKEN_KEY=refresh_token

# 应用配置
VITE_APP_TITLE=AI财务催收管理系统
VITE_APP_VERSION=1.0.0
```

### 代理配置

开发环境下，Vite会自动代理API请求到后端服务。配置详见 `vite.config.ts`。

## 📋 开发规范

### 代码规范

- **TypeScript**: 使用严格的TypeScript配置，确保类型安全
- **ESLint**: 遵循React和TypeScript最佳实践
- **Prettier**: 统一代码格式化风格
- **Husky**: Git提交前自动运行代码检查和格式化

### 组件开发规范

- 使用函数式组件和React Hooks
- 组件名称使用PascalCase
- 文件名与组件名保持一致
- 导出组件时使用默认导出
- 为复杂组件编写PropTypes或TypeScript接口

### 状态管理规范

- 使用Zustand管理全局状态
- 使用React Query管理服务端状态
- 避免在组件中直接修改状态
- 使用自定义Hooks封装业务逻辑

### API调用规范

- 统一使用services/api目录下的API函数
- 使用React Query进行数据获取和缓存
- 统一错误处理和加载状态管理
- API响应数据使用TypeScript类型定义

## 🧪 测试

### 测试策略

- **单元测试**: 使用Jest + React Testing Library
- **组件测试**: 测试组件渲染和用户交互
- **Hook测试**: 测试自定义Hook的逻辑
- **API测试**: Mock API调用进行测试

### 运行测试

```bash
# 运行所有测试
npm run test

# 监听模式运行测试
npm run test:watch

# 生成覆盖率报告
npm run test:coverage
```

## 🚀 部署

### 构建生产版本

```bash
npm run build
```

构建产物将生成在 `dist` 目录下。

### Docker部署

```bash
# 构建Docker镜像
docker build -t ai-collection-frontend .

# 运行容器
docker run -p 80:80 ai-collection-frontend
```

## 🔧 故障排除

### 常见问题

1. **端口占用**: 修改 `vite.config.ts` 中的端口配置
2. **API连接失败**: 检查环境变量中的API地址配置
3. **依赖安装失败**: 清除node_modules后重新安装

### 性能优化

- 使用React.lazy进行代码分割
- 使用React.memo避免不必要的重渲染
- 使用useMemo和useCallback优化计算和函数
- 图片资源使用懒加载

## 🌐 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 14
- Edge >= 88

## 📖 相关文档

- [组件使用文档](./docs/components.md)
- [API接口文档](./docs/api.md)
- [用户操作手册](./docs/user-guide.md)
- [开发指南](./docs/development.md)

## 🤝 贡献指南

1. Fork项目
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建Pull Request

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE) 文件