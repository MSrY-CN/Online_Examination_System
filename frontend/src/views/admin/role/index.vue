<template>
  <div class="role-manage">
    <el-card>
      <el-button type="success" icon="Plus" @click="openDialog(null)">新增角色</el-button>
      <el-table :data="roleList" stripe style="margin-top: 16px">
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleKey" label="角色标识" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" icon="Edit" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="form.roleKey" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" />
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
import { ref, onMounted } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole } from '@/api/role'
import { ElMessage } from 'element-plus'
import { requiredRule } from '@/utils/validate'

const roleList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref()
const form = ref({ id: null, roleName: '', roleKey: '', description: '' })

const formRules = {
  roleName: requiredRule('请输入角色名称'),
  roleKey: requiredRule('请输入角色标识')
}

const loadData = async () => {
  const res = await getRoleList()
  roleList.value = res.data
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑角色'
    form.value = { ...row }
  } else {
    dialogTitle.value = '新增角色'
    form.value = { id: null, roleName: '', roleKey: '', description: '' }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.value.id) {
    await updateRole(form.value.id, form.value)
    ElMessage.success('修改成功')
  } else {
    await addRole(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteRole(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => loadData())
</script>