import { defineStore } from 'pinia'
import { ref } from 'vue'
import { request } from '../utils/request'

export interface AccountInfo {
  id: number
  storeName: string
  balance: number
  needRecharge: number
  pendingPayment: number
}

export interface WalletData {
  walletId: number
  rechargeBalance: number
  totalBalance: number
  storeBalanceTotal: number
  needRechargeTotal: number
  accounts: AccountInfo[]
}

export const useWalletStore = defineStore('wallet', () => {
  const walletData = ref<WalletData | null>(null)
  const showAmount = ref(true)
  const loading = ref(false)

  async function fetchWallet() {
    loading.value = true
    try {
      walletData.value = await request<WalletData>('/wallet')
    } finally {
      loading.value = false
    }
  }

  function toggleAmount() {
    showAmount.value = !showAmount.value
  }

  function formatAmount(value: number | undefined): string {
    if (!showAmount.value || value === undefined) return '****'
    return value.toFixed(2)
  }

  return { walletData, showAmount, loading, fetchWallet, toggleAmount, formatAmount }
})
