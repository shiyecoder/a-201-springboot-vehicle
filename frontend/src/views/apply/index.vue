<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 130px">
          <el-option label="待审批" value="待审批" />
          <el-option label="已通过" value="已通过" />
          <el-option label="已驳回" value="已驳回" />
          <el-option label="已完成" value="已完成" />
          <el-option label="已取消" value="已取消" />
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="query.status=''; query.pageNum=1; loadData()">重置</el-button>
        <el-button type="success" @click="handleApply">提交申请</el-button>
        <el-button type="warning" @click="handleExport">导出Excel</el-button>
      </div>
    </el-card>

    <el-card shadow="never" style="margin-top: 12px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="applyUserName" label="申请人" />
        <el-table-column prop="reason" label="用车事由" show-overflow-tooltip />
        <el-table-column prop="departure" label="出发地" />
        <el-table-column prop="destination" label="目的地" />
        <el-table-column prop="startTime" label="开始时间">
          <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="expectedEndTime" label="预计结束时间">
          <template #default="{ row }">{{ $formatTime(row.expectedEndTime) }}</template>
        </el-table-column>
        <el-table-column prop="passengerCount" label="乘车人数" />
        <el-table-column prop="plateNumber" label="分配车辆" />
        <el-table-column prop="driverName" label="分配驾驶员" />
        <el-table-column prop="status" label="状态" min-width="140">
          <template #default="{ row }">
            <el-tag :type="applyStatusType(row.status)">{{ row.status }}</el-tag>
            <el-tooltip v-if="row.status === '已驳回' && row.rejectReason" :content="row.rejectReason" placement="top">
              <span style="margin-left:4px;color:#f56c6c;cursor:pointer;font-size:12px">[原因]</span>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间">
          <template #default="{ row }">{{ $formatTime(row.applyTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="warning" v-if="row.status === '待审批'" @click="handleCancel(row)">取消</el-button>
            <el-button link type="success" v-if="row.status === '已通过'" @click="handleReturn(row)">归还</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
          v-model:current-page="query.pageNum" v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]" @change="loadData" />
      </div>
    </el-card>

    <!-- 申请弹窗 -->
    <el-dialog v-model="applyDialog" title="提交用车申请" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用车事由" prop="reason"><el-input v-model="form.reason" type="textarea" :rows="2" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="出发地" prop="departure"><el-input v-model="form.departure" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目的地" prop="destination"><el-input v-model="form.destination" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="expectedEndTime">
              <el-date-picker v-model="form.expectedEndTime" type="datetime" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="乘车人数"><el-input-number v-model="form.passengerCount" :min="1" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="applyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitApplyForm">提交</el-button>
      </template>
    </el-dialog>

    <!-- 归还弹窗 -->
    <el-dialog v-model="returnDialog" title="归还车辆" width="420px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="实际结束">
          <el-date-picker v-model="returnForm.actualEndTime" type="datetime" style="width:100%" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="行驶里程">
          <el-input-number v-model="returnForm.mileage" :min="0" :precision="1" style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="returnDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReturn">确定归还</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getMyApply, getApplyPage, submitApply, cancelApply, returnVehicle } from '../../api/apply'
import { exportApply } from '../../api/export'
import { useUserStore } from '../../store/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => {
  const roles = userStore.userInfo?.roles || []
  return roles.includes('admin') || roles.includes('vehicle_admin')
})

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const applyDialog = ref(false)
const returnDialog = ref(false)
const formRef = ref()

const query = reactive({ pageNum: 1, pageSize: 10, status: '' })
const form = reactive({ reason: '', departure: '', destination: '', startTime: '', expectedEndTime: '', passengerCount: 1, remark: '' })
const returnForm = reactive({ id: null, actualEndTime: '', mileage: 0 })

const rules = {
  reason: [{ required: true, message: '请输入用车事由', trigger: 'blur' }],
  departure: [{ required: true, message: '请输入出发地', trigger: 'blur' }],
  destination: [{ required: true, message: '请输入目的地', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  expectedEndTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

onMounted(() => loadData())

function applyStatusType(s) {
  const map = { '待审批': 'warning', '已通过': 'success', '已驳回': 'danger', '已完成': 'info', '已取消': 'info' }
  return map[s] || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res = isAdmin.value ? await getApplyPage(query) : await getMyApply(query)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

function handleApply() {
  applyDialog.value = true
  Object.assign(form, { reason: '', departure: '', destination: '', startTime: '', expectedEndTime: '', passengerCount: 1, remark: '' })
}

async function submitApplyForm() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await submitApply(form)
  ElMessage.success('申请已提交')
  applyDialog.value = false; loadData()
}

function handleCancel(row) {
  ElMessageBox.confirm('确定取消该申请？', '提示', { type: 'warning' }).then(async () => {
    await cancelApply(row.id); ElMessage.success('已取消'); loadData()
  }).catch(() => {})
}

function handleReturn(row) {
  returnForm.id = row.id; returnForm.actualEndTime = ''; returnForm.mileage = 0
  returnDialog.value = true
}

async function handleExport() {
  try {
    const res = await exportApply({ status: query.status })
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '用车记录.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) { ElMessage.error('导出失败') }
}

async function submitReturn() {
  await returnVehicle(returnForm.id, { actualEndTime: returnForm.actualEndTime, mileage: returnForm.mileage })
  ElMessage.success('归还成功')
  returnDialog.value = false; loadData()
}
</script>
