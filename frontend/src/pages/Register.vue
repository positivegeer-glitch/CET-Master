<template>
  <div class="auth-shell register-shell">
    <div class="auth-backdrop"></div>
    <div class="floating floating-a">📝</div>
    <div class="floating floating-b">📚</div>
    <div class="floating floating-c">🌟</div>

    <div class="auth-wrapper register-wrapper">
      <section class="form-panel register-panel">
        <div class="panel-top">
          <div>
            <div class="panel-kicker">CREATE ACCOUNT</div>
            <h2>学生注册 🎉</h2>
            <p>注册后即可进入专项练习、全真模拟、错题复盘和个人学习空间。</p>
          </div>
          <div class="panel-avatar">🪄</div>
        </div>

        <el-form :model="form" label-position="top" class="auth-form" @keyup.enter="doRegister">
          <el-form-item label="学号">
            <el-input v-model="form.username" size="large" placeholder="请输入学号（不可重复）" />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" size="large" placeholder="例如：张三 / 英语冲刺中" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" size="large" type="password" show-password placeholder="请设置登录密码" />
          </el-form-item>

          <div class="quick-tips register-tips">
            <span>✅ 注册成功后会自动登录</span>
            <span>🔐 建议设置自己容易记住的密码</span>
            <span>📌 后续可以在个人中心修改昵称</span>
          </div>

          <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="doRegister">
            注册并进入系统
          </el-button>

          <div class="form-bottom">
            <span>已经有账号了？</span>
            <el-link type="primary" @click="router.push('/login')">返回登录</el-link>
          </div>
        </el-form>
      </section>

      <section class="hero-panel register-hero">
        <div class="hero-badge">🎯 CET 学习旅程从这里开始</div>
        <h1>建立你的<br />专属备考空间</h1>
        <p>
          注册之后，你就可以用自己的账号保存做题记录、个人笔记、错题收录和学习分析，整个备考过程都会被系统持续记录。
        </p>

        <div class="register-feature-grid">
          <div class="register-mini-card">
            <div class="mini-emoji">📒</div>
            <div>
              <div class="mini-title">个人笔记</div>
              <div class="mini-desc">每道题都能记录自己的总结和技巧。</div>
            </div>
          </div>
          <div class="register-mini-card">
            <div class="mini-emoji">🧠</div>
            <div>
              <div class="mini-title">错题复盘</div>
              <div class="mini-desc">自动沉淀薄弱点，复习时更有方向。</div>
            </div>
          </div>
          <div class="register-mini-card">
            <div class="mini-emoji">📊</div>
            <div>
              <div class="mini-title">成长曲线</div>
              <div class="mini-desc">模块练习与模考表现都会形成学习轨迹。</div>
            </div>
          </div>
        </div>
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

const form = reactive({
  username: '',
  nickname: '',
  password: ''
})

async function doRegister() {
  if (!form.username || !form.nickname || !form.password) {
    ElMessage.warning('请填写完整信息')
    return
  }
  loading.value = true
  try {
    const res = await http.post('/api/auth/register', form)
    auth.setLogin(res.data)
    ElMessage.success('注册成功')
    router.push('/student/home')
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
  background: linear-gradient(135deg, #eef4ff 0%, #f4f1ff 48%, #fff2f7 100%);
}
.auth-backdrop {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 14% 18%, rgba(79, 140, 255, 0.2), transparent 18%),
    radial-gradient(circle at 84% 12%, rgba(99, 102, 241, 0.16), transparent 20%),
    radial-gradient(circle at 76% 78%, rgba(236, 72, 153, 0.12), transparent 16%);
}
.auth-wrapper {
  width: min(1180px, calc(100% - 40px));
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  gap: 24px;
  position: relative;
  z-index: 1;
}
.form-panel,
.hero-panel {
  border-radius: 32px;
}
.form-panel {
  background: rgba(255,255,255,0.84);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(255,255,255,0.92);
  box-shadow: 0 20px 40px rgba(31, 44, 77, 0.12);
  padding: 28px;
}
.hero-panel {
  padding: 34px;
  color: #fff;
  background: linear-gradient(135deg, #4f8cff 0%, #6f67ff 52%, #9b5cf6 100%);
  box-shadow: 0 24px 48px rgba(93, 92, 196, 0.28);
}
.panel-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 18px;
}
.panel-kicker { font-size: 12px; letter-spacing: 1px; color: #7e88a2; font-weight: 800; }
.panel-top h2 { margin: 8px 0 8px; font-size: 30px; color: #1f2c4d; }
.panel-top p { margin: 0; color: #75809a; line-height: 1.8; }
.panel-avatar {
  width: 58px; height: 58px; border-radius: 20px; display:flex; align-items:center; justify-content:center; font-size: 28px;
  background: linear-gradient(135deg, #eff5ff, #f5f2ff);
}
.auth-form :deep(.el-form-item__label) { color: #34415f; font-weight: 700; }
.auth-form :deep(.el-input__wrapper) { border-radius: 16px; min-height: 48px; box-shadow: 0 0 0 1px #e7ebf5 inset; }
.quick-tips { margin-bottom: 18px; display:grid; gap:8px; color:#75809a; font-size:13px; }
.submit-btn { width:100%; height:48px; border-radius:16px; font-weight:800; box-shadow: 0 12px 24px rgba(79, 140, 255, 0.22); }
.form-bottom { margin-top: 16px; display:flex; align-items:center; justify-content:center; gap:8px; color:#7b8395; }
.hero-badge {
  display:inline-flex; padding:9px 14px; border-radius:999px; background: rgba(255,255,255,0.16); backdrop-filter: blur(12px); font-size:13px; font-weight:700;
}
.hero-panel h1 { margin:18px 0 14px; font-size:44px; line-height:1.18; }
.hero-panel p { margin:0; font-size:15px; line-height:1.9; color: rgba(255,255,255,0.9); }
.register-feature-grid { margin-top: 28px; display:grid; gap: 14px; }
.register-mini-card {
  display:flex; gap:14px; padding:16px 18px; border-radius:22px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px);
}
.mini-emoji {
  width: 46px; height:46px; border-radius:16px; display:flex; align-items:center; justify-content:center; background: rgba(255,255,255,0.18); font-size:24px; flex-shrink:0;
}
.mini-title { font-size:16px; font-weight:800; }
.mini-desc { margin-top:4px; line-height:1.7; color: rgba(255,255,255,0.9); font-size:13px; }
.floating { position:absolute; z-index:0; opacity:0.7; font-size:34px; animation: floatY 6s ease-in-out infinite; }
.floating-a { top: 12%; left: 10%; }
.floating-b { bottom: 12%; left: 48%; animation-delay: 1s; }
.floating-c { top: 14%; right: 10%; animation-delay: 2s; }
@keyframes floatY { 0%,100% { transform: translateY(0px);} 50% { transform: translateY(-10px);} }
@media (max-width: 980px) {
  .auth-wrapper { grid-template-columns: 1fr; }
  .register-panel { order: 2; }
  .register-hero { order: 1; }
  .hero-panel h1 { font-size: 34px; }
}
</style>
