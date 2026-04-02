<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="admin-brand">
        <div class="admin-brand-icon">🛠️</div>
        <div>
          <div class="admin-brand-title">管理端</div>
          <div class="admin-brand-subtitle">题库 · 组卷 · 公告 · 用户</div>
        </div>
      </div>

      <div class="admin-menu-title">工作台导航</div>
      <el-menu :default-active="active" router class="admin-menu">
        <el-menu-item index="/admin/banks"><el-icon><Files /></el-icon><span>题库导入</span></el-menu-item>
        <el-menu-item index="/admin/audio"><el-icon><Headset /></el-icon><span>音频上传</span></el-menu-item>
        <el-menu-item index="/admin/papers"><el-icon><DocumentCopy /></el-icon><span>资源绑定组卷</span></el-menu-item>
        <el-menu-item index="/admin/announcements"><el-icon><Bell /></el-icon><span>系统公告</span></el-menu-item>
        <el-menu-item index="/admin/users"><el-icon><User /></el-icon><span>用户管理</span></el-menu-item>
      </el-menu>

<!--      <div class="admin-side-card">-->
<!--        <div class="admin-side-card-emoji">📦</div>-->
<!--        <div class="admin-side-card-title">管理提示</div>-->
<!--        <div class="admin-side-card-text">当前版本已移除“考务监控和导出”，管理端只保留题库、音频、组卷、公告和用户管理。</div>-->
<!--      </div>-->
    </aside>

    <section class="admin-main">
      <header class="admin-topbar">
        <div>
          <div class="admin-title">大学英语四六级在线试题库系统</div>
          <div class="admin-subtitle">统一配置题库资源，快速完成考试业务管理 ✨</div>
        </div>
        <div class="admin-topbar-right">
<!--          <div class="admin-tag">精简版管理台</div>-->
          <el-dropdown trigger="hover" @command="handleCommand">
            <div class="admin-user-chip">
              <div class="admin-user-avatar">{{ (displayName || 'A').slice(0,1) }}</div>
              <span>{{ displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="users">👥 用户管理</el-dropdown-item>
                <el-dropdown-item command="announcements">📣 系统公告</el-dropdown-item>
                <el-dropdown-item divided command="logout">🚪 退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <div class="admin-content">
        <router-view />
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Bell, DocumentCopy, Files, Headset, User } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const active = computed(() => route.path)
const displayName = computed(() => auth.nickname || auth.username || '管理员')

function logout() {
  auth.logout()
  router.push('/login')
}

function handleCommand(command) {
  if (command === 'logout') return logout()
  if (command === 'users') return router.push('/admin/users')
  if (command === 'announcements') return router.push('/admin/announcements')
}
</script>

<style scoped>
.admin-shell {
  display:flex;
  min-height: 100vh;
  background:
    radial-gradient(circle at left top, rgba(14, 165, 233, 0.1), transparent 30%),
    radial-gradient(circle at right bottom, rgba(59, 130, 246, 0.08), transparent 24%),
    linear-gradient(180deg, #f5f7fb 0%, #eef3fb 100%);
}
.admin-sidebar {
  width: 270px;
  padding: 18px 16px;
  border-right: 1px solid #e9eef8;
  background: rgba(255,255,255,0.86);
  backdrop-filter: blur(16px);
  display:flex;
  flex-direction:column;
}
.admin-brand {
  display:flex;
  align-items:center;
  gap:14px;
  padding: 16px;
  border-radius: 22px;
  color:#fff;
  background: linear-gradient(135deg, #0ea5e9, #2563eb 55%, #1d4ed8);
  box-shadow: 0 12px 28px rgba(37, 99, 235, 0.2);
}
.admin-brand-icon { width: 52px; height: 52px; border-radius: 16px; display:flex; align-items:center; justify-content:center; background: rgba(255,255,255,0.18); font-size: 28px; }
.admin-brand-title { font-size: 22px; font-weight: 800; }
.admin-brand-subtitle { margin-top:4px; font-size: 12px; color: rgba(255,255,255,0.82); }
.admin-menu-title { margin: 20px 8px 10px; font-size:12px; color:#8a94a7; font-weight:700; letter-spacing:1px; }
.admin-menu { border-right:none; background: transparent; }
:deep(.admin-menu .el-menu-item) { height: 52px; margin-bottom:8px; border-radius:16px; font-weight:700; color:#47546f; }
:deep(.admin-menu .el-menu-item:hover) { background: linear-gradient(135deg, #f3f9ff, #f4f3ff); }
:deep(.admin-menu .el-menu-item.is-active) { background: linear-gradient(135deg, #eaf5ff, #eff2ff); color:#1d4ed8; }
.admin-side-card { margin-top:auto; padding:18px; border-radius:22px; background:#fff; border:1px solid #edf2fb; box-shadow: 0 10px 25px rgba(31,44,77,0.06); }
.admin-side-card-emoji { font-size: 28px; }
.admin-side-card-title { margin-top:10px; font-size:16px; font-weight:700; color:#22304f; }
.admin-side-card-text { margin-top:8px; color:#768196; line-height:1.8; font-size:13px; }
.admin-main { flex:1; display:flex; flex-direction:column; min-width:0; }
.admin-topbar { height: 82px; padding: 0 24px; display:flex; align-items:center; justify-content:space-between; border-bottom: 1px solid rgba(230,236,246,0.9); background: rgba(255,255,255,0.72); backdrop-filter: blur(18px); }
.admin-title { font-size: 28px; font-weight: 800; color:#1f2c4d; }
.admin-subtitle { margin-top:6px; color:#7a8395; font-size:13px; }
.admin-topbar-right { display:flex; align-items:center; gap:14px; }
.admin-tag { padding: 10px 14px; border-radius:999px; background: linear-gradient(135deg, #e0f2fe, #eef2ff); color:#1e40af; font-weight:700; font-size:13px; }
.admin-user-chip { min-width: 144px; padding: 8px 14px 8px 10px; border-radius:999px; background:#fff; border:1px solid #edf1f7; display:flex; align-items:center; gap:10px; box-shadow: 0 8px 20px rgba(31,44,77,0.06); cursor:pointer; }
.admin-user-avatar { width:34px; height:34px; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800; background: linear-gradient(135deg, #0ea5e9, #2563eb); }
.admin-content { padding: 22px; overflow:auto; }
@media (max-width: 1100px) {
  .admin-sidebar { width: 220px; }
  .admin-tag { display:none; }
  .admin-title { font-size: 22px; }
}
</style>
