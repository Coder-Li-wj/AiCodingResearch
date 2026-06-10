# 充值提醒弹窗 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现钱包中心充值按钮的充值提醒弹窗 — van-popup 居中弹窗、白名单户名表格、银行信息复制、确定关闭

**Architecture:** 独立 RechargeDialog.vue 组件（van-popup + scoped CSS），通过 v-model:show 双向绑定控制显隐，WalletPage 引入使用。白名单和银行信息本期硬编码。

**Tech Stack:** Vue 3.5, Vant 4.9, TypeScript, Vitest 4, @testing-library/vue 8

---

## 文件结构

| 文件 | 操作 | 职责 |
|------|------|------|
| `front/src/components/wallet/RechargeDialog.vue` | 新建 | 充值提醒弹窗组件 |
| `front/src/views/WalletPage.vue` | 修改 | 引入组件、替换充值按钮事件 |
| `front/src/components/wallet/__tests__/RechargeDialog.test.ts` | 新建 | 弹窗组件测试 |
| `front/src/views/__tests__/WalletPage.test.ts` | 修改 | 新增充值弹窗展示测试 |

---

### Task 1: 创建 RechargeDialog.vue 组件

**Files:**
- Create: `front/src/components/wallet/RechargeDialog.vue`

- [ ] **Step 1: 编写 RechargeDialog.vue**

```vue
<script setup lang="ts">
import { showSuccessToast } from 'vant'

interface WhitelistEntry {
  name: string
}

const props = defineProps<{
  show: boolean
  whitelistNames: string[]
}>()

const emit = defineEmits<{
  (e: 'update:show', value: boolean): void
}>()

const entries: WhitelistEntry[] = props.whitelistNames.map((name) => ({ name }))

const bankInfo = {
  accountNumber: '30206468399680',
  accountName: '广州市钱大妈农产品有限公司',
  bankName: '平安银行',
  branchName: '广州分行营业部'
}

function onClose() {
  emit('update:show', false)
}

async function onCopy(text: string) {
  try {
    await navigator.clipboard.writeText(text)
    showSuccessToast('复制成功')
  } catch {
    // 非 HTTPS 降级：使用 execCommand
    const textarea = document.createElement('textarea')
    textarea.value = text
    textarea.style.position = 'fixed'
    textarea.style.opacity = '0'
    document.body.appendChild(textarea)
    textarea.select()
    try {
      document.execCommand('copy')
      showSuccessToast('复制成功')
    } catch {
      showSuccessToast('复制失败，请手动复制')
    }
    document.body.removeChild(textarea)
  }
}
</script>

<template>
  <van-popup
    :show="show"
    :close-on-click-overlay="true"
    position="center"
    round
    @update:show="emit('update:show', $event)"
  >
    <div class="dialog-wrapper">
      <!-- 标题 -->
      <div class="dialog-title">充值提醒</div>

      <!-- 内容区域 -->
      <div class="dialog-body">
        <!-- 提示文本 -->
        <div class="notice-text">
          <div>尊敬的加盟商朋友：</div>
          <div class="notice-indent">由于银行的账号限制，目前只有开通了白名单的户名可进行充值打款。</div>
        </div>

        <!-- 白名单标题 -->
        <div class="whitelist-title">当前已开通白名单（可打款）的户名：</div>

        <!-- 白名单表格 -->
        <div class="whitelist-table">
          <div
            v-for="(entry, index) in entries"
            :key="index"
            class="whitelist-row"
            :class="{ 'whitelist-row--zebra': index % 2 === 1 }"
          >
            <div class="whitelist-label">户名</div>
            <div class="whitelist-name">{{ entry.name }}</div>
          </div>
        </div>

        <!-- 分隔线 -->
        <div class="divider" />

        <!-- 银行转账提示 -->
        <div class="bank-title">请复制以下内容前往银行APP转账</div>

        <!-- 银行信息 -->
        <div class="bank-list">
          <div class="bank-row">
            <span class="bank-label">充值账号</span>
            <span class="bank-value">
              {{ bankInfo.accountNumber }}
              <span class="copy-icon" @click="onCopy(bankInfo.accountNumber)">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#999" stroke-width="2.5">
                  <rect x="9" y="9" width="13" height="13" rx="2"/>
                  <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
                </svg>
              </span>
            </span>
          </div>
          <div class="bank-row">
            <span class="bank-label">账户名称</span>
            <span class="bank-value">
              {{ bankInfo.accountName }}
              <span class="copy-icon" @click="onCopy(bankInfo.accountName)">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#999" stroke-width="2.5">
                  <rect x="9" y="9" width="13" height="13" rx="2"/>
                  <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
                </svg>
              </span>
            </span>
          </div>
          <div class="bank-row">
            <span class="bank-label">收款银行</span>
            <span class="bank-value">{{ bankInfo.bankName }}</span>
          </div>
          <div class="bank-row">
            <span class="bank-label">收款支行</span>
            <span class="bank-value">{{ bankInfo.branchName }}</span>
          </div>
        </div>
      </div>

      <!-- 确定按钮 -->
      <div class="dialog-footer">
        <button class="confirm-btn" @click="onClose">确定</button>
      </div>
    </div>
  </van-popup>
</template>

<style scoped>
.dialog-wrapper {
  width: calc(100vw - 48px);
  max-height: 85vh;
  display: flex;
  flex-direction: column;
}

.dialog-title {
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  color: #323233;
  padding: 24px 24px 0;
  flex-shrink: 0;
}

.dialog-body {
  padding: 16px 24px 0;
  overflow-y: auto;
  flex: 1;
}

/* 提示文本 */
.notice-text {
  font-size: 14px;
  color: #999;
  line-height: 1.8;
  margin-bottom: 14px;
}
.notice-indent {
  text-indent: 2em;
}

/* 白名单标题 */
.whitelist-title {
  font-size: 13px;
  font-weight: 600;
  color: #1989fa;
  margin-bottom: 8px;
}

/* 白名单表格 */
.whitelist-table {
  border: 1px solid #ebedf0;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
  font-size: 13px;
}
.whitelist-row {
  display: flex;
  color: #323233;
}
.whitelist-row + .whitelist-row {
  border-top: 1px solid #ebedf0;
}
.whitelist-row--zebra {
  background: #f7f8fa;
}
.whitelist-label {
  flex: 0 0 72px;
  padding: 10px 12px;
  border-right: 1px solid #ebedf0;
  font-weight: 700;
  text-align: center;
}
.whitelist-name {
  flex: 1;
  padding: 10px 12px;
  text-align: center;
}

/* 分隔线 */
.divider {
  border-top: 1px dashed #ebedf0;
  margin-bottom: 16px;
}

/* 银行转账提示 */
.bank-title {
  font-size: 16px;
  font-weight: 700;
  color: #323233;
  margin-bottom: 14px;
}

/* 银行信息 */
.bank-list {
  font-size: 14px;
  line-height: 2.6;
}
.bank-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.bank-label {
  color: #646566;
}
.bank-value {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #323233;
}
.copy-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 4px;
  cursor: pointer;
}

/* 按钮区 */
.dialog-footer {
  padding: 16px 24px 24px;
  flex-shrink: 0;
}
.confirm-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 22px;
  background: #1989fa;
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
}
</style>
```

- [ ] **Step 2: 提交**

```bash
git add front/src/components/wallet/RechargeDialog.vue
git commit -m "feat: add RechargeDialog component"
```

---

### Task 2: WalletPage 集成充值弹窗

**Files:**
- Modify: `front/src/views/WalletPage.vue`

- [ ] **Step 1: 修改 WalletPage.vue**

在 `<script setup>` 顶部新增导入和状态：

```ts
import { ref } from 'vue'
import RechargeDialog from '../components/wallet/RechargeDialog.vue'

const showRechargeDialog = ref(false)
const whitelistNames = ['张三', '李四', '王五']
```

将充值按钮的点击事件从 `onFeatureToast` 改为打开弹窗：

```vue
<button class="ti-btn btn-primary" @click="showRechargeDialog = true">充值</button>
```

在 `</template>` 结束前（`.wallet-page` div 关闭标签之后）新增：

```vue
<RechargeDialog v-model:show="showRechargeDialog" :whitelist-names="whitelistNames" />
```

完整修改后的 script 部分：

```ts
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { useWalletStore } from '../stores/wallet'
import RechargeDialog from '../components/wallet/RechargeDialog.vue'

const wallet = useWalletStore()
const showRechargeDialog = ref(false)
const whitelistNames = ['张三', '李四', '王五']

onMounted(() => {
  wallet.fetchWallet()
})

function onInfoClick() {
  showToast('需充值汇总 = 门店总余额 + 充值账号余额 - 总待缴金额')
}

function onFeatureToast() {
  showToast('功能开发中')
}
```

模板变更 — 充值按钮：

```vue
<button class="ti-btn btn-primary" @click="showRechargeDialog = true">充值</button>
```

模板变更 — 在 `</template>` 末尾（`</div>` 关闭 `.wallet-page` 之后）新增：

```vue
<RechargeDialog v-model:show="showRechargeDialog" :whitelist-names="whitelistNames" />
```

- [ ] **Step 2: 提交**

```bash
git add front/src/views/WalletPage.vue
git commit -m "feat: integrate RechargeDialog into WalletPage"
```

---

### Task 3: RechargeDialog 组件测试

**Files:**
- Create: `front/src/components/wallet/__tests__/RechargeDialog.test.ts`

- [ ] **Step 1: 编写 RechargeDialog.test.ts**

```ts
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { render, screen, cleanup } from '@testing-library/vue'
import userEvent from '@testing-library/user-event'
import RechargeDialog from '../RechargeDialog.vue'

function renderComponent(props: { show: boolean; whitelistNames?: string[] }) {
  cleanup()
  return render(RechargeDialog, {
    props: {
      show: props.show,
      whitelistNames: props.whitelistNames ?? ['张三', '李四', '王五']
    }
  })
}

describe('RechargeDialog - 渲染', () => {
  it('show=true 时渲染弹窗', () => {
    renderComponent({ show: true })
    expect(screen.getByText('充值提醒')).toBeInTheDocument()
  })

  it('显示提示文本', () => {
    renderComponent({ show: true })
    expect(screen.getByText('尊敬的加盟商朋友：')).toBeInTheDocument()
    expect(screen.getByText(/由于银行的账号限制/)).toBeInTheDocument()
  })

  it('显示白名单标题', () => {
    renderComponent({ show: true })
    expect(screen.getByText('当前已开通白名单（可打款）的户名：')).toBeInTheDocument()
  })

  it('渲染白名单户名列表', () => {
    renderComponent({ show: true })
    expect(screen.getByText('张三')).toBeInTheDocument()
    expect(screen.getByText('李四')).toBeInTheDocument()
    expect(screen.getByText('王五')).toBeInTheDocument()
  })

  it('渲染银行转账信息', () => {
    renderComponent({ show: true })
    expect(screen.getByText('30206468399680')).toBeInTheDocument()
    expect(screen.getByText('广州市钱大妈农产品有限公司')).toBeInTheDocument()
    expect(screen.getByText('平安银行')).toBeInTheDocument()
    expect(screen.getByText('广州分行营业部')).toBeInTheDocument()
  })

  it('渲染确定按钮', () => {
    renderComponent({ show: true })
    expect(screen.getByText('确定')).toBeInTheDocument()
  })
})

describe('RechargeDialog - 交互', () => {
  it('点击确定按钮 emit update:show false', async () => {
    const { emitted } = renderComponent({ show: true })
    await userEvent.click(screen.getByText('确定'))
    expect(emitted()['update:show'][0]).toEqual([false])
  })
})
```

- [ ] **Step 2: 运行测试确认失败（组件未引入）**

```bash
cd front && npx vitest run src/components/wallet/__tests__/RechargeDialog.test.ts
```

- [ ] **Step 3: 提交**

```bash
git add front/src/components/wallet/__tests__/RechargeDialog.test.ts
git commit -m "test: add RechargeDialog component tests"
```

---

### Task 4: WalletPage 测试更新

**Files:**
- Modify: `front/src/views/__tests__/WalletPage.test.ts`

- [ ] **Step 1: 新增充值弹窗展示测试**

在 `WalletPage.test.ts` 的 `describe` 块末尾（闭合 `})` 之前）新增：

```ts
it('点击充值按钮打开充值弹窗', async () => {
  renderComponent()
  const rechargeBtn = await screen.findByText('充值')
  await userEvent.click(rechargeBtn)
  expect(await screen.findByText('尊敬的加盟商朋友：')).toBeInTheDocument()
})
```

注意：需要在文件顶部新增导入 `userEvent`：

```ts
import userEvent from '@testing-library/user-event'
```

- [ ] **Step 2: 运行测试确认通过**

```bash
cd front && npx vitest run src/views/__tests__/WalletPage.test.ts
```

- [ ] **Step 3: 提交**

```bash
git add front/src/views/__tests__/WalletPage.test.ts
git commit -m "test: add WalletPage recharge dialog integration test"
```

---

### Task 5: 验证

- [ ] **Step 1: 运行所有测试**

```bash
cd front && npx vitest run
```

期望：所有测试通过

- [ ] **Step 2: 启动 dev server 手动验证**

```bash
cd front && npm run dev
```

访问 /wallet，点击「充值」按钮，确认弹窗正确展示、复制功能工作、确定按钮关闭弹窗。
