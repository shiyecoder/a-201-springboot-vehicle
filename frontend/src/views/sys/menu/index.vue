<template>
  <div class="page-container">
    <el-card shadow="never">
      <div class="search-bar">
        <el-button type="success" @click="handleAdd(0)">新增菜单</el-button>
      </div>

      <el-table :data="menuTree" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="icon" label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" />
        <el-table-column prop="path" label="路由路径" />
        <el-table-column prop="menuType" label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="success">菜单</el-tag>
            <el-tag v-else type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="visible" label="是否显示">
          <template #default="{ row }">{{ row.visible === 1 ? '显示' : '隐藏' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" v-if="row.menuType !== 'F'" @click="handleAdd(row.id)">新增</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="父级菜单">
          <el-tree-select v-model="form.parentId" :data="menuTreeOptions" :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly placeholder="根菜单" clearable style="width:100%" />
        </el-form-item>
        <el-form-item label="菜单类型">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio><el-radio label="C">菜单</el-radio><el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName"><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item label="图标" v-if="form.menuType !== 'F'"><el-input v-model="form.icon" placeholder="Element Plus图标名" /></el-form-item>
        <el-form-item label="路由路径" v-if="form.menuType !== 'F'"><el-input v-model="form.path" /></el-form-item>
        <el-form-item label="权限标识" v-if="form.menuType === 'F'"><el-input v-model="form.perms" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" style="width:100%" /></el-form-item>
        <el-form-item label="是否显示" v-if="form.menuType !== 'F'">
          <el-radio-group v-model="form.visible"><el-radio :label="1">显示</el-radio><el-radio :label="0">隐藏</el-radio></el-radio-group>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { getMenuTree, getAllMenus, addMenu, updateMenu, deleteMenu } from '../../../api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const dialogVisible = ref(false)
const isEdit = ref(false)
const menuTree = ref([])
const formRef = ref()

const form = reactive({ id: null, parentId: 0, menuName: '', icon: '', path: '', perms: '', menuType: 'M', sort: 0, visible: 1 })
const rules = { menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }] }

const menuTreeOptions = computed(() => [{ id: 0, menuName: '根菜单', children: menuTree.value }])

onMounted(() => loadMenuTree())

async function loadMenuTree() {
  try { const res = await getMenuTree(); menuTree.value = res.data } catch (e) { console.error(e) }
}

function handleAdd(parentId) {
  isEdit.value = false; dialogVisible.value = true
  Object.assign(form, { id: null, parentId, menuName: '', icon: '', path: '', perms: '', menuType: 'C', sort: 0, visible: 1 })
}
function handleEdit(row) { isEdit.value = true; dialogVisible.value = true; Object.assign(form, { ...row }) }

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) { await updateMenu(form); ElMessage.success('修改成功') }
  else { await addMenu(form); ElMessage.success('新增成功') }
  dialogVisible.value = false; loadMenuTree()
}

function handleDelete(row) {
  ElMessageBox.confirm('确定删除？子菜单将一并删除', '提示', { type: 'warning' }).then(async () => {
    await deleteMenu(row.id); ElMessage.success('删除成功'); loadMenuTree()
  }).catch(() => {})
}
</script>
