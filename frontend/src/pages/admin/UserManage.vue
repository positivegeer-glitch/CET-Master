<template>
  <div class="admin-page">
    <section class="hero hero-rose">
      <div>
        <div class="eyebrow">👥 用户管理</div>
        <h2>统一维护学生账号，快速重置密码与清理无效数据</h2>
        <p>支持按学号和昵称搜索，重置密码会设置为 123456，删除会同步清理作答、错题、笔记与公告已读记录。</p>
      </div>
      <div class="hero-badge">{{ filtered.length }} 位学生</div>
    </section>

    <el-card class="panel-card" shadow="hover">
      <template #header>
        <div class="header-row">
          <div class="panel-title">🧑‍🎓 学生列表</div>
          <div style="display:flex; gap:10px;">
            <el-input v-model="keyword" placeholder="按学号/昵称搜索" style="width: 260px;" clearable />
            <el-button round @click="load">刷新</el-button>
          </div>
        </div>
      </template>
      <el-table :data="filtered" style="width:100%;" row-key="id">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="学号" width="160" />
        <el-table-column prop="nickname" label="昵称" min-width="180" />
        <el-table-column prop="createdAt" label="注册时间" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button size="small" round @click="resetPwd(row)">重置密码</el-button>
            <el-button size="small" type="danger" round @click="delUser(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="panel-tip">说明：重置密码将学生密码设置为 <b>123456</b>。</div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../../api/http'

const list = ref([])
const keyword = ref('')
const filtered = computed(() => {
  const k = keyword.value.trim()
  if (!k) return list.value
  return list.value.filter(u => (u.username || '').includes(k) || (u.nickname || '').includes(k))
})
async function load() { try { list.value = (await http.get('/api/admin/users')).data } catch (e) { ElMessage.error(e.message) } }
async function resetPwd(row) { try { await ElMessageBox.confirm(`确认将学号 ${row.username} 的密码重置为 123456？`, '提示', { type: 'warning' }); await http.post(`/api/admin/users/${row.id}/reset-password`); ElMessage.success('已重置') } catch (e) { if (e !== 'cancel') ElMessage.error(e.message || String(e)) } }
async function delUser(row) { try { await ElMessageBox.confirm(`确认删除学号 ${row.username}？该学生的作答与错题等数据也会被清理。`, '危险操作', { type: 'warning' }); await http.delete(`/api/admin/users/${row.id}`); ElMessage.success('已删除'); await load() } catch (e) { if (e !== 'cancel') ElMessage.error(e.message || String(e)) } }
onMounted(load)
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-rose { background: linear-gradient(135deg, #ec4899, #f43f5e 58%, #f97316); box-shadow: 0 16px 36px rgba(244,63,94,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-badge { padding: 16px 20px; border-radius: 20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
.header-row { display:flex; align-items:center; justify-content:space-between; gap:14px; }
.panel-tip { margin-top: 12px; color:#7a8395; line-height:1.8; font-size:13px; }
</style>
