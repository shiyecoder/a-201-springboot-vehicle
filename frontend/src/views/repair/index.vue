<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width: 160px" />
        <el-select v-model="query.repairType" placeholder="维修类型" clearable style="width: 140px">
          <el-option label="保养" value="保养" /><el-option label="维修" value="维修" />
          <el-option label="事故维修" value="事故维修" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.plateNumber=''; query.repairType=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleAdd">新增维修</el-button>
        <el-button type="warning" @click="handleExport">导出Excel</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="repairType" label="维修类型" />
        <el-table-column prop="description" label="故障描述" show-overflow-tooltip />
        <el-table-column prop="repairShop" label="维修厂" />
        <el-table-column prop="repairDate" label="送修日期">
          <template #default="{ row }">{{ $formatTime(row.repairDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="estimatedCost" label="预估费用(元)" />
        <el-table-column prop="actualCost" label="实际费用(元)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '维修中' ? 'warning' : 'success'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" v-if="row.status === '维修中'" @click="handleComplete(row)">完成维修</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <el-dialog v-model="addDialog" title="新增维修记录" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="车辆" prop="vehicleId">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width:100%" @change="onVehicleChange">
            <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.brand" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维修类型" prop="repairType">
          <el-select v-model="form.repairType" style="width:100%">
            <el-option label="保养" value="保养" /><el-option label="维修" value="维修" /><el-option label="事故维修" value="事故维修" />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="维修厂"><el-input v-model="form.repairShop" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="送修日期"><el-date-picker v-model="form.repairDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预估费用"><el-input-number v-model="form.estimatedCost" :min="0" :precision="2" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="addDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="completeDialog" title="完成维修" width="420px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="完成日期"><el-date-picker v-model="completeForm.actualFinishDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="实际费用"><el-input-number v-model="completeForm.actualCost" :min="0" :precision="2" style="width:100%" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitComplete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRepairPage, addRepair, completeRepair } from '../../api/repair'
import { getVehiclePage } from '../../api/vehicle'
import { exportRepair } from '../../api/export'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const addDialog = ref(false)
const completeDialog = ref(false)
const formRef = ref()
const vehicles = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, plateNumber: '', repairType: '' })
const form = reactive({ vehicleId: null, plateNumber: '', repairType: '', description: '', repairShop: '', repairDate: '', estimatedCost: null })
const completeForm = reactive({ id: null, actualFinishDate: '', actualCost: null })
const rules = {
  vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  repairType: [{ required: true, message: '请选择维修类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入故障描述', trigger: 'blur' }]
}

onMounted(() => { loadData(); loadVehicles() })

async function loadData() {
  loading.value = true
  try {
    const res = await getRepairPage(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

async function loadVehicles() {
  try {
    const res = await getVehiclePage({ pageNum: 1, pageSize: 1000 })
    vehicles.value = res.data.records
  } catch (e) { console.error(e) }
}

function onVehicleChange(id) {
  const v = vehicles.value.find(v => v.id === id)
  if (v) form.plateNumber = v.plateNumber
}

async function handleExport() {
  try {
    const res = await exportRepair()
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '维修记录.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) { ElMessage.error('导出失败') }
}

function handleAdd() {
  addDialog.value = true
  Object.assign(form, { vehicleId: null, plateNumber: '', repairType: '', description: '', repairShop: '', repairDate: '', estimatedCost: null })
}

async function submitAdd() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await addRepair(form); ElMessage.success('新增成功')
  addDialog.value = false; loadData()
}

function handleComplete(row) {
  completeForm.id = row.id; completeForm.actualFinishDate = ''; completeForm.actualCost = null
  completeDialog.value = true
}

async function submitComplete() {
  await completeRepair(completeForm.id, { actualFinishDate: completeForm.actualFinishDate, actualCost: completeForm.actualCost })
  ElMessage.success('维修已完成')
  completeDialog.value = false; loadData()
}
</script>
