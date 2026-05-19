<template>
  <div class="log-manage">
    <el-table :data="logList" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="operation" label="操作内容" />
      <el-table-column prop="ip" label="IP地址" width="150" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="180" />
    </el-table>

    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      @current-change="fetchLogList"
      @size-change="fetchLogList"
      layout="total, sizes, prev, pager, next, jumper"
      style="margin-top: 20px; justify-content: flex-end;"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getLogList } from '@/api/system'

const loading = ref(false)
const logList = ref([])
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const fetchLogList = async () => {
  loading.value = true
  try {
    const res = await getLogList({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    logList.value = res.data.records || []
    pagination.value.total = res.data.total || 0
  } catch (error) {
    console.error('获取日志列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchLogList()
})
</script>

<style scoped>
.log-manage {
  padding: 20px;
}
</style>
