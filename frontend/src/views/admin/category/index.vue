<template>
  <div class="category-manage">
    <el-card>
      <el-button type="success" icon="Plus" @click="openDialog(null)">新增分类</el-button>
      <el-tree :data="treeData" :props="treeProps" node-key="id" default-expand-all style="margin-top: 16px">
        <template #default="{ node, data }">
          <span class="tree-node">
            <span>{{ node.label }}</span>
            <span class="tree-actions">
              <el-button size="small" icon="Edit" @click.stop="openDialog(data)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="handleDelete(data.id)">
                <template #reference>
                  <el-button size="small" type="danger" icon="Delete">删除</el-button>
                </template>
              </el-popconfirm>
            </span>
          </span>
        </template>
      </el-tree>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form ref="formRef" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="父级分类" prop="parentId">
          <el-tree-select v-model="form.parentId" :data="treeData" :props="treeProps" check-strictly placeholder="顶级分类" clearable />
        </el-form-item>
        <el-form-item label="排序号" prop="sort">
          <el-input-number v-model="form.sort" :min="0" />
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
import { getCategoryTree, addCategory, updateCategory, deleteCategory } from '@/api/category'
import { ElMessage } from 'element-plus'
import { requiredRule } from '@/utils/validate'

const treeData = ref([])
const treeProps = { children: 'children', label: 'name' }

const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const formRef = ref()
const form = ref({ id: null, name: '', parentId: 0, sort: 0 })

const formRules = { name: requiredRule('请输入分类名称') }

const loadData = async () => {
  const res = await getCategoryTree()
  treeData.value = res.data
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑分类'
    form.value = { ...row }
  } else {
    dialogTitle.value = '新增分类'
    form.value = { id: null, name: '', parentId: 0, sort: 0 }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (form.value.id) {
    await updateCategory(form.value.id, form.value)
    ElMessage.success('修改成功')
  } else {
    await addCategory(form.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await deleteCategory(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => loadData())
</script>

<style scoped>
.tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}
.tree-actions {
  display: flex;
  gap: 4px;
}
</style>