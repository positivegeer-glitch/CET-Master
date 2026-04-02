<template>
  <div class="stats-page">
    <section class="stats-hero">
      <div>
        <div class="eyebrow">📈 学情分析中心</div>
        <h2>用趋势与能力画像，看清自己的提分方向</h2>
        <p>这里会把最近成绩走向和听力、阅读、写作、翻译四维能力集中展示，方便你判断下一步练习重点。</p>
      </div>
      <div class="hero-tag">成长中 ✨</div>
    </section>

    <div class="stats-grid">
      <el-card class="stats-card" shadow="hover">
        <div class="card-title">📊 分数走向（最近 10 次）</div>
        <div ref="lineRef" style="height: 340px;"></div>
      </el-card>

      <el-card class="stats-card" shadow="hover">
        <div class="card-title">🧭 四维能力雷达图</div>
        <div ref="radarRef" style="height: 340px;"></div>
        <div class="card-tip">点击左侧折线图数据点可查看该次考试各维度得分。各维度满分：写作 106.5、听力 248.5、阅读 248.5、翻译 106.5。</div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import * as echarts from 'echarts'

const lineRef = ref(null)
const radarRef = ref(null)

let lineChart = null
let radarChart = null
let trendPoints = []          // 缓存趋势数据，用于点击时查找 attemptId
let selectedIndex = ref(-1)   // 当前选中的数据点索引

async function load() {
  try {
    const trend = (await http.get('/api/student/stats/trend', { params: { limit: 10 } })).data
    trendPoints = trend || []
    renderLine(trendPoints)

    // 默认加载最近一次考试的雷达数据（趋势数据按时间正序，最后一个是最新）
    if (trendPoints.length > 0) {
      const latestIdx = trendPoints.length - 1
      await selectAttempt(latestIdx)
    } else {
      // 无考试数据时加载平均雷达图
      const radar = (await http.get('/api/student/stats/radar', { params: { n: 5 } })).data
      renderRadar(radar, '能力画像（平均）')
    }
  } catch (e) {
    ElMessage.error(e.message)
  }
}

/** 选中某个数据点，加载该次考试的雷达数据 */
async function selectAttempt(dataIndex) {
  const point = trendPoints[dataIndex]
  if (!point || !point.attemptId) return

  selectedIndex.value = dataIndex
  highlightPoint(dataIndex)

  try {
    const radar = (await http.get('/api/student/stats/radar-by-attempt', { params: { attemptId: point.attemptId } })).data
    renderRadar(radar, `${point.date} 考试`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

/** 高亮折线图上被选中的数据点 */
function highlightPoint(dataIndex) {
  if (!lineChart) return
  lineChart.dispatchAction({ type: 'downplay', seriesIndex: 0 })
  lineChart.dispatchAction({ type: 'highlight', seriesIndex: 0, dataIndex })
  lineChart.dispatchAction({ type: 'showTip', seriesIndex: 0, dataIndex })
}

function renderLine(points) {
  if (!lineChart) {
    lineChart = echarts.init(lineRef.value)
    // 点击数据点时加载该次考试的雷达
    lineChart.on('click', 'series', (params) => {
      selectAttempt(params.dataIndex)
    })
  }
  const x = points.map(p => p.date)
  const y = points.map(p => Number(p.totalScore || 0))
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 36, right: 16, top: 24, bottom: 28 },
    xAxis: { type: 'category', data: x, boundaryGap: false },
    yAxis: { type: 'value', min: 0, max: 710 },
    series: [{
      type: 'line', smooth: true, areaStyle: {}, data: y,
      emphasis: { itemStyle: { borderWidth: 3, borderColor: '#fff', shadowBlur: 10, shadowColor: 'rgba(37,99,235,0.5)' } },
      symbolSize: 8
    }]
  })
}

function renderRadar(r, label) {
  if (!radarChart) radarChart = echarts.init(radarRef.value)
  radarChart.setOption({
    tooltip: {
      formatter(params) {
        const d = params.data || {}
        const v = d.value || []
        const maxArr = [248.5, 248.5, 106.5, 106.5]
        const labels = ['听力', '阅读', '写作', '翻译']
        let html = `<b>${d.name || ''}</b><br/>`
        labels.forEach((lab, i) => {
          html += `${lab}：${(v[i] || 0).toFixed(1)} / ${maxArr[i]}<br/>`
        })
        return html
      }
    },
    radar: {
      indicator: [
        { name: '听力 (满分248.5)', max: 248.5 },
        { name: '阅读 (满分248.5)', max: 248.5 },
        { name: '写作 (满分106.5)', max: 106.5 },
        { name: '翻译 (满分106.5)', max: 106.5 }
      ]
    },
    series: [{
      type: 'radar',
      data: [{ value: [r.listening || 0, r.reading || 0, r.writing || 0, r.translation || 0], name: label || '能力画像' }]
    }]
  })
}

onMounted(load)
</script>

<style scoped>
.stats-page { display:flex; flex-direction:column; gap:18px; }
.stats-hero {
  display:flex; justify-content:space-between; align-items:center; gap:16px; padding:28px; border-radius:24px;
  background: linear-gradient(135deg, #22c55e, #0ea5e9 60%, #2563eb); color:#fff; box-shadow:0 16px 36px rgba(14, 165, 233, 0.2);
}
.eyebrow { font-size:14px; font-weight:700; margin-bottom:10px; }
.stats-hero h2 { margin:0 0 10px; font-size:30px; line-height:1.3; }
.stats-hero p { margin:0; max-width:820px; line-height:1.8; color: rgba(255,255,255,0.92); }
.hero-tag { padding:18px 22px; border-radius:20px; background: rgba(255,255,255,0.14); backdrop-filter: blur(10px); font-weight:800; white-space:nowrap; }
.stats-grid { display:grid; grid-template-columns: 1fr 1fr; gap:16px; }
.stats-card { border-radius: 24px; border:1px solid #eef2f8; }
.card-title { font-size:22px; font-weight:800; color:#1f2c4d; margin-bottom: 10px; }
.card-tip { margin-top: 6px; color:#7a8395; line-height:1.8; }
@media (max-width: 1200px) {
  .stats-hero { flex-direction:column; align-items:flex-start; }
  .stats-grid { grid-template-columns: 1fr; }
}
</style>
