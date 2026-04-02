<template>
  <div class="profile-page">
    <section class="profile-hero">
      <div>
        <div class="eyebrow">🙋 个人中心</div>
        <h2>维护个人资料与账号安全，让学习体验更顺手</h2>
        <p>你可以在这里修改昵称、更新密码，顶部用户名悬停菜单也能随时进入这里和公告中心。</p>
      </div>
      <div class="profile-user-card">
        <div class="avatar">{{ (profile.nickname || profile.username || '同').slice(0,1) }}</div>
        <div>
          <div class="user-name">{{ profile.nickname || '未设置昵称' }}</div>
          <div class="user-id">学号：{{ profile.username || '--' }}</div>
        </div>
      </div>
    </section>

    <div class="profile-grid">
      <el-card class="profile-card" shadow="hover">
        <template #header><div class="card-title">👤 个人信息</div></template>
        <el-form label-width="90px" :model="profile">
          <el-form-item label="学号"><el-input v-model="profile.username" disabled /></el-form-item>
          <el-form-item label="昵称"><el-input v-model="nickname" placeholder="修改昵称" /></el-form-item>
          <el-form-item><el-button type="primary" round @click="saveNickname">保存昵称</el-button></el-form-item>
        </el-form>
      </el-card>

      <el-card class="profile-card" shadow="hover">
        <template #header><div class="card-title">🔐 修改密码</div></template>
        <el-form label-width="90px" :model="pwd">
          <el-form-item label="原密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
          <el-form-item><el-button type="primary" round @click="savePassword">修改密码</el-button></el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useAuthStore } from '../../stores/auth'

const auth = useAuthStore()

const profile = reactive({ id: 0, username: '', nickname: '' })
const nickname = ref('')
const pwd = reactive({ oldPassword: '', newPassword: '' })

async function load() {
  try {
    const res = await http.get('/api/student/profile')
    Object.assign(profile, res.data)
    nickname.value = res.data.nickname || ''
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function saveNickname() {
  try {
    await http.put('/api/student/profile/nickname', { nickname: nickname.value })
    auth.setNickname(nickname.value)
    ElMessage.success('已保存')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function savePassword() {
  try {
    await http.put('/api/student/profile/password', pwd)
    ElMessage.success('密码已修改，请重新登录')
    auth.logout()
    location.href = '/login'
  } catch (e) {
    ElMessage.error(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.profile-page { display:flex; flex-direction:column; gap:18px; }
.profile-hero {
  display:flex; justify-content:space-between; align-items:center; gap:16px; padding:28px; border-radius:24px;
  background: linear-gradient(135deg, #8b5cf6, #6366f1 55%, #3b82f6); color:#fff; box-shadow:0 16px 36px rgba(99, 102, 241, 0.2);
}
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.profile-hero h2 { margin:0 0 10px; font-size:30px; line-height:1.3; }
.profile-hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.92); }
.profile-user-card { display:flex; align-items:center; gap:14px; padding:18px 20px; border-radius:22px; background: rgba(255,255,255,0.15); backdrop-filter: blur(10px); }
.avatar { width:58px; height:58px; border-radius:50%; display:flex; align-items:center; justify-content:center; background: rgba(255,255,255,0.2); font-size:24px; font-weight:800; }
.user-name { font-size:20px; font-weight:800; }
.user-id { margin-top:4px; color: rgba(255,255,255,0.86); }
.profile-grid { display:grid; grid-template-columns: 1fr 1fr; gap:16px; }
.profile-card { border-radius:24px; border:1px solid #eef2f8; }
.card-title { font-size:22px; font-weight:800; color:#1f2c4d; }
@media (max-width: 1200px) {
  .profile-hero { flex-direction:column; align-items:flex-start; }
  .profile-grid { grid-template-columns: 1fr; }
}
</style>
