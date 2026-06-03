## 1. 依赖变更

- [ ] 1.1 卸载 @vue/test-utils，安装 @testing-library/vue、@testing-library/user-event、@testing-library/jest-dom
- [ ] 1.2 验证 package.json 依赖正确

## 2. 配置更新

- [ ] 2.1 新建 vitest.setup.ts，引入 @testing-library/jest-dom/vitest
- [ ] 2.2 修改 vite.config.ts：移除 `/// <reference types="vitest" />`，test 配置新增 setupFiles，移除 globals

## 3. 测试文件重写

- [ ] 3.1 删除现有 LoginPage.test.ts
- [ ] 3.2 用 Testing Library API（render/screen/userEvent）重写 LoginPage.test.ts（8 个 describe 块、20 个测试用例）

## 4. 验证

- [ ] 4.1 运行 npm test，确认所有测试通过
- [ ] 4.2 检查无 @vue/test-utils 残留引用
