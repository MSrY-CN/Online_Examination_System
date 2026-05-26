<template>
  <el-pagination
    v-model:current-page="currentPage"
    v-model:page-size="currentPageSize"
    :page-sizes="[10, 20, 50, 100]"
    :total="normalizedTotal"
    layout="total, sizes, prev, pager, next, jumper"
    @size-change="handleSizeChange"
    @current-change="handleCurrentChange"
  />
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  total: { type: [Number, String], default: 0 },
  pageNum: { type: [Number, String], default: 1 },
  pageSize: { type: [Number, String], default: 10 }
})

const emit = defineEmits(['change'])

const toPositiveNumber = (value, fallback) => {
  const numberValue = Number(value)
  return Number.isFinite(numberValue) && numberValue > 0 ? numberValue : fallback
}

const normalizedTotal = computed(() => {
  const numberValue = Number(props.total)
  return Number.isFinite(numberValue) && numberValue >= 0 ? numberValue : 0
})

const currentPage = ref(toPositiveNumber(props.pageNum, 1))
const currentPageSize = ref(toPositiveNumber(props.pageSize, 10))

watch(() => props.pageNum, (val) => { currentPage.value = toPositiveNumber(val, 1) })
watch(() => props.pageSize, (val) => { currentPageSize.value = toPositiveNumber(val, 10) })

const handleSizeChange = (size) => {
  currentPage.value = 1
  emit('change', { pageNum: 1, pageSize: size })
}

const handleCurrentChange = (page) => {
  emit('change', { pageNum: page, pageSize: toPositiveNumber(currentPageSize.value, 10) })
}
</script>
