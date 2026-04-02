<template>
  <div class="student-shell" :class="{ 'sidebar-collapsed': isCollapsed }">
    <aside class="sidebar">
      <div class="sidebar-inner">
        <div class="brand-box">
          <div class="brand-logo">🎓</div>
          <div v-show="!isCollapsed" class="brand-text">
            <div class="brand-title">学生端</div>
            <div class="brand-subtitle">CET 智能练习平台</div>
          </div>
        </div>

        <div v-show="!isCollapsed" class="menu-group-title">学习导航</div>

        <el-menu
            :default-active="active"
            router
            class="side-menu"
            :collapse="isCollapsed"
            :collapse-transition="false"
        >
          <el-menu-item index="/student/practice">
            <el-icon><EditPen /></el-icon>
            <template #title>专项练习</template>
          </el-menu-item>

          <el-menu-item index="/student/mock">
            <el-icon><Timer /></el-icon>
            <template #title>全真模拟</template>
          </el-menu-item>

          <el-menu-item index="/student/wrong">
            <el-icon><Collection /></el-icon>
            <template #title>错题收录</template>
          </el-menu-item>

          <el-menu-item index="/student/stats">
            <el-icon><TrendCharts /></el-icon>
            <template #title>学情分析</template>
          </el-menu-item>
        </el-menu>

        <div v-show="!isCollapsed" class="sidebar-foot">
          <div class="foot-card">
            <div class="foot-emoji">🚀</div>
            <div class="foot-title">今日学习建议</div>
            <div class="foot-text">先做专项巩固薄弱项，再进行整套模考，提分更稳。</div>
            <div class="foot-tags">
              <span>模块练习</span>
              <span>整卷模考</span>
            </div>
          </div>
        </div>
      </div>
    </aside>

    <section class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <el-button class="collapse-btn" circle @click="toggleSidebar">
            <el-icon v-if="isCollapsed"><Expand /></el-icon>
            <el-icon v-else><Fold /></el-icon>
          </el-button>

          <div>
            <div class="page-title">大学英语四六级在线试题库系统</div>
            <div class="page-subtitle">更清晰的专项练习、更独立的全真模拟、更顺手的学习体验 ✨</div>
          </div>
        </div>

        <div class="top-actions">
          <div class="welcome-chip">🌈 今日也要稳稳上分</div>
          <el-dropdown trigger="hover" @command="handleUserCommand">
            <div class="user-chip">
              <el-badge :value="announcement.unreadCount" :hidden="announcement.unreadCount === 0">
                <div class="user-avatar">{{ displayName.slice(0, 1) }}</div>
              </el-badge>
              <span class="user-name">{{ displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">👤 个人中心</el-dropdown-item>
                <el-dropdown-item command="announcements">
                  🔔 公告
                  <span v-if="announcement.unreadCount">（{{ announcement.unreadCount }}）</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">🚪 退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content-area">
        <router-view />
      </main>
    </section>

    <el-drawer v-model="drawer" title="系统公告" size="420px" class="notice-drawer">
      <div class="drawer-toolbar">
        <div class="drawer-tip">📣 这里显示最新系统公告</div>
        <el-switch v-model="onlyUnread" active-text="只看未读" @change="load" />
      </div>

      <div class="notice-list">
        <el-empty v-if="list.length === 0" description="暂无公告" />
        <el-card v-for="a in list" :key="a.id" class="notice-card" shadow="hover">
          <div class="notice-title">{{ a.title }}</div>
          <div class="notice-time">{{ a.createdAt }}</div>
          <div v-html="a.contentHtml" class="notice-content" />
          <div class="notice-actions">
            <el-button size="small" round @click="markRead(a.id)">标记已读</el-button>
          </div>
        </el-card>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  Collection,
  EditPen,
  Expand,
  Fold,
  Timer,
  TrendCharts
} from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'
import { useAnnouncementStore } from '../stores/announcement'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const announcement = useAnnouncementStore()

const active = computed(() => route.path)
const displayName = computed(() => auth.nickname || auth.username || '同学')

const drawer = ref(false)
const onlyUnread = ref(false)
const list = ref([])

const isCollapsed = ref(localStorage.getItem('student_sidebar_collapsed') === '1')

watch(isCollapsed, (val) => {
  localStorage.setItem('student_sidebar_collapsed', val ? '1' : '0')
})

function toggleSidebar() {
  isCollapsed.value = !isCollapsed.value
}

async function load() {
  try {
    list.value = await announcement.fetchLatest(onlyUnread.value)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function openDrawer() {
  drawer.value = true
  await load()
}

async function markRead(id) {
  try {
    await announcement.markRead(id)
    ElMessage.success('已读')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function logout() {
  auth.logout()
  router.push('/login')
}

async function handleUserCommand(command) {
  if (command === 'profile') {
    router.push('/student/profile')
    return
  }
  if (command === 'announcements') {
    await openDrawer()
    return
  }
  if (command === 'logout') {
    logout()
  }
}

onMounted(async () => {
  try {
    await announcement.refreshUnreadCount()
  } catch (e) {
    // ignore
  }
})
</script>

<style scoped>
.student-shell {
  display: flex;
  min-height: 100vh;
  background:
      radial-gradient(circle at top left, rgba(79, 140, 255, 0.12), transparent 32%),
      radial-gradient(circle at right bottom, rgba(109, 99, 255, 0.09), transparent 28%),
      linear-gradient(180deg, #f4f7fb 0%, #eef3fb 100%);
}

.sidebar {
  width: 268px;
  padding: 18px 16px;
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(16px);
  border-right: 1px solid #edf1f7;
  display: flex;
  flex-direction: column;
  box-shadow: 10px 0 30px rgba(31, 44, 77, 0.04);
  transition: width 0.25s ease, padding 0.25s ease;
  overflow: hidden;
}

.sidebar-inner {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.student-shell.sidebar-collapsed .sidebar {
  width: 88px;
  padding: 18px 10px;
}

.brand-box {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  border-radius: 22px;
  background: linear-gradient(135deg, #4f8cff 0%, #6f67ff 100%);
  color: #fff;
  box-shadow: 0 12px 28px rgba(79, 140, 255, 0.22);
  min-height: 80px;
}

.student-shell.sidebar-collapsed .brand-box {
  justify-content: center;
  padding: 14px 8px;
}

.brand-logo {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: rgba(255,255,255,0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  flex-shrink: 0;
}

.brand-text {
  min-width: 0;
}

.brand-title {
  font-size: 22px;
  font-weight: 800;
}

.brand-subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: rgba(255,255,255,0.82);
}

.menu-group-title {
  margin: 20px 8px 10px;
  font-size: 12px;
  color: #8a94a7;
  font-weight: 700;
  letter-spacing: 1px;
}

.side-menu {
  border-right: none;
  background: transparent;
}

:deep(.side-menu.el-menu--collapse) {
  width: 100%;
}

:deep(.side-menu .el-menu-item) {
  height: 52px;
  margin-bottom: 8px;
  border-radius: 16px;
  color: #44506c;
  font-weight: 700;
}

:deep(.side-menu .el-menu-item:hover) {
  background: linear-gradient(135deg, #f5f8ff 0%, #f6f3ff 100%);
}

:deep(.side-menu .el-menu-item.is-active) {
  background: linear-gradient(135deg, #eef5ff 0%, #f2efff 100%);
  color: #3d63dd;
}

.student-shell.sidebar-collapsed :deep(.side-menu .el-menu-item) {
  padding: 0 !important;
  justify-content: center;
}

.student-shell.sidebar-collapsed :deep(.side-menu .el-menu-item .el-icon) {
  margin-right: 0 !important;
}

.sidebar-foot {
  margin-top: auto;
}

.foot-card {
  padding: 18px;
  border-radius: 22px;
  background: #fff;
  border: 1px solid #edf2fb;
  box-shadow: 0 10px 25px rgba(31, 44, 77, 0.06);
}

.foot-emoji {
  font-size: 28px;
}

.foot-title {
  margin-top: 10px;
  font-size: 16px;
  font-weight: 800;
  color: #22304f;
}

.foot-text {
  margin-top: 8px;
  color: #7d889c;
  line-height: 1.75;
  font-size: 13px;
}

.foot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.foot-tags span {
  padding: 6px 10px;
  border-radius: 999px;
  background: #f4f7ff;
  color: #4f6fdc;
  font-size: 12px;
  font-weight: 700;
}

.main-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 86px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border-bottom: 1px solid rgba(227,233,244,0.9);
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(16px);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.collapse-btn {
  flex-shrink: 0;
  border: 1px solid #dbe6f6;
  background: #fff;
  box-shadow: 0 6px 18px rgba(31, 44, 77, 0.08);
}

.page-title {
  font-size: 22px;
  font-weight: 800;
  color: #1f2c4d;
}

.page-subtitle {
  margin-top: 6px;
  color: #7a8395;
  font-size: 13px;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 14px;
}

.welcome-chip {
  padding: 9px 14px;
  border-radius: 999px;
  background: linear-gradient(135deg, #eef5ff 0%, #f5f1ff 100%);
  color: #4160d8;
  font-weight: 700;
  white-space: nowrap;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px 8px 10px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid #edf1f7;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(31, 44, 77, 0.06);
}

.user-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f8cff 0%, #6f67ff 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
}

.user-name {
  color: #273352;
  font-weight: 700;
}

.content-area {
  flex: 1;
  min-width: 0;
  padding: 24px;
}

.drawer-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.drawer-tip {
  color: #7a8395;
  font-size: 13px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-card {
  border-radius: 18px;
}

.notice-title {
  font-size: 16px;
  font-weight: 800;
  color: #22304f;
}

.notice-time {
  margin-top: 6px;
  font-size: 12px;
  color: #8a94a7;
}

.notice-content {
  margin-top: 12px;
  color: #44506c;
  line-height: 1.8;
}

.notice-actions {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 900px) {
  .topbar {
    height: auto;
    padding: 18px;
    flex-direction: column;
    align-items: stretch;
  }

  .top-actions {
    justify-content: space-between;
  }

  .page-title {
    font-size: 18px;
  }

  .page-subtitle {
    font-size: 12px;
  }

  .content-area {
    padding: 16px;
  }
}
</style>