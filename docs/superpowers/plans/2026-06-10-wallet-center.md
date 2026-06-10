# 钱包中心 — 实现计划

> **对于自动化执行者:** 使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 按任务逐个实现。步骤使用 checkbox 语法跟踪。

**目标:** 实现钱包中心主页全栈功能：后端 2 张新表 + 1 个 API + 前端 WalletPage 完整布局 + 金额显隐切换

**架构:** Spring Boot 2.7 + MyBatis-Plus (Entity→Mapper→Service→Controller) / Vue 3 + Pinia + Vant UI 4

**技术栈:** Java 8, Spring Boot 2.7.18, MyBatis-Plus 3.5.5, JUnit 5 + Mockito / Vue 3.5, Vant 4.9, Pinia 3, Vitest 4, @testing-library/vue 8

---

## 文件结构

| 文件 | 操作 | 职责 |
|------|------|------|
| back/src/main/resources/db/schema.sql | 修改 | 新增 wallet + store_account DDL |
| back/src/main/resources/db/data.sql | 修改 | 新增种子数据 |
| back/src/main/java/com/demo/entity/Wallet.java | 新建 | 钱包实体 |
| back/src/main/java/com/demo/entity/StoreAccount.java | 新建 | 门店账户实体 |
| back/src/main/java/com/demo/mapper/WalletMapper.java | 新建 | 钱包 Mapper |
| back/src/main/java/com/demo/mapper/StoreAccountMapper.java | 新建 | 门店账户 Mapper |
| back/src/main/java/com/demo/dto/WalletResponse.java | 新建 | API 响应 DTO（含嵌套 AccountInfo） |
| back/src/main/java/com/demo/service/WalletService.java | 新建 | 钱包业务逻辑（用户识别+聚合计算） |
| back/src/test/java/com/demo/service/WalletServiceTest.java | 新建 | Service 单元测试 |
| back/src/main/java/com/demo/controller/WalletController.java | 新建 | GET /api/wallet |
| back/src/test/java/com/demo/controller/WalletControllerTest.java | 新建 | Controller 单元测试 |
| front/src/stores/wallet.ts | 新建 | Pinia useWalletStore |
| front/src/__tests__/stores/wallet.test.ts | 新建 | Store 单元测试 |
| front/src/views/WalletPage.vue | 重写 | 钱包主页 4 模块完整布局 |
| front/src/views/__tests__/WalletPage.test.ts | 重写 | 页面组件测试 |
| front/src/views/ProfilePage.vue | 修改 | 钱包入口 emoji -> remixicon |
| front/package.json | 修改 | 新增 remixicon 依赖 |

---

### Task 1: 数据库 DDL — wallet + store_account 表

**文件:** 修改 back/src/main/resources/db/schema.sql

- [ ] **Step 1: 在 schema.sql 末尾追加建表 SQL**

打开 back/src/main/resources/db/schema.sql，在文件末尾追加：



- [ ] **Step 2: 提交**

On branch master
Your branch is ahead of 'origin/master' by 1 commit.
  (use "git push" to publish your local commits)

Untracked files:
  (use "git add <file>..." to include in what will be committed)
	.superpowers/brainstorm/3577-1781059820/
	docs/superpowers/specs/2026-06-10-wallet-center-design.md
	openspec/changes/wallet-center/

nothing added to commit but untracked files present (use "git add" to track)

---

### Task 2: 数据库 Seed Data — wallet + store_account 种子数据

**文件:** 修改 back/src/main/resources/db/data.sql

- [ ] **Step 1: 在 data.sql 末尾追加种子数据**

打开 back/src/main/resources/db/data.sql，在文件末尾追加：

```sql
-- 钱包种子数据
INSERT INTO wallet (user_id, recharge_balance) VALUES (1, 4380.50);

-- 门店账户种子数据
INSERT INTO store_account (wallet_id, store_id, store_name, balance, need_recharge, pending_payment) VALUES
(1, 1, '朝阳旗舰店', 28000.00, 1200.00, 800.00),
(1, 2, '海淀中心店', 20000.00, 1300.00, 700.00);
```

- [ ] **Step 2: 提交**

```bash
git add back/src/main/resources/db/data.sql
git commit -m "feat: add wallet and store_account seed data"
```

---

### Task 3: Wallet Entity

**文件:** 新建 back/src/main/java/com/demo/entity/Wallet.java

- [ ] **Step 1: 编写 Wallet 实体（参考 SysUser 模式）**

```java
package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("wallet")
public class Wallet {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private BigDecimal rechargeBalance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public BigDecimal getRechargeBalance() { return rechargeBalance; }
    public void setRechargeBalance(BigDecimal rechargeBalance) { this.rechargeBalance = rechargeBalance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

- [ ] **Step 2: 提交**

```bash
git add back/src/main/java/com/demo/entity/Wallet.java
git commit -m "feat: add Wallet entity"
```

---

### Task 4: StoreAccount Entity

**文件:** 新建 back/src/main/java/com/demo/entity/StoreAccount.java

- [ ] **Step 1: 编写 StoreAccount 实体**

```java
package com.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("store_account")
public class StoreAccount {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long walletId;
    private Long storeId;
    private String storeName;
    private BigDecimal balance;
    private BigDecimal needRecharge;
    private BigDecimal pendingPayment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public BigDecimal getNeedRecharge() { return needRecharge; }
    public void setNeedRecharge(BigDecimal needRecharge) { this.needRecharge = needRecharge; }
    public BigDecimal getPendingPayment() { return pendingPayment; }
    public void setPendingPayment(BigDecimal pendingPayment) { this.pendingPayment = pendingPayment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
```

- [ ] **Step 2: 提交**

```bash
git add back/src/main/java/com/demo/entity/StoreAccount.java
git commit -m "feat: add StoreAccount entity"
```

---

### Task 5: WalletMapper + StoreAccountMapper

**文件:**
- 新建 back/src/main/java/com/demo/mapper/WalletMapper.java
- 新建 back/src/main/java/com/demo/mapper/StoreAccountMapper.java

- [ ] **Step 1: 编写 WalletMapper**

```java
package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WalletMapper extends BaseMapper<Wallet> {
}
```

- [ ] **Step 2: 编写 StoreAccountMapper**

```java
package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.StoreAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StoreAccountMapper extends BaseMapper<StoreAccount> {
}
```

- [ ] **Step 3: 提交**

```bash
git add back/src/main/java/com/demo/mapper/WalletMapper.java back/src/main/java/com/demo/mapper/StoreAccountMapper.java
git commit -m "feat: add WalletMapper and StoreAccountMapper"
```### Task 6: WalletResponse DTO

**文件:** 新建 back/src/main/java/com/demo/dto/WalletResponse.java

- [ ] **Step 1: 编写 WalletResponse DTO（含嵌套 AccountInfo）**

```java
package com.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public class WalletResponse {
    private Long walletId;
    private BigDecimal rechargeBalance;
    private BigDecimal totalBalance;
    private BigDecimal storeBalanceTotal;
    private BigDecimal needRechargeTotal;
    private List<AccountInfo> accounts;

    public static class AccountInfo {
        private Long id;
        private String storeName;
        private BigDecimal balance;
        private BigDecimal needRecharge;
        private BigDecimal pendingPayment;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStoreName() { return storeName; }
        public void setStoreName(String storeName) { this.storeName = storeName; }
        public BigDecimal getBalance() { return balance; }
        public void setBalance(BigDecimal balance) { this.balance = balance; }
        public BigDecimal getNeedRecharge() { return needRecharge; }
        public void setNeedRecharge(BigDecimal needRecharge) { this.needRecharge = needRecharge; }
        public BigDecimal getPendingPayment() { return pendingPayment; }
        public void setPendingPayment(BigDecimal pendingPayment) { this.pendingPayment = pendingPayment; }
    }

    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }
    public BigDecimal getRechargeBalance() { return rechargeBalance; }
    public void setRechargeBalance(BigDecimal rechargeBalance) { this.rechargeBalance = rechargeBalance; }
    public BigDecimal getTotalBalance() { return totalBalance; }
    public void setTotalBalance(BigDecimal totalBalance) { this.totalBalance = totalBalance; }
    public BigDecimal getStoreBalanceTotal() { return storeBalanceTotal; }
    public void setStoreBalanceTotal(BigDecimal storeBalanceTotal) { this.storeBalanceTotal = storeBalanceTotal; }
    public BigDecimal getNeedRechargeTotal() { return needRechargeTotal; }
    public void setNeedRechargeTotal(BigDecimal needRechargeTotal) { this.needRechargeTotal = needRechargeTotal; }
    public List<AccountInfo> getAccounts() { return accounts; }
    public void setAccounts(List<AccountInfo> accounts) { this.accounts = accounts; }
}
```

- [ ] **Step 2: 提交**

```bash
git add back/src/main/java/com/demo/dto/WalletResponse.java
git commit -m "feat: add WalletResponse DTO"
```

---

### Task 7: WalletService（含用户识别+聚合计算）

**文件:** 新建 back/src/main/java/com/demo/service/WalletService.java

- [ ] **Step 1: 编写 WalletService**

关键逻辑：JWT storeId -> SysUser -> userId -> Wallet -> StoreAccount 列表 -> 聚合计算

```java
package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.WalletResponse;
import com.demo.entity.StoreAccount;
import com.demo.entity.SysUser;
import com.demo.entity.Wallet;
import com.demo.mapper.StoreAccountMapper;
import com.demo.mapper.SysUserMapper;
import com.demo.mapper.WalletMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WalletService {

    private final SysUserMapper sysUserMapper;
    private final WalletMapper walletMapper;
    private final StoreAccountMapper storeAccountMapper;

    public WalletService(SysUserMapper sysUserMapper,
                         WalletMapper walletMapper,
                         StoreAccountMapper storeAccountMapper) {
        this.sysUserMapper = sysUserMapper;
        this.walletMapper = walletMapper;
        this.storeAccountMapper = storeAccountMapper;
    }

    public WalletResponse getWalletData(Long storeId) {
        // 1. storeId -> SysUser -> userId
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStoreId, storeId)
                        .last("LIMIT 1"));
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. userId -> Wallet
        Wallet wallet = walletMapper.selectOne(
                new LambdaQueryWrapper<Wallet>()
                        .eq(Wallet::getUserId, user.getId())
                        .last("LIMIT 1"));
        if (wallet == null) {
            throw new RuntimeException("钱包不存在");
        }

        // 3. walletId -> StoreAccounts
        List<StoreAccount> accounts = storeAccountMapper.selectList(
                new LambdaQueryWrapper<StoreAccount>()
                        .eq(StoreAccount::getWalletId, wallet.getId()));

        // 4. 聚合计算
        BigDecimal storeBalanceTotal = accounts.stream()
                .map(StoreAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBalance = storeBalanceTotal.add(wallet.getRechargeBalance());

        BigDecimal pendingTotal = accounts.stream()
                .map(StoreAccount::getPendingPayment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal needRechargeTotal = totalBalance.subtract(pendingTotal);

        // 5. 组装响应
        WalletResponse resp = new WalletResponse();
        resp.setWalletId(wallet.getId());
        resp.setRechargeBalance(wallet.getRechargeBalance());
        resp.setTotalBalance(totalBalance);
        resp.setStoreBalanceTotal(storeBalanceTotal);
        resp.setNeedRechargeTotal(needRechargeTotal);

        List<WalletResponse.AccountInfo> accountInfos = accounts.stream()
                .map(a -> {
                    WalletResponse.AccountInfo info = new WalletResponse.AccountInfo();
                    info.setId(a.getId());
                    info.setStoreName(a.getStoreName());
                    info.setBalance(a.getBalance());
                    info.setNeedRecharge(a.getNeedRecharge());
                    info.setPendingPayment(a.getPendingPayment());
                    return info;
                })
                .collect(Collectors.toList());
        resp.setAccounts(accountInfos);

        return resp;
    }
}
```

- [ ] **Step 2: 提交**

```bash
git add back/src/main/java/com/demo/service/WalletService.java
git commit -m "feat: add WalletService with aggregation logic"
```

---
### Task 8: WalletService 单元测试

**文件:** 新建 back/src/test/java/com/demo/service/WalletServiceTest.java

参考 HomeServiceTest 模式，Mockito + JUnit 5。测试 4 个方法：

1. shouldReturnWalletDataWithAggregatedBalances — mock SysUser/Wallet/2个StoreAccount，验证 totalBalance=52380.50, storeBalanceTotal=48000.00, needRechargeTotal=50880.50
2. shouldThrowWhenUserNotFound — sysUserMapper 返回 null，断言 RuntimeException(用户不存在)
3. shouldThrowWhenWalletNotFound — walletMapper 返回 null，断言 RuntimeException(钱包不存在)
4. shouldHandleEmptyAccountList — storeAccountMapper 返回空列表，验证 totalBalance=rechargeBalance

完整代码见 openspec/changes/wallet-center/specs/wallet-center-home/spec.md 需求规格.

Step 1: 编写测试 -> Step 2: mvn test -Dtest=WalletServiceTest 确认失败 -> Step 3: git commit

---

### Task 9: WalletController + 测试

**文件:** 新建 back/src/main/java/com/demo/controller/WalletController.java, back/src/test/java/com/demo/controller/WalletControllerTest.java

WalletController: @RestController, @RequestMapping("/api/wallet"), 注入 WalletService + SysUserMapper, getCurrentStoreId() 从 SecurityContext 取 storeId, GET / 返回 Result<WalletResponse>

WalletControllerTest: @WebMvcTest(WalletController.class), @MockBean WalletService + SysUserMapper, @WithMockUser 测试 shouldReturnWalletData 验证 jsonPath code=200 和 data.totalBalance

---

### Task 10: 安装 remixicon + main.ts 引入



在 front/src/main.ts 顶部添加: import 'remixicon/fonts/remixicon.css'

---
### Task 11: useWalletStore

**文件:** 新建 front/src/stores/wallet.ts



参考 home.ts store 模式。

---


### Task 12: WalletPage.vue 重写

**文件:** 重写 front/src/views/WalletPage.vue

完整布局 4 模块（基于 v7 mockup 确认稿）：

- 整体背景: linear-gradient(180deg,#3a7bd5 0%,#a0c8f8 150px,#f1f1f1 150px)
- 模块1 余额卡片: linear-gradient(180deg,#7eb3f5,#bedaf8 40%,#e8f0fa 65%,#fff 80%) 整卡平滑渐变
  - 总余额行: 标签 18px 灰色 + ri-eye-line/ri-eye-off-line 切换 + 数值 36px 黑色加粗
  - 三列并排 (flex, 竖线分隔): 门店余额汇总/一键提现(白底蓝边) | 充值账号余额/提现到门店(白底蓝边) | 需充值汇总+ri-information-line/充值(蓝底白字)
  - 按钮 width:fit-content
- 模块2 入口卡片: flex 并排, 我的账户(浅红#fef5f5) + 银行卡管理(浅蓝#f0f5fe)
  - 左右结构: 左侧标题+查看按钮(白底蓝边), 右侧 ri-user-line/ri-bank-card-line
- 模块3 账户明细: v-for 遍历 walletData.accounts, 白色卡片列表
  - 行1: storeName(左) | balance+ri-arrow-right-s-line(右, 黑色加粗)
  - 行2: 需充值/元和待补缴/元 space-evenly, 数值在标签下方
  - 行3: 提现/账单明细/收支明细 space-between
- 模块4 说明: 直接底部文字, 仅标题加粗, 6条术语

交互: eye toggle -> toggleAmount(), info icon -> showToast(公式), 所有按钮 -> showToast(功能开发中)

组件: van-icon(name=用 remixicon class), showToast from vant

### Task 13: WalletPage 测试

**文件:** 重写 front/src/views/__tests__/WalletPage.test.ts



### Task 14: ProfilePage 图标更新

**文件:** 修改 front/src/views/ProfilePage.vue

将钱包入口卡片中的 emoji 💳 替换为: class="ri-bank-card-line" style="font-size:28px"

### Task 15: 验证

- [ ] 15.1 cd back && mvn test - 所有测试通过
- [ ] 15.2 cd front && npx vitest run - 所有测试通过
- [ ] 15.3 启动后端 + 前端, 访问 /wallet 验证页面渲染、eye toggle、toast

---
