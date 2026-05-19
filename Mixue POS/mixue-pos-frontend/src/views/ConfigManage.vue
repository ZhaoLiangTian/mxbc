<template>
  <div class="config-manage">
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">新增配置</el-button>
    </div>

    <el-table :data="configList" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="configKey" label="配置键" />
      <el-table-column prop="configValue" label="配置值" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConfigList, deleteConfig } from '@/api/system'

const loading = ref(false)
const configList = ref([])

const fetchConfigList = async () => {
  loading.value = true
  try {
    const res = await getConfigList({})
    configList.value = res.data || []
  } catch (error) {
    console.error('获取配置列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  ElMessage.info('新增配置功能待实现')
}

const handleEdit = (row) => {
  ElMessage.info('编辑配置功能待实现')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteConfig(row.id)
    ElMessage.success('删除成功')
    fetchConfigList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  fetchConfigList()
})
</script>

<style scoped>
.config-manage {
  padding: 20px;
}

.toolbar {
  margin-bottom: 20px;
}
</style>
