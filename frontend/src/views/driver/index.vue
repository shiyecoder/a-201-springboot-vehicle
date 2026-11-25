<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.name" placeholder="姓名" clearable style="width: 160px" />
        <el-select v-model="query.licenseType" placeholder="驾照类型" clearable style="width: 130px">
          <el-option label="C1" value="C1" /><el-option label="C2" value="C2" />
          <el-option label="B1" value="B1" /><el-option label="B2" value="B2" />
          <el-option label="A1" value="A1" /><el-option label="A2" value="A2" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="在岗" value="在岗" /><el-option label="休假" value="休假" />
          <el-option label="离职" value="离职" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="success" @click="handleAdd">新增驾驶员</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="sex" label="性别">
          <template #default="{ row }">{{ row.sex === 1 ? '男' : '女' }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="licenseNumber" label="驾驶证号" />
        <el-table-column prop="licenseType" label="驾照类型" />
        <el-table-column prop="licenseExpireDate" label="驾照到期">
          <template #default="{ row }">{{ $formatTime(row.licenseExpireDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column label="驾龄">
          <template #default="{ row }">{{ calcDrivingYears(row.entryDate) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '在岗' ? 'success' : (row.status === '离职' ? 'danger' : 'warning')">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑驾驶员' : '新增驾驶员'" width="580px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别"><el-radio-group v-model="form.sex"><el-radio :label="1">男</el-radio><el-radio :label="2">女</el-radio></el-radio-group></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="电话" prop="phone"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="驾驶证号" prop="licenseNumber"><el-input v-model="form.licenseNumber" /></el-form-item></el-col>
          <el-col :span="12">
            <el-form-item label="驾照类型" prop="licenseType">
              <el-select v-model="form.licenseType" style="width:100%">
                <el-option label="C1" value="C1" /><el-option label="C2" value="C2" />
                <el-option label="B1" value="B1" /><el-option label="B2" value="B2" />
                <el-option label="A1" value="A1" /><el-option label="A2" value="A2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="驾照到期">
              <el-date-picker v-model="form.licenseExpireDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期">
              <el-date-picker v-model="form.entryDate" type="date" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="在岗" value="在岗" />
            <el-option label="休假" value="休假" />
            <el-option label="离职" value="离职" />
          </el-select>
        </el-form-item>
        <el-form-item label="驾照照片">
          <el-upload action="/api/file/upload" :headers="uploadHeaders" :show-file-list="false" :on-success="onUpload" accept="image/*">
            <el-button type="primary" size="small">上传照片</el-button>
          </el-upload>
          <el-image v-if="form.licensePhoto" :src="'/api' + form.licensePhoto" style="width:100px; height:80px; margin-top:8px" fit="cover" />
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
import { ref, reactive, onMounted } from 'vue'
import dayjs from 'dayjs'
import { getDriverPage, addDriver, updateDriver, deleteDriver } from '../../api/driver'
import { ElMessage, ElMessageBox } from 'element-plus'

function calcDrivingYears(entryDate) {
  if (!entryDate) return '-'
  const years = dayjs().diff(dayjs(entryDate), 'year')
  return years < 1 ? '不足1年' : years + '年'
}

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref()

const query = reactive({ pageNum: 1, pageSize: 10, name: '', licenseType: '', status: '' })
const form = reactive({ id: null, name: '', sex: 1, phone: '', idCard: '', licenseNumber: '', licenseType: 'C1', licenseExpireDate: '', entryDate: '', status: '在岗', licensePhoto: '' })
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入电话', trigger: 'blur' }],
  licenseNumber: [{ required: true, message: '请输入驾驶证号', trigger: 'blur' }],
  licenseType: [{ required: true, message: '请选择驾照类型', trigger: 'change' }]
}
const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getDriverPage(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

function resetQuery() { query.name = ''; query.licenseType = ''; query.status = ''; query.pageNum = 1; loadData() }

function handleAdd() {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, name: '', sex: 1, phone: '', idCard: '', licenseNumber: '', licenseType: 'C1', licenseExpireDate: '', entryDate: '', status: '在岗', licensePhoto: '' })
}
function handleEdit(row) { isEdit.value = true; dialogVisible.value = true; Object.assign(form, { ...row }) }

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) { await updateDriver(form); ElMessage.success('修改成功') }
  else { await addDriver(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await deleteDriver(row.id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}

function onUpload(res) { if (res.code === 200) { form.licensePhoto = res.data; ElMessage.success('上传成功') } }
</script>
