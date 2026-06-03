## Why

当前 LoginPage 测试使用 `@vue/test-utils` 编写，查询依赖 CSS 类名选择器，交互模拟与真实用户行为有差距。迁移到 `@testing-library/vue` 后，测试将以用户视角（角色、文本、可访问属性）查找和操作 DOM，提升测试的可靠性和维护性。

## What Changes

- 移除 `@vue/test-utils` 依赖
- 安装 `@testing-library/vue`、`@testing-library/user-event`、`@testing-library/jest-dom`
- 新建 `vitest.setup.ts` 注册 jest-dom 匹配器
- 修改 `vite.config.ts` 测试配置（移除 `globals: true`，新增 `setupFiles`）
- 用 Testing Library 风格重写 `LoginPage.test.ts`（20 个测试用例）

## Capabilities

### New Capabilities

- `vitest-testing-library`: 基于 Testing Library 的组件测试框架，包含 Vitest + @testing-library/vue + user-event + jest-dom 完整测试栈

### Modified Capabilities

无

## Impact

- `front/package.json` — 依赖变更
- `front/vite.config.ts` — 测试配置调整
- `front/src/views/__tests__/LoginPage.test.ts` — 用 Testing Library 重写
- 新增 `front/vitest.setup.ts`
