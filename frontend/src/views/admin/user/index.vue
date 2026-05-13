<template>
  <div class="user-manage">
    <el-card>
      <div class="search-bar">
        <el-input v-model="searchForm.username" placeholder="用户名" clearable style="width: 200px" />
        <el-select v-model="searchForm.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" icon="Search" @click="loadData">搜索</el-button>
        <el-button type="success" icon="Plus" @click="openDialog(null)">新增</el-button>
      </div>
      <el-table :data="userList" stripe style="margin-top: 16px">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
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
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="handlePageChange" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" />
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
import { getUserList, addUser, updateUser, deleteUser, updateUserStatus } from '@/api/user'
import { ElMessage } from 'element-plus'
import { usernameRule, emailRule, phoneRule, requiredRule } from '@/utils/validate'
import Pagination from '@/components/Pagination.vue'

const userList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchForm = ref({ username: '', status: '' })

const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const formRef = ref()
const form = ref({ id: null, username: '', realName: '', email: '', phone: '', password: '' })

const formRules = {
  username: usernameRule,
  realName: requiredRule('请输入真实姓名'),
  email: emailRule,
  phone: phoneRule,
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const loadData = async () => {
  const res = await getUserList({ pageNum: pageNum.value, pageSize: pageSize.value, ...searchForm.value })
  userList.value = res.data.list
  total.value = res.data.total
}

const handlePageChange = ({ pageNum: p, pageSize: s }) => {
  pageNum.value = p
  pageSize.value = s
  loadData()
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑用户'
    form.value = { ...row }
  } else {
    dialogTitle.value = '新增用户'
    form.value = { id: null, username: '', realName: '', email: '', phone: '', password: '' }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.value.id) {
    await updateUser(form.value.id, form.value)
    ElMessage.success('修改成功')
  } else {
    await addUser(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteUser(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleStatusChange = async (row) => {
  await updateUserStatus(row.id, { status: row.status })
  ElMessage.success('状态更新成功')
}

onMounted(() => loadData())
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>