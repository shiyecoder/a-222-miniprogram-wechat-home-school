<template>
  <div class="page-container">
    <!-- 搜索表单 -->
    <el-form :inline="true" :model="queryForm" class="search-form">
      <el-form-item label="角色名称">
        <el-input v-model="queryForm.roleName" placeholder="请输入角色名称" clearable />
      </el-form-item>
      <el-form-item label="角色编码">
        <el-input v-model="queryForm.roleCode" placeholder="请输入角色编码" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    
    <!-- 工具栏 -->
    <div class="table-toolbar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增角色
      </el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="roleName" label="角色名称" width="150" />
      <el-table-column prop="roleCode" label="角色编码" width="150" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleAssignMenu(row)">分配菜单</el-button>
          <el-button link type="danger" @click="handleDelete(row)" v-if="row.id > 1">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色编码" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 分配菜单弹窗 -->
    <el-dialog v-model="menuDialogVisible" title="分配菜单" width="700px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="Web端菜单" name="web">
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            show-checkbox
            node-key="id"
            :default-checked-keys="checkedMenuIds"
            :props="{ label: 'menuName', children: 'children' }"
          />
        </el-tab-pane>
        <el-tab-pane label="小程序菜单" name="mini">
          <el-tree
            ref="miniMenuTreeRef"
            :data="miniMenuTree"
            show-checkbox
            node-key="id"
            :default-checked-keys="checkedMiniMenuIds"
            :props="{ label: 'menuName', children: 'children' }"
          />
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageRole, addRole, updateRole, deleteRole, getRoleMenus, getRoleMiniMenus, getMenuTree, getMiniMenuTree } from '@/api/system'
import { formatDateTime } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const menuDialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref()
const menuTreeRef = ref()
const miniMenuTreeRef = ref()
const activeTab = ref('web')
const menuTree = ref([])
const miniMenuTree = ref([])
const checkedMenuIds = ref([])
const checkedMiniMenuIds = ref([])
const currentRoleId = ref(null)

const queryForm = reactive({ roleName: '', roleCode: '' })
const pagination = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, roleName: '', roleCode: '', description: '', status: 1 })

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await pageRole({ current: pagination.current, size: pagination.size, ...queryForm })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => { pagination.current = 1; loadData() }
const resetQuery = () => { queryForm.roleName = ''; queryForm.roleCode = ''; handleQuery() }

const handleAdd = () => {
  dialogTitle.value = '新增角色'
  Object.assign(form, { id: null, roleName: '', roleCode: '', description: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  if (form.id) {
    await updateRole(form)
    ElMessage.success('修改成功')
  } else {
    await addRole(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      loadData()
    })
}

const handleAssignMenu = async (row) => {
  currentRoleId.value = row.id
  activeTab.value = 'web'
  
  // 加载菜单树
  const [menuRes, miniMenuRes, roleMenuRes, roleMiniMenuRes] = await Promise.all([
    getMenuTree(),
    getMiniMenuTree(),
    getRoleMenus(row.id),
    getRoleMiniMenus(row.id)
  ])
  
  menuTree.value = menuRes.data
  miniMenuTree.value = miniMenuRes.data
  checkedMenuIds.value = roleMenuRes.data || []
  checkedMiniMenuIds.value = roleMiniMenuRes.data || []
  
  menuDialogVisible.value = true
}

const handleSaveMenus = async () => {
  const menuIds = menuTreeRef.value?.getCheckedKeys() || []
  const miniMenuIds = miniMenuTreeRef.value?.getCheckedKeys() || []
  
  await updateRole({ id: currentRoleId.value }, menuIds, miniMenuIds)
  ElMessage.success('菜单分配成功')
  menuDialogVisible.value = false
}

onMounted(() => loadData())
</script>









