<template>
  <div class="product-manage">
    <div class="toolbar">
      <el-select v-model="selectedStore" placeholder="选择店铺" @change="fetchProductList" style="width: 200px; margin-right: 10px;">
        <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
      </el-select>
      <el-button type="primary" @click="handleAdd">新增商品</el-button>
    </div>

    <el-table :data="productList" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="商品名称" />
      <el-table-column prop="price" label="价格" width="120">
        <template #default="{ row }">
          ¥{{ row.price.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="storeId" label="店铺ID" width="100" />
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
          <el-button size="small" type="info" @click="viewSpecs(row)">规格</el-button>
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
        @current-change="fetchProductList"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="店铺">
          <el-select v-model="form.storeId" placeholder="选择店铺" style="width: 100%;">
            <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 规格列表对话框 -->
    <el-dialog v-model="specDialogVisible" title="商品规格" width="700px">
      <el-table :data="specifications" border stripe v-loading="specLoading">
        <el-table-column prop="name" label="规格名称" />
        <el-table-column prop="price" label="加价" width="120">
          <template #default="{ row }">
            +¥{{ row.price.toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getProductList, createProduct, updateProduct, deleteProduct } from '@/api/product'
import { getStoreList } from '@/api/store'
import { getSpecificationsByProduct } from '@/api/specification'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const specLoading = ref(false)
const productList = ref([])
const stores = ref([])
const selectedStore = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const specDialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ id: null, name: '', price: 0, storeId: null })
const specifications = ref([])

const fetchProductList = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value }
    if (selectedStore.value) params.storeId = selectedStore.value
    const res = await getProductList(params)
    productList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStores = async () => {
  try {
    const res = await getStoreList({ page: 1, size: 100 })
    stores.value = res.data.list || []
  } catch (error) {
    console.error('获取店铺列表失败:', error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { id: null, name: '', price: 0, storeId: selectedStore.value }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name || !form.value.storeId) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateProduct(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchProductList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('删除成功')
  fetchProductList()
}

const viewSpecs = async (row) => {
  specDialogVisible.value = true
  specLoading.value = true
  try {
    const res = await getSpecificationsByProduct(row.id)
    specifications.value = res.data || []
  } catch (error) {
    console.error('获取规格失败:', error)
  } finally {
    specLoading.value = false
  }
}

onMounted(() => {
  fetchStores()
  fetchProductList()
})
</script>

<style scoped>
.product-manage { padding: 20px; }
.toolbar { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
