<script setup lang="ts">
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
</script>

<template>
  <div class="wallet-page">
    <!-- 模块1: 余额卡片 -->
    <div class="balance-card">
      <div class="total-row">
        <div class="total-label-row">
          <span class="t-label">总余额</span>
          <i
            :class="wallet.showAmount ? 'ri-eye-line' : 'ri-eye-off-line'"
            class="eye-icon"
            @click="wallet.toggleAmount()"
          />
        </div>
        <div class="t-amount">{{ wallet.formatAmount(wallet.walletData?.totalBalance) }}</div>
      </div>
      <div class="triple-row">
        <div class="triple-item">
          <span class="ti-label">门店余额汇总</span>
          <span class="ti-value">{{ wallet.formatAmount(wallet.walletData?.storeBalanceTotal) }}</span>
          <button class="ti-btn btn-outline" @click="onFeatureToast">一键提现</button>
        </div>
        <div class="triple-item">
          <span class="ti-label">充值账号余额</span>
          <span class="ti-value">{{ wallet.formatAmount(wallet.walletData?.rechargeBalance) }}</span>
          <button class="ti-btn btn-outline" @click="onFeatureToast">提现到门店</button>
        </div>
        <div class="triple-item">
          <span class="ti-label">
            需充值汇总
            <i class="ri-information-line info-dot" @click="onInfoClick" />
          </span>
          <span class="ti-value">{{ wallet.formatAmount(wallet.walletData?.needRechargeTotal) }}</span>
          <button class="ti-btn btn-primary" @click="showRechargeDialog = true">充值</button>
        </div>
      </div>
    </div>

    <!-- 模块2: 入口卡片 -->
    <div class="entry-section">
      <div class="entry-card entry-red" @click="onFeatureToast">
        <div class="ec-left">
          <span class="ec-title">我的账户</span>
          <span class="ec-view">查看</span>
        </div>
        <i class="ri-user-line ec-icon" />
      </div>
      <div class="entry-card entry-blue" @click="onFeatureToast">
        <div class="ec-left">
          <span class="ec-title">银行卡管理</span>
          <span class="ec-view">查看</span>
        </div>
        <i class="ri-bank-card-line ec-icon" />
      </div>
    </div>

    <!-- 模块3: 账户明细 -->
    <div class="acct-section">
      <div class="sec-title">账户明细</div>
      <div class="acct-card" v-for="acct in wallet.walletData?.accounts ?? []" :key="acct.id">
        <div class="row1">
          <span class="store-name">{{ acct.storeName }}</span>
          <span class="store-balance">
            {{ wallet.formatAmount(acct.balance) }}
            <i class="ri-arrow-right-s-line" />
          </span>
        </div>
        <div class="row2">
          <div class="col">
            <div class="m-label">需充值/元</div>
            <div class="m-val">{{ wallet.formatAmount(acct.needRecharge) }}</div>
          </div>
          <div class="col">
            <div class="m-label">待补缴/元</div>
            <div class="m-val">{{ wallet.formatAmount(acct.pendingPayment) }}</div>
          </div>
        </div>
        <div class="row3">
          <span @click="onFeatureToast">提现 &gt;</span>
          <span @click="onFeatureToast">账单明细 &gt;</span>
          <span @click="onFeatureToast">收支明细 &gt;</span>
        </div>
      </div>
    </div>

    <!-- 模块4: 说明 -->
    <div class="notes">
      <div class="notes-title">说明</div>
      <div class="note-item">
        1、钱包：资金管理工具的统称，每个加盟商只有一个钱包，每个钱包可以有多个账户<br>
        2、账户：管理单个门店交易数据的工具，每个门店有且只有一个账户<br>
        3、总余额：所有账户余额的合计<br>
        4、充值账号明细：钱包充值与扣款记录明细<br>
        5、账户待缴款：所有账户待缴款合计<br>
        6、需充值：所有账户待缴款-钱包余额的值；订货系统自动解锁时间为12:17-24:00，已完成充值且需充值金额为0，将在15-30分钟内自动解锁
      </div>
    </div>
    <div class="safe-bottom" />
  </div>

  <RechargeDialog v-model:show="showRechargeDialog" :whitelist-names="whitelistNames" />
</template>

<style scoped>
.wallet-page {
  background: linear-gradient(180deg, #3a7bd5 0%, #a0c8f8 150px, #f1f1f1 150px);
  min-height: 100vh;
  padding-top: 8px;
  padding-bottom: 24px;
}

/* 模块1 */
.balance-card {
  margin: 8px 12px 10px;
  background: linear-gradient(180deg, #7eb3f5 0%, #bedaf8 40%, #e8f0fa 65%, #fff 80%);
  border-radius: 16px;
  overflow: hidden;
}
.total-row {
  padding: 18px 16px 12px;
}
.total-label-row {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
}
.t-label {
  font-size: 18px;
  color: #999;
}
.eye-icon {
  font-size: 16px;
  cursor: pointer;
  color: #999;
}
.t-amount {
  font-size: 36px;
  font-weight: 700;
  letter-spacing: 1px;
  color: #000;
  text-align: center;
}
.triple-row {
  display: flex;
  padding: 10px 8px 14px;
}
.triple-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 0 4px;
}
.triple-item + .triple-item {
  border-left: 1px solid rgba(0, 0, 0, 0.06);
}
.ti-label {
  font-size: 11px;
  color: #666;
  margin-bottom: 6px;
}
.ti-value {
  font-size: 16px;
  font-weight: 700;
  color: #333;
  margin-bottom: 8px;
}
.ti-btn {
  border: none;
  border-radius: 14px;
  padding: 5px 14px;
  font-size: 11px;
  font-weight: 500;
  cursor: pointer;
  width: fit-content;
  white-space: nowrap;
}
.btn-outline {
  background: #fff;
  color: #4d8de8;
  border: 1px solid #4d8de8;
}
.btn-primary {
  background: #4d8de8;
  color: #fff;
}
.info-dot {
  display: inline-block;
  width: 13px;
  height: 13px;
  background: rgba(0, 0, 0, 0.15);
  border-radius: 50%;
  text-align: center;
  line-height: 13px;
  font-size: 10px;
  margin-left: 3px;
  cursor: pointer;
  color: #666;
}

/* 模块2 */
.entry-section {
  display: flex;
  gap: 10px;
  margin: 8px 12px;
}
.entry-card {
  flex: 1;
  border-radius: 12px;
  padding: 14px 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
}
.entry-red {
  background: linear-gradient(135deg, #fef5f5, #fdf0f0);
}
.entry-blue {
  background: linear-gradient(135deg, #f0f5fe, #ebf2fd);
}
.ec-left {
  display: flex;
  flex-direction: column;
}
.ec-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}
.ec-view {
  font-size: 11px;
  color: #4d8de8;
  margin-top: 6px;
  background: #fff;
  border: 1px solid #4d8de8;
  border-radius: 12px;
  padding: 3px 10px;
  width: fit-content;
  white-space: nowrap;
}
.ec-icon {
  font-size: 28px;
}

/* 模块3 */
.acct-section {
  margin: 0 12px;
}
.sec-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  padding: 8px 4px;
}
.acct-card {
  background: #fff;
  border-radius: 12px;
  padding: 14px 16px;
  margin-bottom: 10px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}
.row1 {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.store-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}
.store-balance {
  font-size: 15px;
  font-weight: 700;
  color: #000;
}
.row2 {
  display: flex;
  justify-content: space-evenly;
  margin-top: 12px;
}
.col {
  text-align: center;
}
.m-label {
  font-size: 12px;
  color: #999;
}
.m-val {
  font-size: 15px;
  font-weight: 600;
  color: #000;
  margin-top: 4px;
}
.row3 {
  display: flex;
  justify-content: space-between;
  margin-top: 14px;
  padding: 12px 0 0;
  border-top: 1px solid #f0f0f0;
}
.row3 span {
  font-size: 13px;
  color: #1989fa;
  cursor: pointer;
}

/* 模块4 */
.notes {
  margin: 16px 16px 0;
}
.notes-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}
.note-item {
  font-size: 11px;
  color: #888;
  line-height: 1.9;
}
.safe-bottom {
  height: 24px;
}
</style>
