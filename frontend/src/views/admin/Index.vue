<template>
  <div class="admin-page" v-loading="loading">
    <div v-if="!userStore.isAdmin" class="no-access">
      <el-result icon="warning" title="无权限访问" sub-title="您没有管理员权限，无法访问此页面">
        <template #extra>
          <el-button type="primary" @click="router.push('/dashboard')">返回首页</el-button>
        </template>
      </el-result>
    </div>

    <template v-else>
      <div class="stats-row">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <el-icon :size="40" color="#6C63FF"><User /></el-icon>
            <div class="stat-info">
              <span class="stat-label">总用户数</span>
              <span class="stat-value">{{ stats.totalUsers }}</span>
            </div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <el-icon :size="40" color="#409EFF"><ChatLineSquare /></el-icon>
            <div class="stat-info">
              <span class="stat-label">总消息数</span>
              <span class="stat-value">{{ stats.totalMessages }}</span>
            </div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <el-icon :size="40" color="#E6A23C"><WarningFilled /></el-icon>
            <div class="stat-info">
              <span class="stat-label">待处理危机</span>
              <span class="stat-value">{{ stats.pendingCrisis }}</span>
            </div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stat-card">
          <div class="stat-inner">
            <el-icon :size="40" color="#67C23A"><CircleCheckFilled /></el-icon>
            <div class="stat-info">
              <span class="stat-label">咨询师总数</span>
              <span class="stat-value">{{ stats.totalCounselors }}</span>
            </div>
          </div>
        </el-card>
      </div>

      <el-card class="main-card">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="危机预警" name="crisis">
            <el-table :data="crisisList" border stripe style="width: 100%">
              <el-table-column type="index" label="#" width="60" align="center" />
              <el-table-column prop="user_id" label="用户ID" width="100" align="center" />
              <el-table-column prop="keywords" label="关键词" width="160">
                <template #default="{ row }">
                  <el-tag v-for="kw in (row.keywords || '').split(',')" :key="kw" size="small" style="margin-right:4px;margin-bottom:2px">{{ kw }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="内容" min-width="200">
                <template #default="{ row }">
                  <el-tooltip :content="row.content" placement="top" :show-after="300">
                    <span>{{ (row.content || '').length > 50 ? (row.content || '').substring(0, 50) + '...' : row.content }}</span>
                  </el-tooltip>
                </template>
              </el-table-column>
              <el-table-column prop="severity" label="等级" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.severity === 'low'" type="info" size="small">低</el-tag>
                  <el-tag v-else-if="row.severity === 'medium'" type="warning" size="small">中</el-tag>
                  <el-tag v-else-if="row.severity === 'high'" type="danger" size="small">高</el-tag>
                  <el-tag v-else-if="row.severity === 'critical'" type="danger" size="small">严重</el-tag>
                  <el-tag v-else type="info" size="small">{{ row.severity }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="120" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 'pending'" type="warning" size="small">待处理</el-tag>
                  <el-tag v-else-if="row.status === 'processing'" type="primary" size="small">处理中</el-tag>
                  <el-tag v-else-if="row.status === 'resolved'" type="success" size="small">已解决</el-tag>
                  <el-tag v-else-if="row.status === 'dismissed'" type="info" size="small">已忽略</el-tag>
                  <el-tag v-else size="small">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="created_at" label="时间" width="170" align="center" />
              <el-table-column label="操作" width="120" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'pending' || row.status === 'processing'" type="primary" size="small" @click="openHandleDialog(row)">处理</el-button>
                  <span v-else style="color:#999;font-size:12px">已处理</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="用户管理" name="users">
            <el-table :data="userList" border stripe style="width: 100%">
              <el-table-column type="index" label="#" width="60" align="center" />
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="username" label="用户名" width="140" />
              <el-table-column prop="nickname" label="昵称" width="140" />
              <el-table-column prop="email" label="邮箱" min-width="200" />
              <el-table-column prop="role" label="角色" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.role === 'admin'" type="danger" size="small">管理员</el-tag>
                  <el-tag v-else-if="row.role === 'counselor'" type="warning" size="small">咨询师</el-tag>
                  <el-tag v-else type="info" size="small">用户</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 'active'" type="success" size="small">正常</el-tag>
                  <el-tag v-else type="danger" size="small">禁用</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'active'" type="danger" size="small" plain @click="toggleUserStatus(row)">禁用</el-button>
                  <el-button v-else type="success" size="small" plain @click="toggleUserStatus(row)">启用</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="咨询师审核" name="counselors">
            <el-table :data="counselorList" border stripe style="width: 100%">
              <el-table-column type="index" label="#" width="60" align="center" />
              <el-table-column prop="id" label="ID" width="80" align="center" />
              <el-table-column prop="user_id" label="用户ID" width="100" align="center" />
              <el-table-column prop="qualification" label="资质" width="160" />
              <el-table-column prop="expertise" label="擅长领域" min-width="180">
                <template #default="{ row }">
                  <el-tag v-for="area in (row.expertise || '').split(',')" :key="area" size="small" style="margin-right:4px;margin-bottom:2px">{{ area }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="years" label="从业年限" width="100" align="center" />
              <el-table-column prop="status" label="当前状态" width="120" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 'pending'" type="warning" size="small">待审核</el-tag>
                  <el-tag v-else-if="row.status === 'approved'" type="success" size="small">已通过</el-tag>
                  <el-tag v-else-if="row.status === 'rejected'" type="danger" size="small">已拒绝</el-tag>
                  <el-tag v-else size="small">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="140" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button v-if="row.status === 'pending'" type="success" size="small" @click="reviewCounselor(row, 'approved')" :loading="reviewingId === row.id">通过</el-button>
                  <el-button v-if="row.status === 'pending'" type="danger" size="small" @click="reviewCounselor(row, 'rejected')" :loading="reviewingId === row.id">拒绝</el-button>
                  <span v-else style="color:#999;font-size:12px">已审核</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="文章管理" name="articles">
            <div style="margin-bottom:16px;text-align:right">
              <el-button type="primary" @click="openArticleDialog()">新建文章</el-button>
            </div>
            <el-table :data="articleList" border stripe style="width: 100%">
              <el-table-column type="index" label="#" width="60" align="center" />
              <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
              <el-table-column prop="category" label="分类" width="120" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.category === 'popular'" size="small">科普</el-tag>
                  <el-tag v-else-if="row.category === 'knowledge'" type="success" size="small">知识</el-tag>
                  <el-tag v-else-if="row.category === 'selfhelp'" type="warning" size="small">自助</el-tag>
                  <el-tag v-else-if="row.category === 'case'" type="info" size="small">案例</el-tag>
                  <el-tag v-else size="small">{{ row.category }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 'published'" type="success" size="small">已发布</el-tag>
                  <el-tag v-else type="info" size="small">草稿</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="views" label="阅读量" width="90" align="center" />
              <el-table-column prop="created_at" label="创建时间" width="170" align="center" />
              <el-table-column label="操作" width="140" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" size="small" link @click="openArticleDialog(row)">编辑</el-button>
                  <el-button type="danger" size="small" link @click="deleteArticle(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="系统通知" name="notification">
            <el-form :model="broadcastForm" label-width="80px" style="max-width:600px">
              <el-form-item label="标题" required>
                <el-input v-model="broadcastForm.title" placeholder="请输入通知标题" />
              </el-form-item>
              <el-form-item label="内容" required>
                <el-input v-model="broadcastForm.content" type="textarea" :rows="6" placeholder="请输入通知内容" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="sendBroadcast" :loading="broadcasting">发送通知</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>

      <el-dialog v-model="handleDialogVisible" title="处理危机" width="500px">
        <el-form :model="handleForm" label-width="80px">
          <el-form-item label="处理状态" required>
            <el-select v-model="handleForm.status" placeholder="选择状态" style="width:100%">
              <el-option label="处理中" value="processing" />
              <el-option label="已解决" value="resolved" />
              <el-option label="已忽略" value="dismissed" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理备注">
            <el-input v-model="handleForm.note" type="textarea" :rows="4" placeholder="请输入处理备注" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="handleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitHandle" :loading="handling">确认</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="articleDialogVisible" :title="isEditArticle ? '编辑文章' : '新建文章'" width="800px" top="5vh">
        <el-form :model="articleForm" label-width="80px">
          <el-form-item label="标题" required>
            <el-input v-model="articleForm.title" placeholder="请输入文章标题" />
          </el-form-item>
          <el-form-item label="分类" required>
            <el-select v-model="articleForm.category" placeholder="选择分类" style="width:100%">
              <el-option label="科普" value="popular" />
              <el-option label="知识" value="knowledge" />
              <el-option label="自助" value="selfhelp" />
              <el-option label="案例" value="case" />
            </el-select>
          </el-form-item>
          <el-form-item label="摘要">
            <el-input v-model="articleForm.summary" type="textarea" :rows="3" placeholder="请输入文章摘要" />
          </el-form-item>
          <el-form-item label="封面图">
            <el-input v-model="articleForm.cover" placeholder="请输入封面图片URL" />
          </el-form-item>
          <el-form-item label="内容" required>
            <div style="border:1px solid #dcdfe6;border-radius:4px;">
              <Toolbar style="border-bottom:1px solid #dcdfe6" :editor="articleEditorRef" />
              <Editor style="height:400px;overflow-y:auto" v-model="articleForm.content" :defaultConfig="editorConfig" @onCreated="handleEditorCreated" />
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="articleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveArticle" :loading="savingArticle">保存</el-button>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { adminApi } from '@/api'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const activeTab = ref('crisis')

const stats = reactive({
  totalUsers: 0,
  totalMessages: 0,
  pendingCrisis: 0,
  totalCounselors: 0
})

const crisisList = ref([])
const userList = ref([])
const counselorList = ref([])
const articleList = ref([])

const handleDialogVisible = ref(false)
const handleForm = reactive({
  status: 'processing',
  note: ''
})
const currentCrisisId = ref(null)
const handling = ref(false)

const reviewingId = ref(null)

const articleDialogVisible = ref(false)
const isEditArticle = ref(false)
const editingArticleId = ref(null)
const articleForm = reactive({
  title: '',
  category: 'popular',
  summary: '',
  cover: '',
  content: ''
})
const savingArticle = ref(false)
const broadcasting = ref(false)
const broadcastForm = reactive({
  title: '',
  content: ''
})

const articleEditorRef = shallowRef(null)
const editorConfig = {
  placeholder: '请输入文章内容...',
  MENU_CONF: {}
}

const handleEditorCreated = (editor) => {
  articleEditorRef.value = editor
}

const fetchStats = async () => {
  try {
    const res = await adminApi.getStats()
    if (res.data) {
      stats.totalUsers = res.data.totalUsers || 0
      stats.totalMessages = res.data.totalMessages || 0
      stats.pendingCrisis = res.data.pendingCrisis || 0
      stats.totalCounselors = res.data.totalCounselors || 0
    }
  } catch {
    // stats remain 0
  }
}

const fetchCrisisList = async () => {
  try {
    const res = await adminApi.getCrisisAlerts()
    crisisList.value = res.data || []
  } catch {
    crisisList.value = []
  }
}

const fetchUserList = async () => {
  try {
    const res = await adminApi.getUsers()
    userList.value = res.data || []
  } catch {
    userList.value = []
  }
}

const fetchCounselorList = async () => {
  try {
    const res = await adminApi.getCounselors()
    counselorList.value = res.data || []
  } catch {
    counselorList.value = []
  }
}

const fetchArticleList = async () => {
  try {
    const res = await adminApi.getArticles()
    articleList.value = res.data || []
  } catch {
    articleList.value = []
  }
}

const handleTabChange = (tabName) => {
  if (tabName === 'crisis' && crisisList.value.length === 0) {
    fetchCrisisList()
  } else if (tabName === 'users' && userList.value.length === 0) {
    fetchUserList()
  } else if (tabName === 'counselors' && counselorList.value.length === 0) {
    fetchCounselorList()
  } else if (tabName === 'articles' && articleList.value.length === 0) {
    fetchArticleList()
  }
}

onMounted(async () => {
  if (!userStore.isAdmin) return
  loading.value = true
  await fetchStats()
  await fetchCrisisList()
  loading.value = false
})

const openHandleDialog = (row) => {
  currentCrisisId.value = row.id
  handleForm.status = 'processing'
  handleForm.note = ''
  handleDialogVisible.value = true
}

const submitHandle = async () => {
  if (!currentCrisisId.value) return
  handling.value = true
  try {
    await adminApi.handleCrisis(currentCrisisId.value, {
      status: handleForm.status,
      note: handleForm.note
    })
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    await fetchCrisisList()
    await fetchStats()
  } catch {
    ElMessage.error('处理失败')
  } finally {
    handling.value = false
  }
}

const toggleUserStatus = async (row) => {
  try {
    const newStatus = row.status === 'active' ? 'disabled' : 'active'
    await adminApi.toggleUserStatus(row.id, { status: newStatus })
    ElMessage.success('操作成功')
    await fetchUserList()
  } catch {
    ElMessage.error('操作失败')
  }
}

const reviewCounselor = async (row, status) => {
  reviewingId.value = row.id
  try {
    await adminApi.reviewCounselor(row.id, { status })
    ElMessage.success(status === 'approved' ? '已通过审核' : '已拒绝')
    await fetchCounselorList()
  } catch {
    ElMessage.error('审核操作失败')
  } finally {
    reviewingId.value = null
  }
}

const openArticleDialog = (row) => {
  if (row) {
    isEditArticle.value = true
    editingArticleId.value = row.id
    articleForm.title = row.title || ''
    articleForm.category = row.category || 'popular'
    articleForm.summary = row.summary || ''
    articleForm.cover = row.cover || ''
    articleForm.content = row.content || ''
  } else {
    isEditArticle.value = false
    editingArticleId.value = null
    articleForm.title = ''
    articleForm.category = 'popular'
    articleForm.summary = ''
    articleForm.cover = ''
    articleForm.content = ''
  }
  articleDialogVisible.value = true
}

const saveArticle = async () => {
  if (!articleForm.title) {
    ElMessage.warning('请输入文章标题')
    return
  }
  if (!articleForm.content) {
    ElMessage.warning('请输入文章内容')
    return
  }
  savingArticle.value = true
  try {
    if (isEditArticle.value && editingArticleId.value) {
      await adminApi.updateArticle(editingArticleId.value, articleForm)
      ElMessage.success('文章已更新')
    } else {
      await adminApi.createArticle(articleForm)
      ElMessage.success('文章已创建')
    }
    articleDialogVisible.value = false
    await fetchArticleList()
  } catch {
    ElMessage.error('保存文章失败')
  } finally {
    savingArticle.value = false
  }
}

const deleteArticle = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该文章吗？此操作不可撤销。', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await adminApi.deleteArticle(row.id)
    ElMessage.success('文章已删除')
    await fetchArticleList()
  } catch {
    // cancelled or error
  }
}

const sendBroadcast = async () => {
  if (!broadcastForm.title || !broadcastForm.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  broadcasting.value = true
  try {
    await adminApi.broadcastNotification(broadcastForm)
    ElMessage.success('通知已发送')
    broadcastForm.title = ''
    broadcastForm.content = ''
  } catch {
    ElMessage.error('发送通知失败')
  } finally {
    broadcasting.value = false
  }
}
</script>

<style lang="scss" scoped>
.admin-page {
  min-height: 100%;
}
.no-access {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}
.stat-card {
  .stat-inner {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 8px 0;
  }
  .stat-info {
    display: flex;
    flex-direction: column;
  }
  .stat-label {
    font-size: 14px;
    color: #909399;
  }
  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #303133;
  }
}
.main-card {
  min-height: 400px;
}
</style>
