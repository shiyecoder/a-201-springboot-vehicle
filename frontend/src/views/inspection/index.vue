<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width: 160px" />
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.plateNumber=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleAdd">新增年检</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="plateNumber" label="车牌号" />
        <el-table-column prop="inspectionDate" label="年检日期">
          <template #default="{ row }">{{ $formatTime(row.inspectionDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="nextInspectionDate" label="下次年检">
          <template #default="{ row }">{{ $formatTime(row.nextInspectionDate, 'YYYY-MM-DD') }}</template>
        </el-table-column>
        <el-table-column prop="station" label="检测站" />
        <el-table-column prop="cost" label="费用(元)" />
        <el-table-column prop="result" label="结果">
          <template #default="{ row }">
            <el-tag :type="row.result === '合格' ? 'success' : 'danger'">{{ row.result }}</el-tag>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑年检' : '新增年检'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车辆" prop="vehicleId">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width:100%" filterable @change="onVehicleChange" :disabled="isEdit">
            <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.brand" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="年检日期"><el-date-picker v-model="form.inspectionDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次年检"><el-date-picker v-model="form.nextInspectionDate" type="date" style="width:100%" value-format="YYYY-MM-DD" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检测站"><el-input v-model="form.station" /></el-form-item>
        <el-form-item label="费用"><el-input-number v-model="form.cost" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item label="检测结果">
          <el-select v-model="form.result" style="width:100%">
            <el-option label="合格" value="合格" /><el-option label="不合格" value="不合格" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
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
import { getInspectionPage, addInspection, updateInspection, deleteInspection } from '../../api/inspection'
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
const form = reactive({ id: null, vehicleId: null, plateNumber: '', inspectionDate: '', nextInspectionDate: '', station: '', cost: null, result: '合格', remark: '' })
const rules = { vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }] }

onMounted(() => { loadData(); loadVehicles() })

async function loadData() {
  loading.value = true
  try {
    const res = await getInspectionPage(query)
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
  Object.assign(form, { id: null, vehicleId: null, plateNumber: '', inspectionDate: '', nextInspectionDate: '', station: '', cost: null, result: '合格', remark: '' })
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
  if (isEdit.value) { await updateInspection(form); ElMessage.success('修改成功') }
  else { await addInspection(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadData()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => {
    await deleteInspection(row.id); ElMessage.success('删除成功'); loadData()
  }).catch(() => {})
}
</script>
