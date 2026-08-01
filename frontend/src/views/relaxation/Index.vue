<template>
  <div class="relaxation-page">
    <div class="page-header">
      <h2>放松训练</h2>
      <p class="page-desc">通过科学的放松练习，缓解压力，改善情绪状态</p>
    </div>

    <el-row :gutter="24">
      <el-col v-for="exercise in exerciseList" :key="exercise.id" :xs="24" :sm="12" :md="8" :lg="6" style="margin-bottom:24px">
        <el-card shadow="hover" class="exercise-card" @click="openExercise(exercise)">
          <div class="card-icon">
            <el-icon v-if="exercise.type === 'breathing'" :size="48" color="#6C63FF"><WindPower /></el-icon>
            <el-icon v-else-if="exercise.type === 'meditation'" :size="48" color="#409EFF"><Meditation /></el-icon>
            <el-icon v-else-if="exercise.type === 'muscle'" :size="48" color="#67C23A"><Aim /></el-icon>
            <el-icon v-else :size="48" color="#E6A23C"><MagicStick /></el-icon>
          </div>
          <h3 class="card-title">{{ exercise.title }}</h3>
          <p class="card-desc">{{ exercise.description }}</p>
          <div class="card-footer">
            <span class="duration">{{ formatDuration(exercise.duration) }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="exerciseList.length === 0 && !loading" description="暂无可用的放松练习" />

    <el-dialog v-model="exerciseDialogVisible" :title="exerciseState === 'complete' ? '练习完成' : exerciseData?.title" width="520px" :close-on-click-modal="false" :destroy-on-close="true">
      <!-- Start state -->
      <div v-if="exerciseState === 'start'" class="dialog-start">
        <div class="start-icon">
          <el-icon v-if="exerciseData?.type === 'breathing'" :size="64" color="#6C63FF"><WindPower /></el-icon>
          <el-icon v-else-if="exerciseData?.type === 'meditation'" :size="64" color="#409EFF"><Meditation /></el-icon>
          <el-icon v-else-if="exerciseData?.type === 'muscle'" :size="64" color="#67C23A"><Aim /></el-icon>
          <el-icon v-else :size="64" color="#E6A23C"><MagicStick /></el-icon>
        </div>
        <p class="start-desc">{{ exerciseData?.description }}</p>
        <div class="start-info">
          <span>时长：{{ formatDuration(exerciseData?.duration) }}</span>
        </div>
        <div class="mood-section">
          <label>当前心情（1-10）：</label>
          <el-slider v-model="beforeMood" :min="1" :max="10" :marks="{1:'很差',5:'一般',10:'很好'}" show-stops />
        </div>
        <el-button type="primary" size="large" class="start-btn" @click="startExercise" :loading="starting">
          开始练习
        </el-button>
      </div>

      <!-- In progress state -->
      <div v-if="exerciseState === 'in-progress'" class="dialog-progress">
        <div class="progress-circle">
          <el-progress type="circle" :percentage="countdownPercentage" :width="200" :stroke-width="8" color="#6C63FF">
            <span class="countdown-text">{{ countdown }}s</span>
          </el-progress>
        </div>
        <div class="step-text">{{ currentStepText }}</div>
        <div class="step-progress">第 {{ currentStepIndex + 1 }} / {{ totalSteps }} 步</div>
      </div>

      <!-- Complete state -->
      <div v-if="exerciseState === 'complete'" class="dialog-complete">
        <el-icon :size="64" color="#67C23A"><CircleCheckFilled /></el-icon>
        <h3 style="margin:16px 0">练习完成！</h3>
        <div class="mood-comparison">
          <div class="mood-before">
            <span class="mood-label">练习前</span>
            <span class="mood-value">{{ beforeMood }}</span>
          </div>
          <el-icon :size="28" color="#909399"><ArrowRight /></el-icon>
          <div class="mood-after">
            <span class="mood-label">练习后</span>
            <span class="mood-value">{{ afterMood }}</span>
          </div>
        </div>
        <div class="mood-section">
          <label>当前心情（1-10）：</label>
          <el-slider v-model="afterMood" :min="1" :max="10" show-stops />
        </div>
        <el-button type="primary" size="large" class="complete-btn" @click="completeExercise" :loading="completing">
          完成
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { relaxationApi } from '@/api'

const loading = ref(false)
const exerciseList = ref([])

const exerciseDialogVisible = ref(false)
const exerciseState = ref('start')
const exerciseData = ref(null)
const beforeMood = ref(5)
const afterMood = ref(5)
const starting = ref(false)
const completing = ref(false)

const currentRecordId = ref(null)
const currentStepIndex = ref(0)
const currentStepText = ref('')
const totalSteps = ref(0)
const countdown = ref(0)
const countdownPercentage = computed(() => {
  if (!exerciseData.value || !exerciseData.value.steps || !exerciseData.value.steps[currentStepIndex.value]) return 0
  const step = exerciseData.value.steps[currentStepIndex.value]
  return Math.round((countdown.value / step.duration) * 100)
})

let countdownInterval = null
let stepInterval = null

const formatDuration = (seconds) => {
  if (!seconds) return ''
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  if (min === 0) return `${sec}秒`
  return `${min}分${sec}秒`
}

const fetchList = async () => {
  loading.value = true
  try {
    const res = await relaxationApi.getList()
    exerciseList.value = res.data || []
  } catch {
    exerciseList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchList()
})

const openExercise = (exercise) => {
  let steps = []
  try {
    steps = JSON.parse(exercise.content || '{}').steps || []
  } catch {
    steps = []
  }
  exerciseData.value = { ...exercise, steps }
  beforeMood.value = 5
  afterMood.value = 5
  exerciseState.value = 'start'
  exerciseDialogVisible.value = true
}

const startExercise = async () => {
  starting.value = true
  try {
    const startRes = await relaxationApi.startExercise({
      exerciseId: exerciseData.value.id,
      moodBefore: beforeMood.value
    })
    currentRecordId.value = startRes.data?.id || null
    exerciseState.value = 'in-progress'
    currentStepIndex.value = 0
    const steps = exerciseData.value.steps || []
    totalSteps.value = steps.length
    if (steps.length > 0) {
      startStep(steps, 0)
    }
  } catch {
    ElMessage.error('开始练习失败')
  } finally {
    starting.value = false
  }
}

const startStep = (steps, index) => {
  if (index >= steps.length) {
    exerciseState.value = 'complete'
    return
  }
  currentStepIndex.value = index
  const step = steps[index]
  currentStepText.value = step.text || step.instruction || ''
  countdown.value = step.duration

  clearIntervals()

  countdownInterval = setInterval(() => {
    if (countdown.value > 0) {
      countdown.value--
    }
  }, 1000)

  stepInterval = setInterval(() => {
    clearIntervals()
    startStep(steps, index + 1)
  }, step.duration * 1000)
}

const clearIntervals = () => {
  if (countdownInterval) {
    clearInterval(countdownInterval)
    countdownInterval = null
  }
  if (stepInterval) {
    clearInterval(stepInterval)
    stepInterval = null
  }
}

const completeExercise = async () => {
  completing.value = true
  try {
    await relaxationApi.completeExercise({
      recordId: currentRecordId.value,
      moodAfter: afterMood.value
    })
    ElMessage.success('练习记录已保存')
    exerciseDialogVisible.value = false
  } catch {
    ElMessage.error('保存记录失败')
  } finally {
    completing.value = false
  }
}

onBeforeUnmount(() => {
  clearIntervals()
})
</script>

<style lang="scss" scoped>
.relaxation-page {
  .page-header {
    margin-bottom: 24px;
    h2 {
      margin: 0 0 8px;
      font-size: 24px;
      color: #303133;
    }
    .page-desc {
      margin: 0;
      color: #909399;
      font-size: 14px;
    }
  }
}
.exercise-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  &:hover {
    transform: translateY(-4px);
  }
  .card-icon {
    text-align: center;
    padding: 20px 0 12px;
  }
  .card-title {
    text-align: center;
    margin: 0 0 8px;
    font-size: 18px;
    color: #303133;
  }
  .card-desc {
    text-align: center;
    margin: 0 0 16px;
    font-size: 13px;
    color: #909399;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
  .card-footer {
    text-align: center;
    padding: 8px 0;
    border-top: 1px solid #f0f0f0;
    .duration {
      font-size: 13px;
      color: #6C63FF;
      font-weight: 500;
    }
  }
}

.dialog-start {
  text-align: center;
  .start-icon {
    padding: 16px 0;
  }
  .start-desc {
    color: #606266;
    font-size: 14px;
    line-height: 1.6;
    margin: 0 0 16px;
  }
  .start-info {
    color: #909399;
    font-size: 13px;
    margin-bottom: 24px;
  }
  .mood-section {
    margin-bottom: 24px;
    text-align: left;
    label {
      display: block;
      margin-bottom: 8px;
      font-size: 14px;
      color: #606266;
    }
  }
  .start-btn {
    width: 200px;
  }
}

.dialog-progress {
  text-align: center;
  padding: 20px 0;
  .progress-circle {
    margin-bottom: 24px;
  }
  .countdown-text {
    font-size: 28px;
    font-weight: 700;
    color: #6C63FF;
  }
  .step-text {
    font-size: 18px;
    color: #303133;
    margin-bottom: 12px;
    line-height: 1.6;
  }
  .step-progress {
    font-size: 14px;
    color: #909399;
  }
}

.dialog-complete {
  text-align: center;
  padding: 16px 0;
  .mood-comparison {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 24px;
    margin-bottom: 24px;
    .mood-before, .mood-after {
      display: flex;
      flex-direction: column;
      align-items: center;
      .mood-label {
        font-size: 12px;
        color: #909399;
        margin-bottom: 4px;
      }
      .mood-value {
        font-size: 32px;
        font-weight: 700;
      }
    }
    .mood-before .mood-value {
      color: #E6A23C;
    }
    .mood-after .mood-value {
      color: #67C23A;
    }
  }
  .mood-section {
    margin-bottom: 24px;
    text-align: left;
    label {
      display: block;
      margin-bottom: 8px;
      font-size: 14px;
      color: #606266;
    }
  }
  .complete-btn {
    width: 200px;
  }
}
</style>
