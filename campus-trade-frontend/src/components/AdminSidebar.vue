<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-brand" @click="$router.push('/admin')">
        <span class="brand-icon">📚</span>
        <span class="brand-text">后台管理</span>
      </div>
      <nav class="sidebar-nav">
        <router-link to="/admin" class="nav-item" exact-active-class="nav-item--active">
          <span>📊</span> 数据概览
        </router-link>
        <router-link to="/admin/reports" class="nav-item" active-class="nav-item--active">
          <span>🚨</span> 举报处理
        </router-link>
        <router-link to="/admin/users" class="nav-item" active-class="nav-item--active">
          <span>👥</span> 用户管理
        </router-link>
        <router-link to="/admin/goods" class="nav-item" active-class="nav-item--active">
          <span>📦</span> 商品管理（含精选）
        </router-link>
        <router-link to="/admin/announcements" class="nav-item" active-class="nav-item--active">
          <span>📢</span> 公告管理
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <router-link to="/home" class="back-link">← 返回前台</router-link>
      </div>
    </aside>
    <main class="admin-main">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: calc(100vh - 56px);
  background: var(--bg-page);
}
.admin-sidebar {
  width: 220px;
  flex-shrink: 0;
  background: var(--bg-card);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 0;
}
.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 20px 20px 16px;
  cursor: pointer;
  border-bottom: 1px solid var(--border-color-light);
}
.brand-icon { font-size: 22px; }
.brand-text {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}

.sidebar-nav {
  flex: 1;
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  text-decoration: none;
  transition: all var(--transition-fast);
}
.nav-item:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}
.nav-item--active {
  background: var(--color-primary-bg);
  color: var(--color-primary);
  font-weight: 600;
}
.nav-item span { font-size: 16px; }

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid var(--border-color-light);
}
.back-link {
  font-size: 12px;
  color: var(--text-tertiary);
  text-decoration: none;
}
.back-link:hover { color: var(--color-primary); }

.admin-main {
  flex: 1;
  min-width: 0;
  padding: 24px;
}

@media (max-width: 768px) {
  .admin-sidebar { display: none; }
  .admin-main { padding: 16px; }
}
</style>
