<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useAuthStore } from '../stores/auth'
import ProfileHeader from '../components/profile/ProfileHeader.vue'
import CreditScore from '../components/profile/CreditScore.vue'
import AgreementList from '../components/profile/AgreementList.vue'

const user = useUserStore()
const auth = useAuthStore()
const router = useRouter()

onMounted(() => {
  user.fetchUserInfo()
})

function onLogout() {
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <div class="profile-page">
    <ProfileHeader />
    <CreditScore />
    <div class="wallet-entry" @click="$router.push('/wallet')">
      <div class="wallet-entry-left">
        <i class="ri-bank-card-line wallet-entry-icon" />
        <div>
          <div class="wallet-entry-title">钱包中心</div>
          <div class="wallet-entry-desc">账户和银行卡都在这里管理啦~</div>
        </div>
      </div>
      <van-icon name="arrow" color="#fff" />
    </div>
    <AgreementList />
    <div class="logout-section">
      <van-button type="danger" block round @click="onLogout">退出登录</van-button>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.profile-page { background: #f0f2f5; min-height: 100vh; }
.wallet-entry {
  display: flex; align-items: center; justify-content: space-between;
  background: rgba(0, 0, 0, 0.8); border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); margin: 0 16px 12px;
  cursor: pointer;
}
.wallet-entry-left {
  display: flex; align-items: center; gap: 12px;
}
.wallet-entry-icon {
  font-size: 28px;
}
.wallet-entry-title {
  font-size: 14px; font-weight: 600; color: #fff;
}
.wallet-entry-desc {
  font-size: 11px; color: rgba(255, 255, 255, 0.65); margin-top: 2px;
}
.logout-section { margin: 24px 16px; }
.safe-bottom { height: 60px; }
</style>
