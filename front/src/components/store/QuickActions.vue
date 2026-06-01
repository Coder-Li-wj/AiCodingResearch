<template>
  <div class="quick-actions">
    <div class="actions-title">快捷操作</div>
    <div class="actions-row">
      <div class="action-item" style="background:#f6ffed;border-color:#d9f7be;">
        <span style="font-size:18px;">📊</span>
        <span style="font-size:10px;color:#52c41a;margin-top:4px;">营业报表</span>
      </div>
      <div class="action-item" style="background:#fff7e6;border-color:#ffe7ba;">
        <span style="font-size:18px;">🎯</span>
        <span style="font-size:10px;color:#fa8c16;margin-top:4px;">活动报名</span>
      </div>
      <div class="action-item" style="background:#f0f5ff;border-color:#d6e4ff;">
        <span style="font-size:18px;">📢</span>
        <span style="font-size:10px;color:#1677ff;margin-top:4px;">公告通知</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.quick-actions { background: #fff; border-radius: 12px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.04); }
.actions-title { font-size: 13px; font-weight: 600; color: #333; margin-bottom: 12px; }
.actions-row { display: flex; gap: 10px; }
.action-item {
  flex: 1; border-radius: 8px; padding: 12px; text-align: center; border: 1px solid;
  display: flex; flex-direction: column; align-items: center;
}
</style>
