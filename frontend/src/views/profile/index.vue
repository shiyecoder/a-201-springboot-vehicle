<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 左侧头像卡 -->
      <el-col :span="8">
        <el-card shadow="never">
          <div style="text-align: center; padding: 20px 0">
            <el-avatar :size="120" :src="avatarUrl">
              <el-icon :size="60"><User /></el-icon>
            </el-avatar>
            <h3 style="margin: 16px 0 4px">{{ userInfo.realName || userInfo.username }}</h3>
            <p style="color: #999; margin: 0">{{ userInfo.dept }}</p>
            <el-upload
              :action="uploadAction"
              :headers="uploadHeaders"
              :show-file-list="false"
              accept="image/*"
              :on-success="handleAvatarSuccess"
              style="margin-top: 16px"
            >
              <el-button type="primary" size="small"><el-icon><Upload /></el-icon> 更换头像</el-button>
            </el-upload>
          </div>
          <el-descriptions :column="1" border style="margin-top: 10px">
            <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userInfo.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="部门">{{ userInfo.dept || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ $formatTime(userInfo.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 右侧表单 -->
      <el-col :span="16">
        <el-card shadow="never">
          <el-tabs v-model="activeTab">
            <!-- 基本资料 -->
            <el-tab-pane label="基本资料" name="profile">
              <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px" style="max-width: 500px; margin-top: 16px">
                <el-form-item label="真实姓名" prop="realName"><el-input v-model="profileForm.realName" /></el-form-item>
                <el-form-item label="手机号" prop="phone"><el-input v-model="profileForm.phone" /></el-form-item>
                <el-form-item label="邮箱" prop="email"><el-input v-model="profileForm.email" /></el-form-item>
                <el-form-item label="部门"><el-input v-model="profileForm.dept" /></el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitProfile">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px" style="max-width: 500px; margin-top: 16px">
                <el-form-item label="旧密码" prop="oldPassword"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
                <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword"><el-input v-model="pwdForm.confirmPassword" type="password" show-password /></el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitPassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getCurrentUser, updateProfile, updatePassword, updateAvatar } from '../../api/user'
import { useUserStore } from '../../store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const userInfo = ref({})
const activeTab = ref('profile')
const profileFormRef = ref()
const pwdFormRef = ref()

// 头像完整URL
const avatarUrl = computed(() => {
  const a = userInfo.value.avatar
  if (!a) return ''
  if (a.startsWith('http')) return a
  return '/api' + a
})

// 上传配置
const uploadAction = '/api/file/upload'
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + userStore.token }))

// 资料表单
const profileForm = reactive({ realName: '', phone: '', email: '', dept: '' })
const profileRules = {
  realName: [{ required: true, message: '请输入', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

// 密码表单
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, {
    validator: (rule, value, callback) => { value !== pwdForm.newPassword ? callback(new Error('两次密码不一致')) : callback() }, trigger: 'blur'
  }]
}

onMounted(async () => {
  const res = await getCurrentUser()
  const user = res.data.user || res.data
  userInfo.value = user
  Object.assign(profileForm, { realName: user.realName, phone: user.phone, email: user.email, dept: user.dept })
})

// 头像上传成功
function handleAvatarSuccess(res) {
  if (res.code === 200) {
    const avatarPath = res.data
    // 调用后端更新头像
    updateAvatar({ avatar: avatarPath }).then(() => {
      userInfo.value.avatar = avatarPath
      userStore.updateAvatar(avatarPath)
      ElMessage.success('头像更新成功')
    })
  }
}

// 保存资料
async function submitProfile() {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return
  await updateProfile(profileForm)
  ElMessage.success('修改成功')
  // 刷新信息
  const res = await getCurrentUser()
  const user = res.data.user || res.data
  userInfo.value = user
  userStore.userInfo = user
  localStorage.setItem('userInfo', JSON.stringify(user))
}

// 修改密码
async function submitPassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  await updatePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功，请重新登录')
  userStore.logout()
  window.location.href = '/login'
}
</script>
