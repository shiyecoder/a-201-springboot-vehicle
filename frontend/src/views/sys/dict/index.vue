<template>
  <div class="page-container">
    <el-row :gutter="16">
      <!-- 字典类型列表 -->
      <el-col :span="10">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex; justify-content:space-between; align-items:center">
              <span>字典类型</span>
              <el-button type="primary" size="small" @click="handleAddType">新增</el-button>
            </div>
          </template>
          <el-table :data="typeList" v-loading="typeLoading" highlight-current-row @current-change="onTypeSelect" stripe>
            <el-table-column prop="dictName" label="字典名称" />
            <el-table-column prop="dictType" label="字典类型" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click.stop="handleEditType(row)">编辑</el-button>
                <el-button link type="danger" @click.stop="handleDeleteType(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination small background layout="prev, pager, next" :total="typeTotal"
              v-model:current-page="typeQuery.pageNum" v-model:page-size="typeQuery.pageSize" @change="loadTypes" />
          </div>
        </el-card>
      </el-col>

      <!-- 字典数据列表 -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex; justify-content:space-between; align-items:center">
              <span>字典数据 {{ currentType ? '- ' + currentType.dictName : '' }}</span>
              <el-button type="primary" size="small" :disabled="!currentType" @click="handleAddData">新增</el-button>
            </div>
          </template>
          <el-table :data="dataList" v-loading="dataLoading" stripe>
            <el-table-column prop="dictLabel" label="字典标签" />
            <el-table-column prop="dictValue" label="字典值" />
            <el-table-column prop="sort" label="排序" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEditData(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteData(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 字典类型弹窗 -->
    <el-dialog v-model="typeDialog" :title="typeIsEdit ? '编辑字典类型' : '新增字典类型'" width="420px" destroy-on-close>
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="90px">
        <el-form-item label="字典名称" prop="dictName"><el-input v-model="typeForm.dictName" /></el-form-item>
        <el-form-item label="字典类型" prop="dictType"><el-input v-model="typeForm.dictType" :disabled="typeIsEdit" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="typeForm.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialog = false">取消</el-button>
        <el-button type="primary" @click="submitType">确定</el-button>
      </template>
    </el-dialog>

    <!-- 字典数据弹窗 -->
    <el-dialog v-model="dataDialog" :title="dataIsEdit ? '编辑字典数据' : '新增字典数据'" width="420px" destroy-on-close>
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="80px">
        <el-form-item label="标签" prop="dictLabel"><el-input v-model="dataForm.dictLabel" /></el-form-item>
        <el-form-item label="值" prop="dictValue"><el-input v-model="dataForm.dictValue" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="dataForm.sort" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dataForm.status"><el-radio :label="1">启用</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialog = false">取消</el-button>
        <el-button type="primary" @click="submitData">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDictTypePage, addDictType, updateDictType, deleteDictType, getDictDataByType, addDictData, updateDictData, deleteDictData } from '../../../api/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

const typeLoading = ref(false)
const dataLoading = ref(false)
const typeList = ref([])
const dataList = ref([])
const typeTotal = ref(0)
const currentType = ref(null)
const typeDialog = ref(false)
const dataDialog = ref(false)
const typeIsEdit = ref(false)
const dataIsEdit = ref(false)
const typeFormRef = ref()
const dataFormRef = ref()

const typeQuery = reactive({ pageNum: 1, pageSize: 10 })
const typeForm = reactive({ id: null, dictName: '', dictType: '', remark: '' })
const dataForm = reactive({ id: null, dictType: '', dictLabel: '', dictValue: '', sort: 0, status: 1 })
const typeRules = { dictName: [{ required: true, message: '请输入', trigger: 'blur' }], dictType: [{ required: true, message: '请输入', trigger: 'blur' }] }
const dataRules = { dictLabel: [{ required: true, message: '请输入', trigger: 'blur' }], dictValue: [{ required: true, message: '请输入', trigger: 'blur' }] }

onMounted(() => loadTypes())

async function loadTypes() {
  typeLoading.value = true
  try { const res = await getDictTypePage(typeQuery); typeList.value = res.data.records; typeTotal.value = res.data.total } finally { typeLoading.value = false }
}

async function onTypeSelect(row) {
  currentType.value = row
  if (row) {
    dataLoading.value = true
    try { const res = await getDictDataByType(row.dictType); dataList.value = res.data } finally { dataLoading.value = false }
  } else { dataList.value = [] }
}

function handleAddType() { typeIsEdit.value = false; typeDialog.value = true; Object.assign(typeForm, { id: null, dictName: '', dictType: '', remark: '' }) }
function handleEditType(row) { typeIsEdit.value = true; typeDialog.value = true; Object.assign(typeForm, { ...row }) }
async function submitType() {
  const valid = await typeFormRef.value.validate().catch(() => false); if (!valid) return
  if (typeIsEdit.value) { await updateDictType(typeForm); ElMessage.success('修改成功') } else { await addDictType(typeForm); ElMessage.success('新增成功') }
  typeDialog.value = false; loadTypes()
}
function handleDeleteType(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => { await deleteDictType(row.id); ElMessage.success('删除成功'); loadTypes(); if (currentType.value?.id === row.id) { currentType.value = null; dataList.value = [] } }).catch(() => {})
}

function handleAddData() { dataIsEdit.value = false; dataDialog.value = true; Object.assign(dataForm, { id: null, dictType: currentType.value.dictType, dictLabel: '', dictValue: '', sort: 0, status: 1 }) }
function handleEditData(row) { dataIsEdit.value = true; dataDialog.value = true; Object.assign(dataForm, { ...row }) }
async function submitData() {
  const valid = await dataFormRef.value.validate().catch(() => false); if (!valid) return
  if (dataIsEdit.value) { await updateDictData(dataForm); ElMessage.success('修改成功') } else { await addDictData(dataForm); ElMessage.success('新增成功') }
  dataDialog.value = false; onTypeSelect(currentType.value)
}
function handleDeleteData(row) {
  ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' }).then(async () => { await deleteDictData(row.id); ElMessage.success('删除成功'); onTypeSelect(currentType.value) }).catch(() => {})
}
</script>
