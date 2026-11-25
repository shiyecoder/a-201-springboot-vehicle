<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width: 160px" />
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.plateNumber=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleAdd">新增保险</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="insuranceType" label="保险类型" />
        <el-table-column prop="insuranceCompany" label="保险公司" />
        <el-table-column prop="policyNumber" label="保单号" />
        <el-table-column prop="startDate" label="开始日期">
          <template #default="{ row }">{{ $formatTime(row.startDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="endDate" label="到期日期">
          <template #default="{ row }">{{ $formatTime(row.endDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="premium" label="保费(元)" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '有效' ? 'success' : (row.status === '即将到期' ? 'warning' : 'danger')">{{ row.status }}</el-tag>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑保险' : '新增保险'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="车辆" prop="vehicleId">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width:100%" filterable @change="onVehicleChange" :disabled="isEdit">
            <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.brand" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="保险类型" prop="insuranceType">
          <el-select v-model="form.insuranceType" style="width:100%">
            <el-option label="交强险" value="交强险" /><el-option label="商业险" value="商业险" />
            <el-option label="第三者责任险" value="第三者责任险" /><el-option label="车损险" value="车损险" />
          </el-select>
        </el-form-item>
        <el-form-item label="保险公司"><el-input v-model="form.insuranceCompany" /></el-form-item>
        <el-form-item label="保单号"><el-input v-model="form.policyNumber" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始日期"><el-date-picker v-model="form.startDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到期日期"><el-date-picker v-model="form.endDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="保费(元)"><el-input-number v-model="form.premium" :min="0" :precision="2" style="width:100%" /></el-form-item>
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
import { getInsurancePage, addInsurance, updateInsurance, deleteInsurance } from '../../api/insurance'
import { getVehiclePage } from '../../api/vehicle'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const tableData = ref([])
const total = ref(0)
const formRef = ref()
const vehicles = ref([])

const query = reactive({ pageNum: 1, pageSize: 10, plateNumber: '' })
const form = reactive({ id: null, vehicleId: null, plateNumber: '', insuranceType: '', insuranceCompany: '', policyNumber: '', startDate: '', endDate: '', premium: null })
const rules = {
  vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  insuranceType: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

onMounted(() => { loadData(); loadVehicles() })

async function loadData() {
  loading.value = true
  try {
    const res = await getInsurancePage(query)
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

function handleAdd() {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, vehicleId: null, plateNumber: '', insuranceType: '', insuranceCompany: '', policyNumber: '', startDate: '', endDate: '', premium: null })
}
function handleEdit(row) {
  isEdit.value = true; dialogVisible.value = true
  Object.assign(form, { ...row })
  if (!form.vehicleId && form.plateNumber) {
    const v = vehicles.value.find(v => v.plateNumber === form.plateNumber)
    if (v) form.vehicleId = v.id
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) { await updateInsurance(form); ElMessage.success('修改成功') }
  else { await addInsurance(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await deleteInsurance(row.id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}
</script>
