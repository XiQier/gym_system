<template>
  <div class="auth-layout">
    <div class="auth-hero">
      <div class="brand">
        <span class="brand-dot"></span>
        <span>健身房数据管理</span>
      </div>
      <h1>专注体测与训练管理</h1>
      <p>为私教与会员提供清晰、可追踪的体测数据与训练方案。</p>
      <ul>
        <li>体测记录与趋势对比</li>
        <li>训练计划与执行追踪</li>
        <li>会员档案与随访提醒</li>
      </ul>
    </div>
    <div class="auth-card">
      <RouterView />
    </div>
  </div>
</template>

<style scoped>
.auth-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 420px);
  min-height: 100vh;
  background: linear-gradient(135deg, #eff6ff 0%, #f8fafc 45%, #ffffff 100%);
}

.auth-hero {
  padding: 72px 64px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  color: #1e293b;
}

.brand-dot {
  width: 12px;
  height: 12px;
  border-radius: 999px;
  background: #2563eb;
  box-shadow: 0 0 0 6px rgba(37, 99, 235, 0.15);
}

.auth-hero h1 {
  margin: 0;
  font-size: 36px;
  color: #0f172a;
}

.auth-hero p {
  margin: 0;
  color: #475569;
}

.auth-hero ul {
  padding: 0;
  margin: 0;
  list-style: none;
  display: grid;
  gap: 12px;
  color: #334155;
}

.auth-hero li::before {
  content: '●';
  color: #2563eb;
  margin-right: 8px;
}

.auth-card {
  background: #ffffff;
  padding: 48px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: -20px 0 40px rgba(15, 23, 42, 0.08);
}

@media (max-width: 960px) {
  .auth-layout {
    grid-template-columns: 1fr;
  }

  .auth-hero {
    display: none;
  }

  .auth-card {
    min-height: 100vh;
  }
}
</style>
