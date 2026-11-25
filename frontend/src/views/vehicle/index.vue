<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width: 180px" />
        <el-select v-model="query.vehicleType" placeholder="车辆类型" clearable style="width: 150px">
          <el-option label="轿车" value="轿车" />
          <el-option label="SUV" value="SUV" />
          <el-option label="商务车" value="商务车" />
          <el-option label="货车" value="货车" />
          <el-option label="客车" value="客车" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="空闲" value="空闲" />
          <el-option label="出车中" value="出车中" />
          <el-option label="维修中" value="维修中" />
          <el-option label="已报废" value="已报废" />
        </el-select>
        <el-input v-model="query.dept" placeholder="所属部门" clearable style="width: 150px" />
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
        <el-button type="success" @click="handleAdd">新增车辆</el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="brand" label="品牌" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="vehicleType" label="车辆类型" />
        <el-table-column prop="color" label="颜色" />
        <el-table-column prop="seats" label="座位数" />
        <el-table-column prop="purchaseDate" label="购买日期">
          <template #default="{ row }">{{ $formatTime(row.purchaseDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dept" label="所属部门" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            <el-button link type="warning" v-if="row.status !== '已报废'" @click="handleScrap(row)">报废</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑车辆' : '新增车辆'" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="车牌号" prop="plateNumber">
              <el-input v-model="form.plateNumber" placeholder="请输入车牌号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="form.model" placeholder="请输入型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车辆类型" prop="vehicleType">
              <el-select v-model="form.vehicleType" placeholder="请选择" style="width: 100%">
                <el-option label="轿车" value="轿车" />
                <el-option label="SUV" value="SUV" />
                <el-option label="商务车" value="商务车" />
                <el-option label="货车" value="货车" />
                <el-option label="客车" value="客车" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="颜色">
              <el-input v-model="form.color" placeholder="请输入颜色" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="座位数">
              <el-input-number v-model="form.seats" :min="2" :max="60" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="发动机号">
              <el-input v-model="form.engineNumber" placeholder="请输入发动机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="车架号">
              <el-input v-model="form.frameNumber" placeholder="请输入车架号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="购买日期">
              <el-date-picker v-model="form.purchaseDate" type="date" placeholder="选择日期" style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购买价格">
              <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属部门">
              <el-input v-model="form.dept" placeholder="请输入所属部门" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="车辆图片">
          <el-upload action="/api/file/upload" :headers="uploadHeaders" :show-file-list="false" :on-success="handleUploadSuccess" accept="image/*">
            <el-button type="primary" size="small">上传图片</el-button>
          </el-upload>
          <el-image v-if="form.photos" :src="'/api' + form.photos" style="width:100px; height:80px; margin-top:8px" fit="cover" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getVehiclePage, addVehicle, updateVehicle, deleteVehicle, scrapVehicle } from '../../api/vehicle'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref()

const query = reactive({ pageNum: 1, pageSize: 10, plateNumber: '', vehicleType: '', status: '', dept: '' })
const form = reactive({
  id: null, plateNumber: '', brand: '', model: '', vehicleType: '', color: '',
  seats: 5, engineNumber: '', frameNumber: '', purchaseDate: '', purchasePrice: null,
  dept: '', photos: ''
})

const rules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  brand: [{ required: true, message: '请输入品牌', trigger: 'blur' }],
  vehicleType: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

const uploadHeaders = { Authorization: 'Bearer ' + localStorage.getItem('token') }

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const res = await getVehiclePage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  query.plateNumber = ''; query.vehicleType = ''; query.status = ''; query.dept = ''
  query.pageNum = 1; loadData()
}

function statusType(s) {
  const map = { '空闲': 'success', '出车中': 'primary', '维修中': 'warning', '已报废': 'danger' }
  return map[s] || 'info'
}

function handleAdd() {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, plateNumber: '', brand: '', model: '', vehicleType: '', color: '',
    seats: 5, engineNumber: '', frameNumber: '', purchaseDate: '', purchasePrice: null,
    dept: '', photos: '' })
}

function handleEdit(row) {
  isEdit.value = true; dialogVisible.value = true
  Object.assign(form, { ...row })
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateVehicle(form)
      ElMessage.success('修改成功')
    } else {
      await addVehicle(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除该车辆？', '提示', { type: 'warning' }).then(async () => {
    await deleteVehicle(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

function handleScrap(row) {
  ElMessageBox.confirm('确定报废该车辆？此操作不可逆！', '提示', { type: 'warning' }).then(async () => {
    await scrapVehicle(row.id, '正常报废')
    ElMessage.success('报废成功')
    loadData()
  }).catch(() => {})
}

function handleUploadSuccess(res) {
  if (res.code === 200) {
    form.photos = res.data
    ElMessage.success('上传成功')
  }
}
</script>
