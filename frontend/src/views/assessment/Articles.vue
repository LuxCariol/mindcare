<template>
  <div class="article-page">
    <div class="page-title">心理知识</div>

    <div class="category-tabs">
      <el-tag :type="category === '' ? '' : 'info'" effect="plain" @click="category = ''" style="cursor:pointer;">
        全部
      </el-tag>
      <el-tag :type="category === cat.key ? '' : 'info'" effect="plain" v-for="cat in categories" :key="cat.key" @click="category = cat.key" style="cursor:pointer;">
        {{ cat.label }}
      </el-tag>
    </div>

    <div class="article-grid">
      <div v-for="article in articles" :key="article.id" class="article-card card" @click="showDetail(article)">
        <div class="card-content">
          <div class="article-category">{{ categoryLabel(article.category) }}</div>
          <h3>{{ article.title }}</h3>
          <p>{{ article.summary }}</p>
          <div class="article-meta">
            <span><el-icon :size="12"><View /></el-icon> {{ article.viewCount || 0 }}</span>
            <span>{{ formatDate(article.createTime) }}</span>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="articles.length === 0" description="暂无文章" />

    <el-dialog v-model="showDetailDialog" :title="detail?.title" width="800px" class="article-detail">
      <div class="detail-meta">
        <span>{{ categoryLabel(detail?.category) }}</span>
        <span>{{ formatDate(detail?.createTime) }}</span>
      </div>
      <div class="detail-content" v-html="detail?.content"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { articleApi } from '@/api'
import { View } from '@element-plus/icons-vue'

const categories = [
  { key: 'popular', label: '热门推荐' },
  { key: 'knowledge', label: '心理知识' },
  { key: 'selfhelp', label: '自助技巧' },
  { key: 'case', label: '案例分析' }
]

const articles = ref([])
const category = ref('')
const showDetailDialog = ref(false)
const detail = ref(null)

const categoryLabel = (key) => categories.find(c => c.key === key)?.label || key

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const loadArticles = async () => {
  const res = await articleApi.getList(1, 12, category.value)
  articles.value = res.data?.records || []
}

const showDetail = async (article) => {
  const res = await articleApi.getDetail(article.id)
  detail.value = res.data
  showDetailDialog.value = true
  loadArticles()
}

watch(category, loadArticles)
onMounted(loadArticles)
</script>

<style lang="scss" scoped>
.article-page { max-width: 1000px; margin: 0 auto; }
.category-tabs { display: flex; gap: 8px; margin-bottom: 20px; }
.article-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; }
.article-card {
  cursor: pointer; transition: transform 0.2s;
  &:hover { transform: translateY(-2px); }
  .card-content {  }
  .article-category {
    font-size: 12px; color: #6C63FF; margin-bottom: 8px;
  }
  h3 { font-size: 16px; font-weight: 600; margin-bottom: 8px; }
  p { font-size: 13px; color: #909399; line-height: 1.6; margin-bottom: 12px; overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
  .article-meta { display: flex; gap: 16px; font-size: 12px; color: #C0C4CC; }
}
.article-detail {
  .detail-meta { display: flex; gap: 16px; font-size: 13px; color: #909399; margin-bottom: 20px; }
  .detail-content {
    font-size: 15px; line-height: 1.8; color: #303133;
    :deep(h3) { font-size: 18px; margin: 20px 0 12px; }
    :deep(p) { margin-bottom: 12px; }
    :deep(ul) { padding-left: 20px; margin-bottom: 12px; }
  }
}
</style>
