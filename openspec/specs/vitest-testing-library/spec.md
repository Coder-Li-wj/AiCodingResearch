# vitest-testing-library Specification

## Purpose

将前端测试框架从 @vue/test-utils 迁移到 @testing-library/vue，提升测试的用户行为覆盖度和可维护性。

## Requirements

### Requirement: Testing Library 依赖配置

系统 SHALL 安装 `@testing-library/vue`、`@testing-library/user-event`、`@testing-library/jest-dom` 作为 devDependencies，并移除 `@vue/test-utils`。

#### Scenario: 依赖安装成功

- **WHEN** 执行 `npm install`
- **THEN** `@testing-library/vue`、`@testing-library/user-event`、`@testing-library/jest-dom` 出现在 `node_modules` 中
- **AND** `@vue/test-utils` 从 `node_modules` 中移除

### Requirement: vitest.setup.ts 注册 jest-dom 匹配器

系统 SHALL 在项目根目录新增 `vitest.setup.ts` 文件，引入 `@testing-library/jest-dom/vitest` 以注册语义化 DOM 断言匹配器。

#### Scenario: jest-dom 匹配器可用

- **WHEN** Vitest 运行测试
- **THEN** `expect(element).toBeInTheDocument()` 等 jest-dom 匹配器可正常使用

### Requirement: vite.config.ts 测试配置更新

系统 SHALL 在 `vite.config.ts` 的 test 配置块中新增 `setupFiles` 指向 `vitest.setup.ts`，并移除 `globals: true` 配置项。

#### Scenario: setup 文件被 Vitest 加载

- **WHEN** 执行 `npm test`
- **THEN** Vitest 在运行测试前自动加载 `vitest.setup.ts`

### Requirement: LoginPage 测试用 Testing Library 重写

系统 SHALL 用 `@testing-library/vue` 的 `render`/`screen` API 和 `@testing-library/user-event` 重写 `LoginPage.test.ts`，覆盖以下测试模块：

1. 表单校验 — 空用户名、空密码、校验通过
2. 登录流程 — 成功跳转首页、失败显示错误、无 message 默认错误
3. Loading 状态 — 登录中按钮 loading、登录完成后 loading 关闭
4. 初始状态 — 无错误提示、输入框为空
5. UI 头部 — 渐变装饰区、装饰光斑、Logo、标题、分隔线
6. UI 表单 — 输入框 icon、placeholder、忘记密码、注册引导、按钮属性
7. UI 底部 — 装饰点容器、3 个圆点、透明度递减
8. 双向绑定 — 用户名和密码的值同步

#### Scenario: 测试通过

- **WHEN** 执行 `npm test`
- **THEN** LoginPage 所有测试用例通过
- **AND** 无 `@vue/test-utils` 的 `mount`/`wrapper` API 调用

### Requirement: 测试命令不变

系统 SHALL 保持 `npm test` 执行 `vitest run`，无命令变更。

#### Scenario: 测试运行

- **WHEN** 执行 `npm test`
- **THEN** Vitest 启动并运行所有测试，返回 exit code 0
