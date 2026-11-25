<template>
  <div class="page-container">
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="loadData">
        <el-tab-pane label="待审批" name="pending" />
        <el-tab-pane label="已审批" name="approved" />
      </el-tabs>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="applyUserName" label="申请人" />
        <el-table-column prop="reason" label="用车事由" show-overflow-tooltip />
        <el-table-column prop="destination" label="目的地" />
        <el-table-column prop="startTime" label="开始时间">
          <template #default="{ row }">{{ $formatTime(row.startTime) }}</template>
        </el-table-column>
        <el-table-column prop="expectedEndTime" label="预计结束时间">
          <template #default="{ row }">{{ $formatTime(row.expectedEndTime) }}</template>
        </el-table-column>
        <el-table-column prop="passengerCount" label="人数" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === '待审批' ? 'warning' : (row.status === '已通过' ? 'success' : 'danger')">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <template v-if="row.status === '待审批'">
              <el-button link type="success" @click="handleApprove(row)">通过</el-button>
              <el-button link type="danger" @click="handleReject(row)">驳回</el-button>
            </template>
            <span v-else style="color:#909399">已处理</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination background layout="total, prev, pager, next" :total="total"
          v-model:current-page="pageNum" v-model:page-size="pageSize" @change="loadData" />
      </div>
    </el-card>

    <!-- 审批通过弹窗 -->
    <el-dialog v-model="approveDialog" title="审批通过 - 分配车辆和驾驶员" width="500px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="分配车辆">
          <el-select v-model="approveForm.vehicleId" placeholder="请选择空闲车辆" style="width:100%">
            <el-option v-for="v in idleVehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.brand + ' ' + v.model" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分配驾驶员">
          <el-select v-model="approveForm.driverId" placeholder="请选择驾驶员" style="width:100%">
            <el-option v-for="d in activeDrivers" :key="d.id" :label="d.name + ' - ' + d.phone" :value="d.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialog = false">取消</el-button>
        <el-button type="primary" @click="submitApprove">确定通过</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPendingList, getApprovedList, approveApply, rejectApply } from '../../api/apply'
import { getIdleVehicles } from '../../api/vehicle'
import { getActiveDrivers } from '../../api/driver'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const activeTab = ref('pending')
const pageNum = ref(1)
const pageSize = ref(10)
const approveDialog = ref(false)

const approveForm = reactive({ id: null, vehicleId: null, driverId: null })
const idleVehicles = ref([])
const activeDrivers = ref([])

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    const res = activeTab.value === 'pending'
      ? await getPendingList(params)
      : await getApprovedList(params)
    tableData.value = res.data.records; total.value = res.data.total
  } finally { loading.value = false }
}

async function handleApprove(row) {
  approveForm.id = row.id; approveForm.vehicleId = null; approveForm.driverId = null
  // 加载空闲车辆和可用驾驶员
  try {
    const [vRes, dRes] = await Promise.all([getIdleVehicles(), getActiveDrivers()])
    idleVehicles.value = vRes.data; activeDrivers.value = dRes.data
  } catch (e) { console.error(e) }
  approveDialog.value = true
}

async function submitApprove() {
  if (!approveForm.vehicleId || !approveForm.driverId) {
    ElMessage.warning('请选择车辆和驾驶员')
    return
  }
  await approveApply(approveForm.id, { vehicleId: approveForm.vehicleId, driverId: approveForm.driverId })
  ElMessage.success('审批通过')
  approveDialog.value = false; loadData()
}

function handleReject(row) {
  ElMessageBox.prompt('请输入驳回原因', '驳回申请', { confirmButtonText: '确定', cancelButtonText: '取消', inputType: 'textarea' })
    .then(async ({ value }) => {
      await rejectApply(row.id, { rejectReason: value })
      ElMessage.success('已驳回'); loadData()
    }).catch(() => {})
}
</script>
