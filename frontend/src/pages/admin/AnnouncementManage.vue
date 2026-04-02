<template>
  <div class="admin-page">
    <section class="hero hero-orange">
      <div>
        <div class="eyebrow">📣 公告中心</div>
        <h2>用富文本快速发布系统公告</h2>
        <p>支持编辑标题和富文本内容，发布后学生端会在顶部用户名菜单里的公告入口查看。</p>
      </div>
      <div class="hero-badge">{{ list.length }} 条公告</div>
    </section>

    <div class="grid-two">
      <el-card class="panel-card" shadow="hover">
        <template #header><div class="panel-title">✏️ 发布系统公告</div></template>
        <el-form :model="form" label-width="70px">
          <el-form-item label="标题"><el-input v-model="form.title" placeholder="如：2025年12月六级真题已上线" /></el-form-item>
          <el-form-item label="内容">
            <div class="editor-wrap">
              <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" />
              <Editor style="height: 280px; overflow-y: hidden;" v-model="form.contentHtml" :defaultConfig="editorConfig" @onCreated="handleCreated" />
            </div>
          </el-form-item>
          <el-form-item><el-button type="primary" round @click="publish">发布</el-button></el-form-item>
        </el-form>
      </el-card>

      <el-card class="panel-card" shadow="hover">
        <template #header><div class="panel-title">🗂️ 公告列表</div></template>
        <el-table :data="list" style="width:100%;"><el-table-column prop="id" label="ID" width="80" /><el-table-column prop="title" label="标题" min-width="220" /><el-table-column prop="status" label="状态" width="120" /></el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const editorRef = ref()
const toolbarConfig = {}
const editorConfig = { placeholder: '请输入公告内容...' }
const form = reactive({ title: '系统维护通知', contentHtml: '<p>示例公告内容...</p>', status: 'PUBLISHED' })
const list = ref([])
function handleCreated(editor) { editorRef.value = editor }
async function load() { list.value = (await http.get('/api/admin/announcements')).data }
async function publish() { try { await http.post('/api/admin/announcements', form); ElMessage.success('发布成功'); await load() } catch (e) { ElMessage.error(e.message) } }
onMounted(load)
onBeforeUnmount(() => { const editor = editorRef.value; if (editor) editor.destroy() })
</script>

<style scoped>
.admin-page { display:flex; flex-direction:column; gap:16px; }
.hero { display:flex; justify-content:space-between; align-items:center; gap:16px; padding:26px 28px; border-radius:24px; color:#fff; }
.hero-orange { background: linear-gradient(135deg, #f59e0b, #f97316 58%, #ef4444); box-shadow: 0 16px 36px rgba(249,115,22,0.18); }
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.hero h2 { margin:0 0 10px; font-size:28px; line-height:1.3; }
.hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.9); }
.hero-badge { padding: 16px 20px; border-radius: 20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; }
.grid-two { display:grid; grid-template-columns: 1fr 0.95fr; gap:16px; }
.panel-card { border-radius: 24px; border:1px solid #eef2f8; }
.panel-title { font-size:20px; font-weight:800; color:#1f2c4d; }
.editor-wrap { border: 1px solid #e5eaf3; border-radius: 16px; overflow: hidden; }
@media (max-width: 1200px) { .grid-two { grid-template-columns: 1fr; } }
</style>
