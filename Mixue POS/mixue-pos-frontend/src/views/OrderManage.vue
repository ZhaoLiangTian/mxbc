<template>
  <div class="order-manage">
    <div class="toolbar">
      <el-select v-model="selectedStatus" placeholder="订单状态" @change="fetchOrderList" style="width: 150px; margin-right: 10px;">
        <el-option label="全部" :value="null" />
        <el-option label="待支付" :value="0" />
        <el-option label="已支付" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      <el-input v-model="searchKeyword" placeholder="搜索订单号" @keyup.enter="fetchOrderList" style="width: 200px; margin-right: 10px;" clearable />
      <el-button @click="fetchOrderList">查询</el-button>
    </div>

    <el-table :data="orderList" border stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="storeId" label="店铺ID" width="100" />
      <el-table-column prop="totalAmount" label="总金额" width="120">
        <template #default="{ row }">
          ¥{{ row.totalAmount.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" size="small" type="success" @click="handlePay(row)">支付</el-button>
          <el-button v-if="row.status === 1" size="small" type="primary" @click="handleComplete(row)">完成</el-button>
          <el-button v-if="row.status === 0 || row.status === 1" size="small" type="warning" @click="handleCancel(row)">取消</el-button>
          <el-button size="small" @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchOrderList"
      />
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ currentOrder?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentOrder?.userId }}</el-descriptions-item>
        <el-descriptions-item label="店铺ID">{{ currentOrder?.storeId }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder?.totalAmount.toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder?.status)">
            {{ getStatusText(currentOrder?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder?.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrderList, updateOrderStatus, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const orderList = ref([])
const selectedStatus = ref(null)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '已支付', type: 'success' },
  2: { text: '已完成', type: 'info' },
  3: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const fetchOrderList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: selectedStatus.value,
      keyword: searchKeyword.value
    }
    const res = await getOrderList(params)
    orderList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handlePay = async (row) => {
  await ElMessageBox.confirm('确认支付该订单？', '提示', { type: 'info' })
  await updateOrderStatus(row.id, { status: 1 })
  ElMessage.success('支付成功')
  fetchOrderList()
}

const handleComplete = async (row) => {
  await ElMessageBox.confirm('确认完成该订单？', '提示', { type: 'info' })
  await updateOrderStatus(row.id, { status: 2 })
  ElMessage.success('订单已完成')
  fetchOrderList()
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('订单已取消')
  fetchOrderList()
}

const handleDetail = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  fetchOrderList()
})
</script>

<style scoped>
.order-manage { padding: 20px; }
.toolbar { margin-bottom: 20px; display: flex; gap: 10px; }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
