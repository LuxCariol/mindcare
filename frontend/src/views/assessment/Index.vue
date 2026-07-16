<template>
  <div class="assessment-page">
    <div class="page-header">
      <h2 class="page-title">心理测评</h2>
    </div>

    <div class="assessment-grid">
      <div v-for="item in assessments" :key="item.id" class="assessment-card card" @click="startAssessment(item)">
        <div class="card-icon" :style="{ background: cardColors[item.type] + '15' }">
          <el-icon :size="32" :color="cardColors[item.type]"><List /></el-icon>
        </div>
        <h3>{{ item.name }}</h3>
        <p>{{ item.type === 'SDS' ? '评估近一周的抑郁症状' : item.type === 'SAS' ? '评估近一周的焦虑症状' : '' }}</p>
        <el-button text style="color: #6C63FF;">开始测评 →</el-button>
      </div>
    </div>

    <div class="card" style="margin-top: 20px;">
      <h3 style="margin-bottom: 16px;">历史记录</h3>
      <el-table :data="records" v-if="records.length > 0" stripe style="width:100%">
        <el-table-column prop="assessmentType" label="量表" width="120">
          <template #default="{ row }">
            <el-tag>{{ row.assessmentType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rawScore" label="原始分" width="80" />
        <el-table-column prop="standardScore" label="标准分" width="80" />
        <el-table-column prop="level" label="等级" width="100">
          <template #default="{ row }">
            <el-tag :type="levelType(row.level)">{{ levelLabel(row.level) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="测评时间">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button text size="small" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无测评记录" />
    </div>

    <!-- 测评问卷对话框 -->
    <el-dialog v-model="showQuiz" :title="currentAssessment?.name" width="700px" :close-on-click-modal="false" @close="resetQuiz">
      <div v-if="currentStep < questions.length" class="quiz-step">
        <div class="step-info">第 {{ currentStep + 1 }} / {{ questions.length }} 题</div>
        <div class="question-text">{{ questions[currentStep]?.text }}</div>
        <div class="options">
          <el-radio-group v-model="answers[currentStep]" class="option-group">
            <el-radio v-for="(opt, idx) in questions[currentStep]?.options" :key="idx" :value="opt.score" class="option-item">
              {{ opt.label }}
            </el-radio>
          </el-radio-group>
        </div>
      </div>

      <!-- 结果 -->
      <div v-else class="quiz-result">
        <div class="result-score">
          <div class="score-circle">
            <span class="score-value">{{ record?.standardScore }}</span>
          </div>
          <div class="score-label">
            <el-tag :type="levelType(record?.level)" size="large">
              {{ levelLabel(record?.level) }}
            </el-tag>
          </div>
        </div>
        <div class="result-interpretation">{{ record?.interpretation }}</div>
        <div class="result-actions">
          <el-button @click="router.push('/chat')">咨询AI助手</el-button>
          <el-button @click="router.push('/counselor')" type="primary">预约咨询师</el-button>
        </div>
      </div>

      <template #footer v-if="currentStep < questions.length">
        <el-button @click="prevStep" :disabled="currentStep === 0">上一题</el-button>
        <el-button type="primary" @click="nextStep">
          {{ currentStep === questions.length - 1 ? '提交' : '下一题' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="showDetail" title="测评详情" width="500px">
      <div v-if="detailData">
        <div class="detail-score">
          <span>量表：{{ detailData.assessmentName }}</span>
          <span>原始分：{{ detailData.record.rawScore }}</span>
          <span>标准分：{{ detailData.record.standardScore }}</span>
          <el-tag :type="levelType(detailData.record.level)">{{ levelLabel(detailData.record.level) }}</el-tag>
        </div>
        <div class="detail-interpretation">{{ detailData.record.interpretation }}</div>
        <div class="detail-time">测评时间：{{ formatDate(detailData.record.createTime) }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { assessmentApi } from '@/api'

const router = useRouter()

const cardColors = { SDS: '#6C63FF', SAS: '#E6A23C', SCL90: '#67C23A' }

const assessments = ref([])
const records = ref([])
const showQuiz = ref(false)
const showDetail = ref(false)
const currentAssessment = ref(null)
const questions = ref([])
const currentStep = ref(0)
const answers = ref([])
const record = ref(null)
const detailData = ref(null)

const loadData = async () => {
  const [assessRes, recordRes] = await Promise.all([
    assessmentApi.getList(),
    assessmentApi.getRecords().catch(() => ({ data: [] }))
  ])
  assessments.value = assessRes.data || []
  records.value = recordRes.data || []
}

const startAssessment = (assessment) => {
  currentAssessment.value = assessment
  questions.value = JSON.parse(assessment.questions || '[]')
  currentStep.value = 0
  answers.value = []
  record.value = null
  showQuiz.value = true
}

const nextStep = async () => {
  if (answers.value[currentStep.value] === undefined) {
    ElMessage.warning('请选择一个选项')
    return
  }
  if (currentStep.value < questions.value.length - 1) {
    currentStep.value++
  } else {
    // 提交
    try {
      const res = await assessmentApi.submit({
        assessmentId: currentAssessment.value.id,
        answers: answers.value
      })
      record.value = res.data
      currentStep.value++
      loadData()
    } catch (e) {
      // 已处理
    }
  }
}

const prevStep = () => {
  if (currentStep.value > 0) currentStep.value--
}

const resetQuiz = () => {
  currentStep.value = 0
  answers.value = []
  record.value = null
}

const viewDetail = async (r) => {
  const res = await assessmentApi.getRecordDetail(r.id)
  detailData.value = res.data
  showDetail.value = true
}

const levelType = (level) => {
  return { normal: 'success', mild: 'warning', moderate: 'warning', severe: 'danger' }[level] || 'info'
}
const levelLabel = (level) => {
  return { normal: '正常', mild: '轻度', moderate: '中度', severe: '重度' }[level] || '未知'
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(loadData)
</script>

<script>
import { ElMessage } from 'element-plus'
</script>

<style lang="scss" scoped>
.assessment-page { max-width: 1000px; margin: 0 auto; }
.assessment-grid {
  display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px;
}
.assessment-card {
  cursor: pointer; text-align: center; padding: 32px;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
  .card-icon { width: 64px; height: 64px; border-radius: 16px; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px; }
  h3 { font-size: 18px; margin-bottom: 8px; }
  p { font-size: 13px; color: #909399; margin-bottom: 12px; }
}
.quiz-step {
  .step-info { font-size: 13px; color: #909399; margin-bottom: 20px; }
  .question-text { font-size: 18px; font-weight: 500; margin-bottom: 24px; }
  .option-group { display: flex; flex-direction: column; gap: 12px; }
  .option-item {
    padding: 12px 16px; border: 1px solid #DCDFE6; border-radius: 8px;
    width: 100%; margin-right: 0;
    &:has(.is-checked) { border-color: #6C63FF; background: #f4f0ff; }
  }
}
.quiz-result {
  text-align: center;
  .result-score { margin: 32px 0; }
  .score-circle {
    width: 100px; height: 100px; border-radius: 50%;
    background: linear-gradient(135deg, #6C63FF, #8B85FF);
    display: flex; align-items: center; justify-content: center;
    margin: 0 auto 16px;
    .score-value { font-size: 36px; color: #fff; font-weight: 700; }
  }
  .result-interpretation { text-align: left; font-size: 14px; color: #606266; line-height: 1.8; margin: 20px 0; }
  .result-actions { display: flex; gap: 12px; justify-content: center; }
}
.detail-score {
  display: flex; flex-direction: column; gap: 8px; margin-bottom: 16px;
}
.detail-interpretation { font-size: 14px; color: #606266; line-height: 1.8; margin-bottom: 16px; }
.detail-time { font-size: 12px; color: #909399; }
</style>
