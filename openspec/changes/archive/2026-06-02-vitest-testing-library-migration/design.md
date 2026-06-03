## Context

当前前端测试使用 Vitest + @vue/test-utils，只有 LoginPage.test.ts 一个测试文件。@vue/test-utils 的 API 风格依赖 CSS 类名和组件实例查找，Testing Library 则以用户视角通过角色、文本、可访问属性查找元素，测试更贴近用户行为。

## Goals / Non-Goals

**Goals:**
- 用 `@testing-library/vue` 替代 `@vue/test-utils` 作为组件测试工具
- 引入 `@testing-library/user-event` 替代 `wrapper.setValue()` 等直接操作
- 引入 `@testing-library/jest-dom` 提供语义化 DOM 断言
- 用 Testing Library 风格重写 LoginPage.test.ts

**Non-Goals:**
- 不更换测试运行器（保留 Vitest）
- 不引入 E2E 测试框架
- 不配置测试覆盖率
- 不影响后端测试

## Decisions

| 决策 | 选择 | 备选 | 理由 |
|------|------|------|------|
| 测试运行器 | 保留 Vitest | Jest | 与 Vite 原生集成，无需额外配置 |
| Vue 测试工具 | @testing-library/vue | @vue/test-utils | 用户偏好，按用户视角测试 |
| 交互模拟 | user-event | fireEvent | 更接近真实用户行为（如 type 触发 focus/blur/input 序列） |
| jest-dom 引入 | @testing-library/jest-dom/vitest | @testing-library/jest-dom | 前者自动注册到 vitest expect，无需手动 import |
| 配置方式 | vitest.setup.ts | vitest 的 globals | 显式引入比全局隐式引入更清晰 |
| 现有测试 | 删除后重写 | 逐行迁移 | 只有 1 个文件 20 个用例，重写更彻底且不易遗漏 |

## Risks / Trade-offs

- **@testing-library/jest-dom 类型声明** → 部分版本需要手动在 tsconfig 中添加 types 或在 vitest.setup.ts 中引入
- **getByRole 查找可能失败** → Vant UI 的 van-button 组件渲染的 role 可能与预期不同，需要调试确认后用 getByRole 或 fallback 到 getByText
