<script setup lang="ts">
import ProfileHeader from '../components/profile/ProfileHeader.vue'
import CreditScore from '../components/profile/CreditScore.vue'
import WalletCard from '../components/profile/WalletCard.vue'
import AgreementList from '../components/profile/AgreementList.vue'
</script>

<template>
  <div class="profile-page">
    <ProfileHeader />
    <CreditScore />
    <WalletCard />
    <AgreementList />
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.profile-page { background: #f0f2f5; min-height: 100vh; }
.safe-bottom { height: 60px; }
</style>
