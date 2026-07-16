<template>
  <div class="profile-page">
    <div class="page-title">个人中心</div>
    <div class="profile-content">
      <div class="card profile-card">
        <div class="avatar-section">
          <el-avatar :size="80" :src="profile.avatar">{{ profile.nickname?.charAt(0) }}</el-avatar>
          <h3>{{ profile.nickname }}</h3>
          <el-tag>{{ profile.role === 'admin' ? '管理员' : profile.role === 'counselor' ? '咨询师' : '用户' }}</el-tag>
        </div>

        <el-form :model="profile" label-width="80px" style="margin-top: 24px;">
          <el-form-item label="用户名">
            <el-input v-model="profile.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="profile.nickname" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profile.email" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="profile.phone" />
          </el-form-item>
          <el-form-item label="性别">
            <el-radio-group v-model="profile.gender">
              <el-radio :value="0">未知</el-radio>
              <el-radio :value="1">男</el-radio>
              <el-radio :value="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="年龄">
            <el-input-number v-model="profile.age" :min="1" :max="120" />
          </el-form-item>
          <el-form-item label="简介">
            <el-input v-model="profile.bio" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveProfile" :loading="saving">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="card" style="margin-top: 20px;">
        <h3 style="margin-bottom: 16px;">修改密码</h3>
        <el-form :model="passwordForm" label-width="100px">
          <el-form-item label="原密码">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="passwordForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="changePassword">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const saving = ref(false)
const profile = ref({
  nickname: '', username: '', email: '', phone: '',
  gender: 0, age: 0, bio: '', avatar: '', role: ''
})
const passwordForm = ref({ oldPassword: '', newPassword: '' })

onMounted(async () => {
  const res = await userApi.getProfile()
  profile.value = res.data
})

const saveProfile = async () => {
  saving.value = true
  try {
    await userApi.updateProfile(profile.value)
    ElMessage.success('保存成功')
    await userStore.fetchProfile()
  } catch (e) {
    // 已处理
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  try {
    await userApi.changePassword(passwordForm.value)
    ElMessage.success('密码修改成功')
    passwordForm.value = { oldPassword: '', newPassword: '' }
  } catch (e) {
    // 已处理
  }
}
</script>

<style lang="scss" scoped>
.profile-page { max-width: 700px; margin: 0 auto; }
.profile-card {
  .avatar-section {
    text-align: center; padding-bottom: 20px; border-bottom: 1px solid #f0f0f0;
    h3 { margin: 12px 0 8px; font-size: 20px; }
  }
}
</style>
