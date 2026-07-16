<template>
  <div class="diary-page">
    <div class="page-header">
      <h2 class="page-title">心情日记</h2>
      <el-button type="primary" @click="showCreate = true" :icon="Plus">
        写日记
      </el-button>
    </div>

    <!-- 心情统计 -->
    <div class="stats-row">
      <div class="mood-chart card">
        <h3>心情分布</h3>
        <v-chart :option="moodOption" style="height: 180px" autoresize />
      </div>
      <div class="mood-calendar card">
        <h3>近7天心情</h3>
        <div class="week-moods">
          <div v-for="day in weekMoods" :key="day.date" class="day-mood" :class="day.mood">
            <span class="day-label">{{ day.label }}</span>
            <span class="mood-emoji">{{ moodEmoji[day.mood] || '😐' }}</span>
            <span class="mood-score">{{ day.score || '-' }}/10</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 日记列表 -->
    <div class="diary-list">
      <div v-for="diary in diaries" :key="diary.id" class="diary-item card">
        <div class="diary-header">
          <div class="diary-mood">
            <span class="mood-emoji-lg">{{ moodEmoji[diary.mood] || '😐' }}</span>
            <span class="diary-score">{{ diary.moodScore }}/10</span>
          </div>
          <div class="diary-info">
            <h4>{{ diary.title || '无标题' }}</h4>
            <span class="diary-date">{{ formatDate(diary.diaryDate) }}</span>
          </div>
          <div class="diary-actions">
            <el-button text :icon="Edit" @click="editDiary(diary)" />
            <el-button text :icon="Delete" type="danger" @click="deleteDiary(diary.id)" />
          </div>
        </div>
        <div class="diary-content" v-html="diary.content"></div>
      </div>
      <el-empty v-if="diaries.length === 0" description="还没有日记，开始记录吧" />
    </div>

    <!-- 创建/编辑对话框 -->
    <el-dialog v-model="showCreate" title="写日记" width="700px" :close-on-click-modal="false">
      <el-form :model="diaryForm" label-position="top">
        <el-form-item label="标题">
          <el-input v-model="diaryForm.title" placeholder="给今天的日记起个标题" />
        </el-form-item>
        <el-form-item label="心情">
          <el-radio-group v-model="diaryForm.mood">
            <el-radio-button v-for="(label, key) in moodOptions" :key="key" :value="key">
              {{ label }} {{ moodEmoji[key] }}
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="心情评分">
          <el-slider v-model="diaryForm.moodScore" :min="1" :max="10" show-stops :step="1" />
        </el-form-item>
        <el-form-item label="内容">
          <div style="border: 1px solid #DCDFE6; border-radius: 4px;">
            <Toolbar :editor="editorRef" :defaultConfig="toolbarConfig" />
            <Editor :defaultConfig="editorConfig" v-model="diaryForm.content" @onCreated="handleCreated" style="height: 300px;" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="saveDiary" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, shallowRef, onBeforeUnmount } from 'vue'
import { diaryApi } from '@/api'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import VChart from 'vue-echarts'
import 'echarts'
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { i18nChangeLanguage } from '@wangeditor/editor'

i18nChangeLanguage('zh-CN')

const moodEmoji = { happy: '😊', sad: '😢', anxious: '😰', calm: '😌', angry: '😠', afraid: '😨' }
const moodOptions = { happy: '开心', sad: '悲伤', anxious: '焦虑', calm: '平静', angry: '生气', afraid: '恐惧' }

const diaries = ref([])
const showCreate = ref(false)
const saving = ref(false)
const moodStats = ref({})

// wangEditor
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = { placeholder: '记录今天的心情和想法...' }

const handleCreated = (editor) => {
  editorRef.value = editor
}

const diaryForm = ref({
  title: '',
  mood: 'calm',
  moodScore: 6,
  content: '',
  diaryDate: new Date().toISOString()
})
const editingId = ref(null)

const weekMoods = computed(() => {
  const days = []
  const now = new Date()
  for (let i = 6; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    const dateStr = date.toISOString().split('T')[0]
    const dayDiary = diaries.value.filter(d => {
      const dDate = new Date(d.diaryDate).toISOString().split('T')[0]
      return dDate === dateStr
    })
    days.push({
      date: dateStr,
      label: i === 0 ? '今天' : i === 1 ? '昨天' : `${date.getMonth()+1}/${date.getDate()}`,
      mood: dayDiary.length > 0 ? dayDiary[0].mood : null,
      score: dayDiary.length > 0 ? dayDiary[0].moodScore : null
    })
  }
  return days
})

const moodChartData = computed(() => Object.entries(moodStats.value))

const moodOption = computed(() => ({
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie',
    radius: ['45%', '70%'],
    data: moodChartData.value.map(([mood, count]) => ({
      name: moodOptions[mood] || mood,
      value: count,
      itemStyle: {
        color: { happy: '#67C23A', sad: '#409EFF', anxious: '#E6A23C', calm: '#6C63FF', angry: '#F56C6C', afraid: '#909399' }[mood] || '#909399'
      }
    })),
    label: { show: true, formatter: '{b}' }
  }]
}))

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`
}

const loadDiaries = async () => {
  const [listRes, statsRes] = await Promise.all([
    diaryApi.getList(),
    diaryApi.getStats().catch(() => ({ data: {} }))
  ])
  diaries.value = listRes.data || []
  moodStats.value = statsRes.data || {}
}

const saveDiary = async () => {
  saving.value = true
  try {
    if (editingId.value) {
      await diaryApi.update(editingId.value, diaryForm.value)
      ElMessage.success('更新成功')
    } else {
      await diaryApi.create(diaryForm.value)
      ElMessage.success('保存成功')
    }
    showCreate.value = false
    resetForm()
    loadDiaries()
  } catch (e) {
    // 已处理
  } finally {
    saving.value = false
  }
}

const editDiary = (diary) => {
  editingId.value = diary.id
  diaryForm.value = {
    title: diary.title,
    mood: diary.mood,
    moodScore: diary.moodScore,
    content: diary.content,
    diaryDate: diary.diaryDate
  }
  showCreate.value = true
}

const deleteDiary = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除这篇日记吗？')
    await diaryApi.delete(id)
    ElMessage.success('已删除')
    loadDiaries()
  } catch (e) {
    if (e !== 'cancel') console.error(e)
  }
}

const resetForm = () => {
  editingId.value = null
  diaryForm.value = { title: '', mood: 'calm', moodScore: 6, content: '', diaryDate: new Date().toISOString() }
}

onMounted(() => {
  loadDiaries()
})

onBeforeUnmount(() => {
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})
</script>

<style lang="scss" scoped>
.diary-page { max-width: 1000px; margin: 0 auto; }
.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
}
.stats-row {
  display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 20px;
}
.mood-chart, .mood-calendar { h3 { font-size: 14px; margin-bottom: 12px; } }
.week-moods {
  display: flex; justify-content: space-between; gap: 8px;
}
.day-mood {
  display: flex; flex-direction: column; align-items: center; gap: 4px;
  padding: 8px; border-radius: 8px; min-width: 60px;
  &.happy { background: #f0f9eb; }
  &.sad { background: #ecf5ff; }
  &.anxious { background: #fdf6ec; }
  &.calm { background: #f4f0ff; }
  &.angry { background: #fef0f0; }
  &.afraid { background: #f4f4f5; }
  .day-label { font-size: 11px; color: #909399; }
  .mood-emoji { font-size: 24px; }
  .mood-score { font-size: 11px; color: #606266; }
}
.diary-list { display: flex; flex-direction: column; gap: 16px; }
.diary-item { cursor: default; }
.diary-header {
  display: flex; align-items: center; gap: 16px; margin-bottom: 12px;
}
.diary-mood {
  display: flex; flex-direction: column; align-items: center; min-width: 50px;
  .mood-emoji-lg { font-size: 28px; }
  .diary-score { font-size: 11px; color: #909399; }
}
.diary-info {
  flex: 1;
  h4 { font-size: 16px; font-weight: 500; }
  .diary-date { font-size: 12px; color: #909399; }
}
.diary-content {
  font-size: 14px; color: #606266; line-height: 1.8;
  padding-left: 66px;
  :deep(p) { margin-bottom: 8px; }
}
</style>
