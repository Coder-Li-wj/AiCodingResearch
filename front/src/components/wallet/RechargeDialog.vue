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
