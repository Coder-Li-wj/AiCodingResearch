## Context

加盟商管理平台当前钱包中心入口已实现（`/wallet` 路由 + 占位页面），需要实现完整钱包主页。一个加盟商有一个钱包，钱包下有多个门店账户。数据来源当前在 UserStore 中 mock，需替换为真实后端。

约束：Spring Boot 2.7 + MyBatis-Plus + JWT；Vue 3 + Vant UI 4 + Pinia；遵循现有 Entity→Mapper→Service→Controller 和 stores 模式。

## Goals / Non-Goals

**Goals:**
- 钱包主页完整布局（余额卡片 + 入口卡片 + 账户明细 + 说明）
- 后端 wallet + store_account 表及 GET /api/wallet API
- 金额显隐切换、按钮 toast 交互

**Non-Goals:**
- 子页面（我的账户、银行卡管理、门店收支汇总等）
- 提现/充值/账单明细/收支明细功能
- 金额显隐后端持久化

## Decisions

### 数据库：2 表 + 计算字段

wallet 存储充值账号余额，store_account 存各门店余额/需充值/待补缴。总余额、门店余额汇总、需充值汇总在 Service 层聚合计算，避免冗余。

- **替代方案**：wallet 冗余存总余额 → 放弃，加盟商仅有几个门店，聚合开销可忽略，一致性优先。

### 用户识别链路

JWT 中存储 storeId（现有模式），wallet 按 userId 归属。识别链路：
```
JWT storeId → sys_user(storeId) → userId → wallet(userId)
```
通过 `SysUserMapper` 查当前用户，再查 wallet。

- **替代方案**：JWT 改存 userId → 放弃，改动鉴权体系影响面太大。

### 前端：Pinia store + scoped 样式

新建 `useWalletStore`，`fetchWallet()` 调用 API。金额显隐由 `showAmount` ref 控制，纯前端切换。

### 按钮交互

所有子页面入口按钮（一键提现/提现到门店/充值/我的账户/银行卡管理/提现/账单明细/收支明细）统一 toast "功能开发中"，ⓘ toast 计算公式说明。

## Risks / Trade-offs

- 当前 sys_user 通过 storeId 关联单个门店，但 wallet 设计支持多门店账户 → 种子数据按现有测试用户（store_id=1）创建 wallet 和多个 store_account 即可
- 企业/团队协作场景未定 → 不在此次范围
