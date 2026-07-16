<template>
  <div class="assessment-detail-page">
    <div class="page-title">测评详情</div>
    <div v-if="detailData" class="card">
      <div class="detail-header">
        <h3>{{ detailData.assessmentName }}</h3>
        <el-tag :type="levelType(detailData.record.level)" size="large">
          {{ levelLabel(detailData.record.level) }}
        </el-tag>
      </div>
      <div class="score-section">
        <div class="score-item">
          <span class="score-label">原始分</span>
          <span class="score-value">{{ detailData.record.rawScore }}</span>
        </div>
        <div class="score-item">
          <span class="score-label">标准分</span>
          <span class="score-value primary">{{ detailData.record.standardScore }}</span>
        </div>
      </div>
      <div class="interpretation">
        <h4>测评解读</h4>
        <p>{{ detailData.record.interpretation }}</p>
      </div>
      <div class="detail-actions">
        <el-button @click="router.push('/assessment')">返回列表</el-button>
        <el-button type="primary" @click="router.push('/chat')">咨询AI助手</el-button>
      </div>
    </div>
    <el-empty v-else description="加载中..." />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { assessmentApi } from '@/api'

const route = useRoute()
const router = useRouter()
const detailData = ref(null)

const levelType = (level) => ({ normal: 'success', mild: 'warning', moderate: 'warning', severe: 'danger' }[level] || 'info')
const levelLabel = (level) => ({ normal: '正常', mild: '轻度', moderate: '中度', severe: '重度' }[level] || '未知')

onMounted(async () => {
  const id = route.params.id
  const res = await assessmentApi.getRecordDetail(id)
  detailData.value = res.data
})
</script>

<style lang="scss" scoped>
.assessment-detail-page { max-width: 700px; margin: 0 auto; }
.detail-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
  h3 { font-size: 20px; }
}
.score-section {
  display: flex; gap: 24px; margin-bottom: 24px;
  .score-item {
    display: flex; flex-direction: column; align-items: center; padding: 20px 40px;
    background: #f5f7fa; border-radius: 12px;
    .score-label { font-size: 13px; color: #909399; margin-bottom: 8px; }
    .score-value { font-size: 32px; font-weight: 700; color: #303133; &.primary { color: #6C63FF; } }
  }
}
.interpretation {
  margin-bottom: 24px;
  h4 { font-size: 16px; margin-bottom: 12px; }
  p { font-size: 14px; color: #606266; line-height: 1.8; }
}
.detail-actions { display: flex; gap: 12px; }
</style>
