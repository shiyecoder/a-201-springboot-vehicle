<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand">
        <div class="brand-icon">
          <el-icon :size="36"><Van /></el-icon>
        </div>
        <h1>车辆管理信息系统</h1>
        <p>企业车辆全生命周期数字化管理平台</p>
      </div>
      <ul class="features">
        <li><el-icon><Check /></el-icon>车辆信息集中化管理</li>
        <li><el-icon><Check /></el-icon>用车申请在线审批</li>
        <li><el-icon><Check /></el-icon>维修保养全流程追踪</li>
        <li><el-icon><Check /></el-icon>费用统计可视化分析</li>
      </ul>
    </div>
    <div class="login-right">
      <div class="login-card">
        <h2>用户登录</h2>
        <el-form ref="formRef" :model="form" :rules="rules">
          <el-form-item prop="username">
            <el-input v-model="form.username" prefix-icon="User" placeholder="用户名" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" prefix-icon="Lock" type="password" placeholder="密码" size="large" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item prop="captcha">
            <div class="captcha-row">
              <el-input v-model="form.captcha" prefix-icon="Key" placeholder="验证码" size="large" @keyup.enter="handleLogin" />
              <img :src="captchaImg" class="captcha-img" @click="refreshCaptcha" title="点击刷新" />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" @click="handleLogin" class="login-btn">
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          <span>默认账号 admin / 123456</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import { getCaptcha } from '../../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const captchaImg = ref('')
const captchaKey = ref('')

const form = reactive({
  username: 'admin',
  password: '123456',
  captcha: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

onMounted(() => {
  refreshCaptcha()
})

async function refreshCaptcha() {
  try {
    const res = await getCaptcha()
    captchaImg.value = res.data.captchaImage
    captchaKey.value = res.data.captchaKey
  } catch (e) {
    console.error('获取验证码失败', e)
  }
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login({
      username: form.username,
      password: form.password,
      captcha: form.captcha,
      captchaKey: captchaKey.value
    })
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    refreshCaptcha()
    form.captcha = ''
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
}

.login-left {
  flex: 1;
  background: url('@/assets/login-bg.png') center / cover no-repeat;
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 80px;
}
.login-left::before {
  content: '';
  position: absolute;
  inset: 0;
  background: rgba(15, 30, 55, 0.6);
}

.brand {
  position: relative;
  z-index: 1;
  margin-bottom: 48px;
}
.brand-icon {
  width: 64px;
  height: 64px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 24px;
}
.brand h1 {
  color: #fff;
  font-size: 32px;
  font-weight: 600;
  margin: 0 0 12px;
  letter-spacing: 1px;
}
.brand p {
  color: rgba(255, 255, 255, 0.7);
  font-size: 15px;
  margin: 0;
}

.features {
  position: relative;
  z-index: 1;
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.features li {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.features li .el-icon {
  color: #5cb3ff;
  font-size: 16px;
}

.login-right {
  width: 480px;
  min-width: 480px;
  background: #f7f8fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 360px;
}
.login-card h2 {
  font-size: 22px;
  font-weight: 600;
  color: #1d2129;
  margin: 0 0 32px;
}

.captcha-row {
  display: flex;
  width: 100%;
  gap: 12px;
}
.captcha-row .el-input {
  flex: 1;
}
.captcha-img {
  width: 120px;
  height: 40px;
  cursor: pointer;
  border-radius: 6px;
  border: 1px solid #e5e6eb;
  flex-shrink: 0;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 8px;
}

.login-footer {
  text-align: center;
  margin-top: 16px;
}
.login-footer span {
  font-size: 12px;
  color: #86909c;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e5e6eb inset;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c9cdd4 inset;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #4080ff inset;
}
:deep(.el-button--primary) {
  background: #1a6dff;
  border-color: #1a6dff;
}
:deep(.el-button--primary:hover) {
  background: #3d88ff;
  border-color: #3d88ff;
}

@media (max-width: 900px) {
  .login-left {
    display: none;
  }
  .login-right {
    width: 100%;
    min-width: unset;
  }
}
</style>
