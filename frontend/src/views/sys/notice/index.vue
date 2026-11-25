<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="公告标题"><el-input v-model="query.title" placeholder="请输入" clearable @clear="loadData" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 搜索</el-button>
          <el-button @click="resetQuery"><el-icon><Refresh /></el-icon> 重置</el-button>
          <el-button type="primary" @click="handleAdd"><el-icon><Plus /></el-icon> 新增</el-button>
        </el-form-item>
      </el-form>
    </div>
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe>
      <el-table-column prop="title" label="公告标题" />
      <el-table-column prop="noticeType" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.noticeType === 1 ? '' : 'warning'">{{ row.noticeType === 1 ? '通知' : '公告' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '正常' : '关闭' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisher" label="发布人" />
      <el-table-column prop="createTime" label="创建时间">
        <template #default="{ row }">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pagination">
      <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
        v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]" @change="loadData" />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '新增公告'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型" prop="noticeType">
          <el-radio-group v-model="form.noticeType">
            <el-radio :label="1">通知</el-radio><el-radio :label="2">公告</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">正常</el-radio><el-radio :label="0">关闭</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="内容" prop="content"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getNoticePage, addNotice, updateNotice, deleteNotice } from '../../../api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const query = reactive({ pageNum: 1, pageSize: 10, title: '' })
const form = reactive({ id: null, title: '', noticeType: 1, status: 1, content: '' })
const rules = { title: [{ required: true, message: '请输入标题', trigger: 'blur' }], content: [{ required: true, message: '请输入内容', trigger: 'blur' }] }

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try { const res = await getNoticePage(query); tableData.value = res.data.records; total.value = res.data.total } finally { loading.value = false }
}
function resetQuery() { query.pageNum = 1; query.title = ''; loadData() }
function handleAdd() { isEdit.value = false; dialogVisible.value = true; Object.assign(form, { id: null, title: '', noticeType: 1, status: 1, content: '' }) }
function handleEdit(row) { isEdit.value = true; dialogVisible.value = true; Object.assign(form, { ...row }) }
async function submitForm() {
  const valid = await formRef.value.validate().catch(() => false); if (!valid) return
  if (isEdit.value) { await updateNotice(form); ElMessage.success('修改成功') } else { await addNotice(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}
function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => { await deleteNotice(row.id); ElMessage.success('删除成功'); loadData() }).catch(() => {})
}
</script>
