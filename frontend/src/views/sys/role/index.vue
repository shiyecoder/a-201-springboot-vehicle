<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-button type="success" @click="handleAdd">新增角色</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="roleKey" label="角色标识" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" @change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="460px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色标识" prop="roleKey"><el-input v-model="form.roleKey" :disabled="isEdit" /></el-form-item>
        <el-form-item label="角色名称" prop="roleName"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单弹窗 -->
    <el-dialog v-model="menuDialog" title="分配菜单" width="480px" destroy-on-close>
      <el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :default-checked-keys="checkedMenuIds"
        :props="{ label: 'menuName', children: 'children' }" default-expand-all />
      <template #footer>
        <el-button @click="menuDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAssignMenu">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRolePage, getRoleDetail, addRole, updateRole, deleteRole, assignMenus } from '../../../api/role'
import { getMenuTree } from '../../../api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const menuDialog = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref()
const treeRef = ref()
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10 })
const form = reactive({ id: null, roleKey: '', roleName: '', remark: '' })
const rules = {
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getRolePage(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

function handleAdd() {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, roleKey: '', roleName: '', remark: '' })
}
function handleEdit(row) { isEdit.value = true; dialogVisible.value = true; Object.assign(form, { ...row }) }

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) { await updateRole(form); ElMessage.success('修改成功') }
  else { await addRole(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await deleteRole(row.id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}

async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  try {
    const [treeRes, roleRes] = await Promise.all([getMenuTree(), getRoleDetail(row.id)])
    menuTree.value = treeRes.data
    checkedMenuIds.value = roleRes.data.menuIds || []
  } catch (e) { console.error(e) }
  menuDialog.value = true
}

async function submitAssignMenu() {
  const checkedKeys = treeRef.value.getCheckedKeys()
  const halfCheckedKeys = treeRef.value.getHalfCheckedKeys()
  const menuIds = [...checkedKeys, ...halfCheckedKeys]
  await assignMenus({ roleId: currentRoleId.value, menuIds })
  ElMessage.success('分配成功')
  menuDialog.value = false
}
</script>
