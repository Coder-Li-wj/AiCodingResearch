# Vitest + Testing Library 测试框架迁移 — 设计方案

> 日期：2026-06-02
> 技术栈：Vitest 4 + @testing-library/vue + @testing-library/user-event + @testing-library/jest-dom
> 方案：A — 完整 Testing Library 栈

---

## 1. 目标

将前端测试从 `@vue/test-utils` 迁移到 `@testing-library/vue`，保持 Vitest 作为测试运行器，提升测试的用户行为和可访问性视角。

---

## 2. 依赖变更

| 操作 | 包 | 说明 |
|------|---|------|
| 移除 | `@vue/test-utils` (2.4.10) | 替换为 Testing Library |
| 安装 | `@testing-library/vue` (~9.x) | 核心 render/screen/fireEvent/waitFor |
| 安装 | `@testing-library/user-event` (~14.x) | 真实用户交互模拟 |
| 安装 | `@testing-library/jest-dom` (~6.x) | DOM 断言匹配器 |

---

## 3. 配置变更

### 3.1 vite.config.ts

- 移除顶部 `/// <reference types="vitest" />`
- test 配置块新增 `setupFiles` 指向 vitest.setup.ts
- 移除 `globals: true`

### 3.2 新建 vitest.setup.ts

```ts
import '@testing-library/jest-dom/vitest'
```

`@testing-library/jest-dom/vitest` 自动注册 jest-dom 匹配器到 vitest 的 `expect`。

### 3.3 tsconfig.app.json

无需修改，当前 `include: ["src/**/*.ts", "src/**/*.tsx", "src/**/*.vue"]` 已覆盖测试文件。

---

## 4. 测试文件重写

### 修改范围

| 文件 | 操作 |
|------|------|
| `front/src/views/__tests__/LoginPage.test.ts` | 删除后用 Testing Library 重写 |

### API 映射

| @vue/test-utils | @testing-library/vue |
|---|---|
| `mount(Comp, { global: { plugins } })` | `render(Comp, { global: { plugins } })` |
| `wrapper.find('.css-class')` | `screen.getByRole()` / `screen.getByPlaceholderText()` / `screen.getByText()` |
| `wrapper.findComponent({ name: 'X' })` | `screen.getByRole('button')` + 断言 |
| `input.setValue('text')` | `await userEvent.type(input, 'text')` |
| `.text()` | `expect(element).toHaveTextContent('...')` |
| `.exists()` | `expect(element).toBeInTheDocument()` / `.not.toBeInTheDocument()` |
| `vm.loading` | 通过 DOM 状态断言（按钮文本、disabled 属性等） |

### 关键原则

- `userEvent` 异步操作始终 `await`
- 查询优先顺序：`getByRole` > `getByLabelText` > `getByPlaceholderText` > `getByText` > `getByTestId`
- 避免 CSS 类名选择器（Testing Library 核心理念：按用户可见/可交互的方式查找）
- 8 个 describe 块、20 个测试用例结构保持不变

---

## 5. 设计决策

| 决策项 | 选择 | 理由 |
|--------|------|------|
| 测试运行器 | 保留 Vitest | 与 Vite 原生集成，无需额外配置 |
| Vue 测试工具 | @testing-library/vue | 用户偏好，以用户视角测试组件 |
| 交互模拟 | user-event (而非 fireEvent) | 更接近真实用户行为 |
| 断言增强 | jest-dom 匹配器 | toBeInTheDocument() 等语义化断言 |
| 现有测试 | 删除并重写 | 仅1个文件20个用例，迁移成本低 |
| @vue/test-utils | 移除 | 不再需要 |

---

## 6. 非目标

- 不改动后端测试（JUnit 5）
- 不引入 E2E 测试框架（Playwright/Cypress）
- 不配置测试覆盖率
