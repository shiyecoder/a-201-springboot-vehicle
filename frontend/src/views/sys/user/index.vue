<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.username" placeholder="用户名" clearable style="width:160px" />
        <el-input v-model="query.realName" placeholder="姓名" clearable style="width:160px" />
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.username=''; query.realName=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleAdd">新增用户</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top:12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="roles" label="角色" min-width="120">
          <template #default="{ row }">
            <span>{{ row.roles?.map(r => r.roleName).join('、') || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="dept" label="部门" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="handleReset(row)">重置密码</el-button>
            <el-button link type="danger" @click="handleDelete(row)" v-if="row.username !== 'admin'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username"><el-input v-model="form.username" :disabled="isEdit" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16" v-if="!isEdit">
          <el-col :span="12">
            <el-form-item label="密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="部门"><el-input v-model="form.dept" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width:100%">
            <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getUserPage, getUserInfo, addUser, updateUser, deleteUser, resetPassword } from '../../../api/user'
import { getAllRoles } from '../../../api/role'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref()
const roles = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, username: '', realName: '' })
const form = reactive({ id: null, username: '', realName: '', password: '', phone: '', email: '', dept: '', status: 1, roleIds: [] })
const rules = computed(() => ({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: isEdit.value ? [] : [{ required: true, message: '请输入密码', trigger: 'blur' }]
}))

onMounted(() => { loadData(); loadRoles() })

async function loadData() {
  loading.value = true
  try {
    const res = await getUserPage(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}
async function loadRoles() {
  try { const res = await getAllRoles(); roles.value = res.data } catch (e) { console.error(e) }
}

function handleAdd() {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, username: '', realName: '', password: '123456', phone: '', email: '', dept: '', status: 1, roleIds: [] })
}
async function handleEdit(row) {
  isEdit.value = true; dialogVisible.value = true
  try {
    const res = await getUserInfo(row.id)
    Object.assign(form, res.data)
  } catch (e) { Object.assign(form, { ...row }) }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) { await updateUser(form); ElMessage.success('修改成功') }
  else { await addUser(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该用户？', '提示', { type: 'warning' }).then(async () => {
    await deleteUser(row.id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}

function handleReset(row) {
  ElMessageBox.confirm('确定将密码重置为123456？', '提示', { type: 'warning' }).then(async () => {
    await resetPassword(row.id); ElMessage.success('已重置')
  }).catch(() => {})
}
</script>
