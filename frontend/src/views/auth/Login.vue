<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-header">
        <div class="auth-logo">
          <el-icon :size="36" color="#6C63FF"><MagicStick /></el-icon>
          <h2>MindCare</h2>
        </div>
        <p class="auth-subtitle">心理健康AI助手</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" class="btn-login" @click="handleLogin" :loading="loading">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="auth-footer">
        还没有账号？ <router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.auth-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.auth-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 400px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.15);
}
.auth-header {
  text-align: center;
  margin-bottom: 32px;
  .auth-logo {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    h2 {
      font-size: 28px;
      background: linear-gradient(135deg, #6C63FF, #8B85FF);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  .auth-subtitle {
    color: #909399;
    margin-top: 8px;
    font-size: 14px;
  }
}
.btn-login {
  width: 100%;
  background: linear-gradient(135deg, #6C63FF, #8B85FF);
  border: none;
  font-size: 16px;
}
.auth-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  a {
    color: #6C63FF;
    font-weight: 500;
  }
}
</style>
