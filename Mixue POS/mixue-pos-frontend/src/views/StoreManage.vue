<template>
  <div class="store-manage">
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">新增店铺</el-button>
      <el-button @click="showNearbyDialog">附近店铺搜索</el-button>
    </div>

    <el-table :data="storeList" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="店铺名称" />
      <el-table-column prop="latitude" label="纬度" width="120" />
      <el-table-column prop="longitude" label="经度" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchStoreList"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑店铺' : '新增店铺'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="店铺名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input v-model="form.latitude" placeholder="例如: 39.9042" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input v-model="form.longitude" placeholder="例如: 116.4074" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 附近店铺搜索对话框 -->
    <el-dialog v-model="nearbyDialogVisible" title="附近店铺搜索" width="600px">
      <el-form :model="nearbyForm" label-width="100px">
        <el-form-item label="纬度">
          <el-input v-model="nearbyForm.latitude" placeholder="例如: 39.9042" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input v-model="nearbyForm.longitude" placeholder="例如: 116.4074" />
        </el-form-item>
        <el-form-item label="搜索半径(米)">
          <el-input v-model.number="nearbyForm.radius" placeholder="默认5000米" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="nearbyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="searchNearby" :loading="searching">搜索</el-button>
      </template>
    </el-dialog>

    <!-- 附近店铺列表 -->
    <el-dialog v-model="nearbyResultVisible" title="附近店铺列表" width="800px">
      <el-table :data="nearbyStores" border>
        <el-table-column prop="name" label="店铺名称" />
        <el-table-column prop="latitude" label="纬度" width="100" />
        <el-table-column prop="longitude" label="经度" width="100" />
        <el-table-column label="距离(米)" width="120">
          <template #default="{ row }">
            {{ Math.round(row.distance) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStoreList, createStore, updateStore, deleteStore, toggleStoreStatus, getNearbyStores } from '@/api/store'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const searching = ref(false)
const storeList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const nearbyDialogVisible = ref(false)
const nearbyResultVisible = ref(false)
const isEdit = ref(false)
const form = ref({ id: null, name: '', latitude: '', longitude: '' })
const nearbyForm = ref({ latitude: '', longitude: '', radius: 5000 })
const nearbyStores = ref([])

const fetchStoreList = async () => {
  loading.value = true
  try {
    const res = await getStoreList({ page: currentPage.value, size: pageSize.value })
    storeList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取店铺列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { id: null, name: '', latitude: '', longitude: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name) {
    ElMessage.warning('请输入店铺名称')
    return
  }
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateStore(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createStore(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchStoreList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await toggleStoreStatus(row.id, { status: newStatus })
  ElMessage.success('状态已更新')
  fetchStoreList()
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该店铺吗？', '提示', { type: 'warning' })
  await deleteStore(row.id)
  ElMessage.success('删除成功')
  fetchStoreList()
}

const showNearbyDialog = () => {
  nearbyDialogVisible.value = true
}

const searchNearby = async () => {
  if (!nearbyForm.value.latitude || !nearbyForm.value.longitude) {
    ElMessage.warning('请输入经纬度')
    return
  }
  
  searching.value = true
  try {
    const res = await getNearbyStores(nearbyForm.value)
    nearbyStores.value = res.data || []
    nearbyDialogVisible.value = false
    nearbyResultVisible.value = true
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    searching.value = false
  }
}

onMounted(() => {
  fetchStoreList()
})
</script>

<style scoped>
.store-manage { padding: 20px; }
.toolbar { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
