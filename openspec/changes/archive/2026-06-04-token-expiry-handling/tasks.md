## 1. 修改 401 拦截处理

- [ ] 1.1 重写 `request.ts` 中 401 处理逻辑：使用动态 import 加载 auth store 和 router，调用 `logout()` 清除状态，用 `showToast` 提示用户，用 `router.replace()` 跳转登录页并携带 `redirect` 参数
- [ ] 1.2 删除 `request.ts` 中不再需要的 `getToken` 函数（保留 token 读取逻辑内联到请求头注入处）

## 2. 支持登录后回跳

- [ ] 2.1 修改 `LoginPage.vue` 中 `onLogin` 成功后的跳转逻辑：从路由 query 读取 `redirect` 参数，有则跳转到该路径，无则默认 `/home`

## 3. 测试

- [ ] 3.1 更新 `LoginPage.test.ts`：新增 redirect 回跳测试用例
- [ ] 3.2 运行全量测试确保无回归
