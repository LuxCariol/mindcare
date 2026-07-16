<template>
  <div class="notification-page">
    <div class="page-header">
      <h2>消息通知</h2>
      <el-button v-if="list.length > 0" type="primary" plain size="small" @click="markAllRead" :loading="markingAll">
        全部已读
      </el-button>
    </div>

    <div v-if="list.length === 0" class="empty-state">
      <el-empty description="暂无通知消息" />
    </div>

    <div v-else class="notification-list">
      <div
        v-for="item in list"
        :key="item.id"
        class="notification-item"
        :class="{ unread: item.is_read === 0 }"
        @click="showDetail(item)"
      >
        <div class="item-indicator">
          <div v-if="item.is_read === 0" class="unread-dot" />
        </div>
        <div class="item-icon" :class="getTypeClass(item.type)">
          <el-icon v-if="item.type === 'crisis'" :size="22" color="#F56C6C"><WarningFilled /></el-icon>
          <el-icon v-else-if="item.type === 'appointment'" :size="22" color="#409EFF"><Calendar /></el-icon>
          <el-icon v-else-if="item.type === 'assessment'" :size="22" color="#67C23A"><List /></el-icon>
          <el-icon v-else :size="22" color="#9B59B6"><Bell /></el-icon>
        </div>
        <div class="item-content">
          <div class="item-title">{{ item.title }}</div>
          <div class="item-body">{{ item.content }}</div>
          <div class="item-time">{{ item.createTime }}</div>
        </div>
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="通知详情" width="500px">
      <div class="detail-header">
        <el-tag v-if="detailItem?.type === 'crisis'" type="danger" size="small">危机</el-tag>
        <el-tag v-else-if="detailItem?.type === 'appointment'" type="primary" size="small">预约</el-tag>
        <el-tag v-else-if="detailItem?.type === 'assessment'" type="success" size="small">测评</el-tag>
        <el-tag v-else type="warning" size="small">系统</el-tag>
        <span class="detail-title">{{ detailItem?.title }}</span>
      </div>
      <div class="detail-body">{{ detailItem?.content }}</div>
      <div class="detail-time">{{ detailItem?.createTime }}</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { notificationApi } from '@/api'

const list = ref([])
const detailVisible = ref(false)
const detailItem = ref(null)
const markingAll = ref(false)

const fetchList = async () => {
  try {
    const res = await notificationApi.getList()
    list.value = res.data || []
  } catch {
    list.value = []
  }
}

onMounted(() => {
  fetchList()
})

const getTypeClass = (type) => {
  if (type === 'crisis') return 'type-crisis'
  if (type === 'appointment') return 'type-appointment'
  if (type === 'assessment') return 'type-assessment'
  return 'type-system'
}

const showDetail = (item) => {
  detailItem.value = item
  detailVisible.value = true
  if (item.is_read === 0) {
    item.is_read = 1
  }
}

const markAllRead = async () => {
  markingAll.value = true
  try {
    await notificationApi.markAllRead()
    list.value.forEach(item => {
      item.is_read = 1
    })
    ElMessage.success('已全部标记为已读')
  } catch {
    ElMessage.error('操作失败')
  } finally {
    markingAll.value = false
  }
}
</script>

<style lang="scss" scoped>
.notification-page {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
    h2 {
      margin: 0;
      font-size: 24px;
      color: #303133;
    }
  }
}
.empty-state {
  display: flex;
  justify-content: center;
  padding: 60px 0;
}
.notification-list {
  .notification-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 20px;
    background: #fff;
    border-radius: 8px;
    margin-bottom: 12px;
    cursor: pointer;
    transition: box-shadow 0.2s;
    box-shadow: 0 1px 3px rgba(0,0,0,0.06);
    &:hover {
      box-shadow: 0 2px 12px rgba(0,0,0,0.1);
    }
    &.unread {
      background: #f8f8ff;
    }
  }
  .item-indicator {
    width: 12px;
    flex-shrink: 0;
    padding-top: 6px;
    .unread-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #409EFF;
    }
  }
  .item-icon {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    background: #f5f7fa;
    &.type-crisis {
      background: #fef0f0;
    }
    &.type-appointment {
      background: #ecf5ff;
    }
    &.type-assessment {
      background: #f0f9eb;
    }
    &.type-system {
      background: #f5f0ff;
    }
  }
  .item-content {
    flex: 1;
    min-width: 0;
    .item-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }
    .item-body {
      font-size: 13px;
      color: #606266;
      line-height: 1.6;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      margin-bottom: 6px;
    }
    .item-time {
      font-size: 12px;
      color: #c0c4cc;
    }
  }
}
.detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  .detail-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}
.detail-body {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 16px;
  white-space: pre-wrap;
}
.detail-time {
  font-size: 12px;
  color: #c0c4cc;
}
</style>
