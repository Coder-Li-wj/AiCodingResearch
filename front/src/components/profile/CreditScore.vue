<script setup lang="ts">
import { useUserStore } from '../../stores/user'
const user = useUserStore()

function scoreDeg(score: number) { return (score / 850) * 360 }
</script>

<template>
  <div class="credit-card">
    <div class="credit-top">
      <span class="credit-title">🌟 信用分</span>
      <span class="credit-link">信用记录 →</span>
    </div>
    <div class="credit-main">
      <div class="score-ring" :style="{ background: 'conic-gradient(#52c41a 0deg, #52c41a ' + scoreDeg(user.creditScore) + 'deg, #f0f0f0 ' + scoreDeg(user.creditScore) + 'deg)' }">
        <div class="score-inner">
          <div class="score-value">{{ user.creditScore }}</div>
          <div class="score-level">良好</div>
        </div>
      </div>
      <div class="score-meta">
        <div class="meta-row"><span>全国排名</span><span class="meta-val">TOP {{ user.creditRank }}</span></div>
        <div class="meta-row"><span>较上月</span><span class="meta-val up">↑ {{ user.creditChange }}分</span></div>
      </div>
    </div>
    <div class="benefits-title">专属权益</div>
    <div class="benefits-grid">
      <div v-for="b in user.benefits" :key="b.name"
        class="benefit-item" :class="{ enabled: b.enabled, disabled: !b.enabled }">
        <span :style="{ opacity: b.enabled ? 1 : 0.4 }">{{ b.enabled ? '✅' : '🔒' }}</span>
        <div>
          <div class="benefit-name">{{ b.name }}</div>
          <div class="benefit-status">{{ b.enabled ? '已开通' : (b.requiredScore + '分可开通') }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.credit-card {
  background: #fff; border-radius: 12px; padding: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08); margin: -10px 16px 12px; position: relative; z-index: 1;
}
.credit-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.credit-title { font-size: 14px; font-weight: 600; color: #333; }
.credit-link { font-size: 11px; color: #1677ff; }
.credit-main { display: flex; align-items: center; gap: 12px; margin-bottom: 14px; }
.score-ring {
  width: 72px; height: 72px; border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.score-inner {
  width: 56px; height: 56px; border-radius: 50%; background: #fff;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.score-value { font-size: 22px; font-weight: 700; color: #52c41a; }
.score-level { font-size: 9px; color: #999; }
.score-meta { flex: 1; }
.meta-row { font-size: 11px; color: #666; display: flex; justify-content: space-between; margin-bottom: 8px; }
.meta-val { color: #1677ff; font-weight: 600; }
.meta-val.up { color: #52c41a; }
.benefits-title { font-size: 12px; font-weight: 600; color: #333; margin-bottom: 8px; }
.benefits-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.benefit-item { border-radius: 8px; padding: 10px; display: flex; align-items: center; gap: 6px; }
.benefit-item.enabled { background: #f6ffed; border: 1px solid #d9f7be; }
.benefit-item.disabled { background: #fafafa; border: 1px solid #f0f0f0; }
.benefit-name { font-size: 11px; font-weight: 500; }
.benefit-item.enabled .benefit-name { color: #333; }
.benefit-item.disabled .benefit-name { color: #bbb; }
.benefit-status { font-size: 9px; }
.benefit-item.enabled .benefit-status { color: #999; }
.benefit-item.disabled .benefit-status { color: #ccc; }
</style>
