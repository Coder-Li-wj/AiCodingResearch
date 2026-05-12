<script setup lang="ts">
import { ref } from 'vue'
import MsgTabs from '../components/messages/MsgTabs.vue'
import MsgItem from '../components/messages/MsgItem.vue'

const activeTab = ref(0)

const todoItems = [
  { icon: '📋', iconBg: '#fff7e6', title: '商品上架申请待审核', desc: '张伟提交了3个新品上架申请', time: '10分钟前', tag: '待处理', tagColor: '#ff4d4f' },
  { icon: '🔄', iconBg: '#f0f5ff', title: '员工异动审批', desc: '李红申请调岗至朝阳旗舰店', time: '30分钟前', tag: '待处理', tagColor: '#ff4d4f' },
  { icon: '✅', iconBg: '#f6ffed', title: '合同续签审批', desc: '门店租赁合同即将到期，需续签审批', time: '1小时前', tag: '即将到期', tagColor: '#fa8c16' }
]

const noticeItems = [
  { icon: '🔔', iconBg: '#f0f5ff', title: '系统升级通知', desc: '平台将于5月15日凌晨进行系统升级', time: '2小时前', tag: '系统', tagColor: '#1677ff' },
  { icon: '📈', iconBg: '#f6ffed', title: '业绩提醒', desc: '本月业绩目标已完成85%，继续加油！', time: '5小时前', tag: '业绩', tagColor: '#52c41a' }
]

const taskItems = [
  { icon: '📝', iconBg: '#fff7e6', title: '完成本月经营报表', desc: '请于5月20日前提交本月经营数据', time: '1天前', tag: '进行中', tagColor: '#1677ff' }
]
</script>

<template>
  <div class="messages-page">
    <MsgTabs v-model:active="activeTab" />
    <div class="msg-list">
      <template v-if="activeTab === 0">
        <div class="group-label">待审核事项</div>
        <MsgItem v-for="item in todoItems.slice(0, 2)" :key="item.title" v-bind="item" />
        <div class="group-label">待处理审批</div>
        <MsgItem v-for="item in todoItems.slice(2)" :key="item.title" v-bind="item" />
      </template>
      <template v-if="activeTab === 1">
        <div class="group-label">系统通知</div>
        <MsgItem v-for="item in noticeItems" :key="item.title" v-bind="item" />
      </template>
      <template v-if="activeTab === 2">
        <div class="group-label">平台任务</div>
        <MsgItem v-for="item in taskItems" :key="item.title" v-bind="item" />
      </template>
    </div>
    <div class="safe-bottom"></div>
  </div>
</template>

<style scoped>
.messages-page { background: #f0f2f5; min-height: 100vh; }
.msg-list { padding: 12px 16px; }
.group-label { font-size: 11px; color: #999; margin-bottom: 8px; padding: 4px 0; }
.group-label + .group-label { margin-top: 16px; }
.safe-bottom { height: 60px; }
</style>
