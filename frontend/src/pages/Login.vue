<template>
  <div class="auth-shell login-shell">
    <div class="auth-backdrop"></div>
    <div class="floating floating-a">📘</div>
    <div class="floating floating-b">🎧</div>
    <div class="floating floating-c">✨</div>

    <div class="auth-wrapper">
      <section class="hero-panel">
        <div class="hero-badge">🔥 智能题库 / 模块练习 / 全真模考</div>
        <h1>大学英语四六级<br />在线试题库系统</h1>
        <p>
          从专项练习到整卷模考，从错题复盘到学情分析，围绕 CET4 / CET6 的完整学习闭环都放在这里。
        </p>

        <div class="hero-grid">
          <div class="hero-card">
            <div class="hero-icon">✍️</div>
            <div>
              <div class="hero-title">专项模块练习</div>
              <div class="hero-desc">写作、听力、阅读、翻译分开练，支持按套卷进入。</div>
            </div>
          </div>
          <div class="hero-card">
            <div class="hero-icon">⏱️</div>
            <div>
              <div class="hero-title">全真模拟</div>
              <div class="hero-desc">独立页面计时作答，更接近真实考试流程。</div>
            </div>
          </div>
          <div class="hero-card">
            <div class="hero-icon">📈</div>
            <div>
              <div class="hero-title">学情追踪</div>
              <div class="hero-desc">错题复盘、成绩变化、模块表现一目了然。</div>
            </div>
          </div>
        </div>

        <div class="hero-footer">
          <span>🎯 更清晰的做题路径</span>
          <span>🌈 更顺手的后台体验</span>
          <span>🪄 更统一的页面风格</span>
        </div>
      </section>

      <section class="form-panel">
        <div class="panel-top">
          <div>
            <div class="panel-kicker">WELCOME BACK</div>
            <h2>欢迎登录 👋</h2>
            <p>输入账号密码后进入系统，学生和管理员共用同一登录入口。</p>
          </div>
          <div class="panel-avatar">🎓</div>
        </div>

        <el-form :model="form" label-position="top" class="auth-form" @keyup.enter="doLogin">
          <el-form-item label="学号 / 账号">
            <el-input v-model="form.username" size="large" placeholder="学生：学号；管理员：admin" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入登录密码" />
          </el-form-item>

          <div class="quick-tips">
            <span>🧪 演示账号：admin / 123456</span>
            <span>👨‍🎓 学生默认：student / 123456</span>
          </div>

          <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="doLogin">
            登录系统
          </el-button>

          <div class="form-bottom">
            <span>还没有账号？</span>
            <el-link type="primary" @click="router.push('/register')">去注册学生账号</el-link>
          </div>
        </el-form>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)

const form = reactive({ username: 'admin', password: '123456' })

async function doLogin() {
  loading.value = true
  try {
    const res = await http.post('/api/auth/login', form)
    auth.setLogin(res.data)
    ElMessage.success('登录成功')
    if (auth.role === 'ADMIN') router.push('/admin/banks')
    else router.push('/student/home')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-shell {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef4ff 0%, #f5f3ff 46%, #fff1f7 100%);
}
.auth-backdrop {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 12% 18%, rgba(79, 140, 255, 0.22), transparent 18%),
    radial-gradient(circle at 85% 16%, rgba(139, 92, 246, 0.18), transparent 20%),
    radial-gradient(circle at 70% 76%, rgba(236, 72, 153, 0.14), transparent 18%);
}
.auth-wrapper {
  width: min(1180px, calc(100% - 40px));
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  gap: 24px;
  position: relative;
  z-index: 1;
}
.hero-panel,
.form-panel {
  border-radius: 32px;
  position: relative;
}
.hero-panel {
  padding: 34px;
  color: #fff;
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 52%, #8b5cf6 100%);
  box-shadow: 0 24px 48px rgba(80, 89, 196, 0.28);
}
.hero-badge {
  display: inline-flex;
  padding: 9px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(12px);
  font-weight: 700;
  font-size: 13px;
}
.hero-panel h1 {
  margin: 18px 0 14px;
  font-size: 44px;
  line-height: 1.18;
}
.hero-panel p {
  margin: 0;
  max-width: 90%;
  font-size: 15px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.9);
}
.hero-grid {
  margin-top: 28px;
  display: grid;
  gap: 14px;
}
.hero-card {
  display: flex;
  gap: 14px;
  padding: 16px 18px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.14);
  backdrop-filter: blur(10px);
}
.hero-icon {
  width: 46px;
  height: 46px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.18);
  font-size: 24px;
  flex-shrink: 0;
}
.hero-title { font-size: 16px; font-weight: 800; }
.hero-desc { margin-top: 4px; line-height: 1.7; color: rgba(255,255,255,0.9); font-size: 13px; }
.hero-footer {
  margin-top: 26px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.hero-footer span {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255,255,255,0.12);
  font-size: 12px;
  font-weight: 700;
}
.form-panel {
  background: rgba(255, 255, 255, 0.84);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(255,255,255,0.9);
  box-shadow: 0 20px 40px rgba(31, 44, 77, 0.12);
  padding: 28px;
}
.panel-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 18px;
}
.panel-kicker {
  font-size: 12px;
  letter-spacing: 1px;
  color: #7e88a2;
  font-weight: 800;
}
.panel-top h2 {
  margin: 8px 0 8px;
  font-size: 30px;
  color: #1f2c4d;
}
.panel-top p {
  margin: 0;
  color: #75809a;
  line-height: 1.8;
}
.panel-avatar {
  width: 58px;
  height: 58px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  background: linear-gradient(135deg, #eff5ff, #f5f2ff);
}
.auth-form :deep(.el-form-item__label) {
  color: #34415f;
  font-weight: 700;
}
.auth-form :deep(.el-input__wrapper) {
  border-radius: 16px;
  min-height: 48px;
  box-shadow: 0 0 0 1px #e7ebf5 inset;
}
.quick-tips {
  margin-bottom: 18px;
  display: grid;
  gap: 8px;
  color: #75809a;
  font-size: 13px;
}
.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 16px;
  font-weight: 800;
  box-shadow: 0 12px 24px rgba(79, 140, 255, 0.22);
}
.form-bottom {
  margin-top: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #7b8395;
}
.floating {
  position: absolute;
  z-index: 0;
  opacity: 0.7;
  font-size: 34px;
  animation: floatY 6s ease-in-out infinite;
}
.floating-a { top: 10%; left: 8%; }
.floating-b { bottom: 11%; left: 45%; animation-delay: 1s; }
.floating-c { top: 12%; right: 10%; animation-delay: 2s; }
@keyframes floatY {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}
@media (max-width: 980px) {
  .auth-wrapper { grid-template-columns: 1fr; }
  .hero-panel h1 { font-size: 34px; }
}
</style>
