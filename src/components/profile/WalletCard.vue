<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()
</script>

<template>
  <div class="wallet-card">
    <div class="wallet-top">
      <span class="wallet-title">💳 我的钱包</span>
      <span class="wallet-link">收支明细 →</span>
    </div>
    <div class="balance-area">
      <div class="balance-label">账户余额 (元)</div>
      <div class="balance-value">¥{{ user.balance.toLocaleString() }}</div>
    </div>
    <div class="wallet-actions">
      <div class="wallet-btn primary">提现</div>
      <div class="wallet-btn secondary">银行卡</div>
    </div>
  </div>
</template>

<style scoped>
.wallet-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
}
.wallet-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.wallet-title { font-size: 14px; font-weight: 600; color: #333; }
.wallet-link { font-size: 11px; color: #1677ff; }
.balance-area { text-align: center; padding: 12px 0; }
.balance-label { font-size: 11px; color: #999; }
.balance-value { font-size: 32px; font-weight: 700; color: #333; margin-top: 6px; }
.wallet-actions { display: flex; gap: 10px; }
.wallet-btn { flex: 1; border-radius: 8px; padding: 10px; text-align: center; font-size: 13px; font-weight: 500; }
.wallet-btn.primary { background: linear-gradient(135deg, #1677ff, #4096ff); color: #fff; }
.wallet-btn.secondary { background: #f0f5ff; color: #1677ff; }
</style>
