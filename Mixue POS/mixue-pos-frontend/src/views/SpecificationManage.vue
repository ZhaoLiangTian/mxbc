<template>
  <div class="specification-manage">
    <div class="toolbar">
      <el-select v-model="selectedProduct" placeholder="选择商品" @change="fetchSpecificationList" style="width: 200px; margin-right: 10px;">
        <el-option v-for="product in products" :key="product.id" :label="product.name" :value="product.id" />
      </el-select>
      <el-button type="primary" @click="handleAdd">新增规格</el-button>
    </div>

    <el-table :data="specificationList" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="规格名称" />
      <el-table-column prop="price" label="价格" width="120">
        <template #default="{ row }">
          ¥{{ row.price.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="productId" label="商品ID" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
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
        @current-change="fetchSpecificationList"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑规格' : '新增规格'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品">
          <el-select v-model="form.productId" placeholder="选择商品" style="width: 100%;">
            <el-option v-for="product in products" :key="product.id" :label="product.name" :value="product.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="规格名称">
          <el-input v-model="form.name" placeholder="例如：中杯、大杯" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSpecificationList, createSpecification, updateSpecification, deleteSpecification } from '@/api/specification'
import { getProductList } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const specificationList = ref([])
const products = ref([])
const selectedProduct = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ id: null, name: '', price: 0, productId: null })

const fetchSpecificationList = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value }
    if (selectedProduct.value) params.productId = selectedProduct.value
    const res = await getSpecificationList(params)
    specificationList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取规格列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchProducts = async () => {
  try {
    const res = await getProductList({ page: 1, size: 100 })
    products.value = res.data.list || []
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.value = { id: null, name: '', price: 0, productId: selectedProduct.value }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.name || !form.value.productId) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateSpecification(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createSpecification(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchSpecificationList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该规格吗？', '提示', { type: 'warning' })
  await deleteSpecification(row.id)
  ElMessage.success('删除成功')
  fetchSpecificationList()
}

onMounted(() => {
  fetchProducts()
  fetchSpecificationList()
})
</script>

<style scoped>
.specification-manage { padding: 20px; }
.toolbar { margin-bottom: 20px; }
.pagination { margin-top: 20px; display: flex; justify-content: center; }
</style>
