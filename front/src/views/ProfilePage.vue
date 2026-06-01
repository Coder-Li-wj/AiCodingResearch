<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useAuthStore } from '../stores/auth'
import ProfileHeader from '../components/profile/ProfileHeader.vue'
import CreditScore from '../components/profile/CreditScore.vue'
import WalletCard from '../components/profile/WalletCard.vue'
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
    <WalletCard />
    <AgreementList />
    <div class="logout-section">
      <van-button type="danger" block round @click="onLogout">退出登录</van-button>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.profile-page { background: #f0f2f5; min-height: 100vh; }
.logout-section { margin: 24px 16px; }
.safe-bottom { height: 60px; }
</style>
