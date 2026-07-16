<template>
  <div class="dashboard-page">
    <div class="welcome-card card">
      <div class="welcome-text">
        <h2>你好，{{ userStore.nickname }} 👋</h2>
        <p>今天感觉怎么样？随时找我聊聊吧</p>
      </div>
      <div class="welcome-actions">
        <el-button type="primary" size="large" @click="router.push('/chat')" class="btn-gradient">
          <el-icon><ChatLineSquare /></el-icon> 开始咨询
        </el-button>
        <el-button size="large" @click="router.push('/diary')">
          <el-icon><EditPen /></el-icon> 记录心情
        </el-button>
        <el-button size="large" @click="router.push('/assessment')">
          <el-icon><List /></el-icon> 心理测评
        </el-button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-card card">
        <div class="stat-icon" style="background: #e8e5ff;">
          <el-icon :size="24" color="#6C63FF"><ChatLineSquare /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.totalMessages || 0 }}</span>
          <span class="stat-label">AI对话次数</span>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #e8ffe8;">
          <el-icon :size="24" color="#67C23A"><EditPen /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ diaryCount }}</span>
          <span class="stat-label">心情日记</span>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: #fff3e0;">
          <el-icon :size="24" color="#E6A23C"><List /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ assessmentCount }}</span>
          <span class="stat-label">测评记录</span>
        </div>
      </div>
    </div>

    <div class="content-grid">
      <div class="card">
        <div class="section-header">
          <h3>最新文章</h3>
          <el-button text @click="router.push('/article')">查看更多</el-button>
        </div>
        <div v-if="articles.length > 0" class="article-list">
          <div v-for="article in articles" :key="article.id" class="article-item">
            <h4>{{ article.title }}</h4>
            <p>{{ article.summary }}</p>
          </div>
        </div>
        <el-empty v-else description="暂无文章" />
      </div>
      <div class="card">
        <div class="section-header">
          <h3>心情分布</h3>
        </div>
        <v-chart v-if="moodChartData.length > 0" :option="moodChartOption" style="height: 200px" autoresize />
        <el-empty v-else description="暂无心情数据" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { chatApi, diaryApi, assessmentApi, articleApi } from '@/api'
import VChart from 'vue-echarts'
import 'echarts'

const router = useRouter()
const userStore = useUserStore()

const stats = ref({})
const diaryCount = ref(0)
const assessmentCount = ref(0)
const articles = ref([])
const moodStats = ref({})

const moodChartData = computed(() => Object.entries(moodStats.value))

const moodChartOption = computed(() => {
  const moodColors = {
    happy: '#67C23A',
    sad: '#409EFF',
    anxious: '#E6A23C',
    calm: '#6C63FF',
    angry: '#F56C6C',
    afraid: '#909399'
  }
  const moodLabels = {
    happy: '开心', sad: '悲伤', anxious: '焦虑', calm: '平静', angry: '生气', afraid: '恐惧'
  }
  return {
    tooltip: { trigger: 'item' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['50%', '50%'],
      data: moodChartData.value.map(([mood, count]) => ({
        name: moodLabels[mood] || mood,
        value: count,
        itemStyle: { color: moodColors[mood] || '#909399' }
      })),
      label: { show: true, formatter: '{b}: {c}' },
      emphasis: {
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' }
      }
    }]
  }
})

onMounted(async () => {
  try {
    const [statsRes, diaryRes, assessRes, articleRes] = await Promise.all([
      chatApi.getEmotionAnalysis().catch(() => ({ data: {} })),
      diaryApi.getList().catch(() => ({ data: [] })),
      assessmentApi.getRecords().catch(() => ({ data: [] })),
      articleApi.getList(1, 3).catch(() => ({ data: { records: [] } }))
    ])
    stats.value = statsRes.data || {}
    diaryCount.value = (diaryRes.data || []).length
    assessmentCount.value = (assessRes.data || []).length
    articles.value = articleRes.data?.records || []

    const statsRes2 = await diaryApi.getStats().catch(() => ({ data: {} }))
    moodStats.value = statsRes2.data || {}
  } catch (e) {
    console.error('加载数据失败', e)
  }
})
</script>

<style lang="scss" scoped>
.dashboard-page { max-width: 1200px; margin: 0 auto; }
.welcome-card {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #6C63FF, #8B85FF);
  color: #fff;
  .welcome-text h2 { font-size: 24px; margin-bottom: 8px; }
  .welcome-text p { opacity: 0.9; }
  .welcome-actions { display: flex; gap: 12px; }
}
:deep(.welcome-actions .el-button) {
  color: #fff; border-color: rgba(255,255,255,0.3);
  &:hover { background: rgba(255,255,255,0.15); }
}
.stats-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin: 20px 0;
}
.stat-card {
  display: flex; align-items: center; gap: 16px;
  .stat-icon {
    width: 48px; height: 48px; border-radius: 12px;
    display: flex; align-items: center; justify-content: center;
  }
  .stat-info { display: flex; flex-direction: column; }
  .stat-value { font-size: 24px; font-weight: 600; }
  .stat-label { font-size: 13px; color: #909399; margin-top: 2px; }
}
.content-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 20px;
}
.section-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
  h3 { font-size: 16px; font-weight: 600; }
}
.article-item {
  padding: 12px 0; border-bottom: 1px solid #f0f0f0;
  &:last-child { border-bottom: none; }
  h4 { font-size: 14px; font-weight: 500; margin-bottom: 4px; cursor: pointer; }
  h4:hover { color: #6C63FF; }
  p { font-size: 12px; color: #909399; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
}
</style>
