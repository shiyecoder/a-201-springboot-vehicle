<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width: 160px" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="未处理" value="未处理" /><el-option label="已处理" value="已处理" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.plateNumber=''; query.status=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleAdd">新增违章</el-button>
        <el-button type="warning" @click="handleExport">导出Excel</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="driverName" label="驾驶员" />
        <el-table-column prop="violationType" label="违章类型" />
        <el-table-column prop="violationTime" label="违章时间">
          <template #default="{ row }">{{ $formatTime(row.violationTime) }}</template>
        </el-table-column>
        <el-table-column prop="violationPlace" label="违章地点" show-overflow-tooltip />
        <el-table-column prop="fineAmount" label="罚款(元)" />
        <el-table-column prop="deductPoints" label="扣分" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '未处理' ? 'danger' : 'success'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" v-if="row.status === '未处理'" @click="handleHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="addDialog" title="新增违章记录" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="车辆" prop="vehicleId">
              <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width:100%" filterable @change="onVehicleChange">
                <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.brand" :value="v.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="驾驶员" prop="driverId">
              <el-select v-model="form.driverId" placeholder="请选择驾驶员" style="width:100%" filterable @change="onDriverChange">
                <el-option v-for="d in drivers" :key="d.id" :label="d.name" :value="d.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="违章类型" prop="violationType">
          <el-select v-model="form.violationType" style="width:100%">
            <el-option label="超速" value="超速" /><el-option label="闯红灯" value="闯红灯" />
            <el-option label="违停" value="违停" /><el-option label="压线" value="压线" /><el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="违章时间"><el-date-picker v-model="form.violationTime" type="datetime" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="违章地点"><el-input v-model="form.violationPlace" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="罚款金额"><el-input-number v-model="form.fineAmount" :min="0" :precision="2" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="扣分"><el-input-number v-model="form.deductPoints" :min="0" :max="12" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="违章描述"><el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入违章描述" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getViolationPage, addViolation, handleViolation } from '../../api/violation'
import { getVehiclePage } from '../../api/vehicle'
import { getDriverPage } from '../../api/driver'
import { exportViolation } from '../../api/export'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const addDialog = ref(false)
const formRef = ref()
const vehicles = ref([])
const drivers = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, plateNumber: '', status: '' })
const form = reactive({ vehicleId: null, plateNumber: '', driverId: null, driverName: '', violationType: '', violationTime: '', violationPlace: '', fineAmount: null, deductPoints: null, description: '' })
const rules = {
  vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  driverId: [{ required: true, message: '请选择驾驶员', trigger: 'change' }],
  violationType: [{ required: true, message: '请选择违章类型', trigger: 'change' }]
}

onMounted(() => { loadData(); loadVehicles(); loadDrivers() })

async function loadData() {
  loading.value = true
  try {
    const res = await getViolationPage(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

async function loadVehicles() {
  try {
    const res = await getVehiclePage({ pageNum: 1, pageSize: 1000 })
    vehicles.value = res.data.records
  } catch (e) { console.error(e) }
}

async function loadDrivers() {
  try {
    const res = await getDriverPage({ pageNum: 1, pageSize: 1000 })
    drivers.value = res.data.records
  } catch (e) { console.error(e) }
}

function onVehicleChange(id) {
  const v = vehicles.value.find(v => v.id === id)
  if (v) form.plateNumber = v.plateNumber
}

function onDriverChange(id) {
  const d = drivers.value.find(d => d.id === id)
  if (d) form.driverName = d.name
}

function handleAdd() {
  addDialog.value = true
  Object.assign(form, { vehicleId: null, plateNumber: '', driverId: null, driverName: '', violationType: '', violationTime: '', violationPlace: '', fineAmount: null, deductPoints: null, description: '' })
}

async function submitAdd() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await addViolation(form); ElMessage.success('新增成功')
  addDialog.value = false; loadData()
}

async function handleExport() {
  try {
    const res = await exportViolation()
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '违章记录.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) { ElMessage.error('导出失败') }
}

function handleHandle(row) {
  ElMessageBox.confirm('确定处理该违章？', '提示', { type: 'warning' }).then(async () => {
    await handleViolation(row.id); ElMessage.success('处理成功'); loadData()
  }).catch(() => {})
}
</script>
