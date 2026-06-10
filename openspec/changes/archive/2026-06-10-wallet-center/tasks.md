## 1. Backend — Database & Seed Data

- [ ] 1.1 Add wallet and store_account DDL to schema.sql
- [ ] 1.2 Add wallet and store_account seed data to data.sql

## 2. Backend — Entity & Mapper

- [ ] 2.1 Create Wallet entity
- [ ] 2.2 Create StoreAccount entity
- [ ] 2.3 Create WalletMapper interface
- [ ] 2.4 Create StoreAccountMapper interface

## 3. Backend — DTO & Service

- [ ] 3.1 Create WalletResponse DTO (含 accounts 嵌套列表)
- [ ] 3.2 Create WalletService (用户识别 + 钱包数据聚合 + 计算字段)
- [ ] 3.3 Write WalletService unit tests

## 4. Backend — Controller

- [ ] 4.1 Create WalletController (GET /api/wallet)
- [ ] 4.2 Write WalletController unit tests

## 5. Frontend — Store

- [ ] 5.1 Create useWalletStore (fetchWallet, showAmount toggle)

## 6. Frontend — WalletPage

- [ ] 6.1 Rewrite WalletPage.vue (模块1 余额卡片, 含小眼睛切换)
- [ ] 6.2 Add 模块2 入口卡片行 (我的账户 + 银行卡管理)
- [ ] 6.3 Add 模块3 账户明细列表
- [ ] 6.4 Add 模块4 说明文字 + 全局样式 (渐变背景, 按钮样式)

## 7. Frontend — ProfilePage Icon Update

- [ ] 7.1 Replace emoji icons in ProfilePage wallet entry with remixicon

## 8. Verification

- [ ] 8.1 Run backend tests and verify pass
- [ ] 8.2 Run frontend tests and verify pass
- [ ] 8.3 Manual verification: wallet page renders, eye toggle works, toast messages display correctly
