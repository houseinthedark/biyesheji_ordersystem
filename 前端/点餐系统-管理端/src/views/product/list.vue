<template>
  <div class="page-container">
    <div class="filter-bar">
      <el-form inline>
        <el-form-item label="分类">
          <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 140px">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="query.name" placeholder="菜品名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.isActive" placeholder="全部" clearable style="width: 120px">
            <el-option :value="true" label="在售" />
            <el-option :value="false" label="下架" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <div class="table-header">
        <span class="title">菜品管理</span>
        <el-button type="primary" @click="openForm()">新增菜品</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="getAssetUrl(row.image)" fit="cover" style="width: 48px; height: 48px; border-radius: 6px" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" min-width="150" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="价格" width="150">
          <template #default="{ row }">
            <span v-if="row.originalPrice !== row.currentPrice" style="text-decoration: line-through; color: #c0c4cc; margin-right: 8px">
              ¥{{ row.originalPrice.toFixed(2) }}
            </span>
            <span style="color: #f56c6c; font-weight: 600">¥{{ row.currentPrice.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch
              :model-value="toBool(row.isActive)"
              @change="(val: boolean) => handleToggle(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="warning" @click="openStockDialog(row)">库存</el-button>
            <el-popconfirm title="确定删除该菜品？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="editId ? '编辑菜品' : '新增菜品'" width="700px" top="5vh">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="菜品名称" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类" prop="categoryId">
              <el-select v-model="form.categoryId" style="width: 100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="菜品图片">
          <ImageUpload v-model="form.image" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="现价" prop="currentPrice">
              <el-input-number v-model="form.currentPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 会员价设置 -->
        <el-form-item label="会员价">
          <el-table :data="form.memberPrices" border size="small" style="width: 100%">
            <el-table-column prop="levelName" label="等级" width="100" />
            <el-table-column label="折扣">
              <template #default="{ row }">
                <el-input-number v-model="row.discount" :min="0" :max="1" :step="0.01" :precision="2" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="折后价" width="100">
              <template #default="{ row }">
                ¥{{ (form.currentPrice * row.discount).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>

        <!-- 规格设置 -->
        <el-form-item label="规格选项">
          <div v-for="(spec, si) in form.specs" :key="si" style="margin-bottom: 8px; width: 100%">
            <el-row :gutter="8" align="middle">
              <el-col :span="6">
                <el-input v-model="spec.name" placeholder="规格名，如：辣度" size="small" />
              </el-col>
              <el-col :span="16">
                <el-tag
                  v-for="(opt, oi) in spec.options"
                  :key="oi"
                  closable
                  size="small"
                  style="margin-right: 4px"
                  @close="spec.options.splice(oi, 1)"
                >{{ opt }}</el-tag>
                <el-input
                  v-model="newSpecOption[si]"
                  placeholder="+ 选项"
                  size="small"
                  style="width: 80px"
                  @keyup.enter="addSpecOption(si)"
                />
              </el-col>
              <el-col :span="2">
                <el-button link type="danger" size="small" @click="form.specs.splice(si, 1)">删除</el-button>
              </el-col>
            </el-row>
          </div>
          <el-button size="small" @click="form.specs.push({ name: '', options: [] })">+ 添加规格</el-button>
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 库存调整弹窗 -->
    <el-dialog v-model="stockVisible" title="调整库存" width="360px">
      <el-form label-width="60px">
        <el-form-item label="库存">
          <el-input-number v-model="stockValue" :min="0" style="width: 200px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStock">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import {
  getCategories,
  getProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  updateStock,
  toggleProductActive,
  type Category,
  type Product,
  type ProductQuery,
} from '@/api/product'
import ImageUpload from '@/components/ImageUpload.vue'
import { getAssetUrl } from '@/utils/assetUrl'

const loading = ref(false)
const submitting = ref(false)
const categories = ref<Category[]>([])
const tableData = ref<Product[]>([])
const total = ref(0)
const formVisible = ref(false)
const stockVisible = ref(false)
const editId = ref('')
const stockId = ref('')
const stockValue = ref(0)
const formRef = ref<FormInstance>()
const newSpecOption = ref<string[]>([])

const query = reactive<ProductQuery>({
  page: 1,
  pageSize: 10,
  categoryId: '',
  name: '',
  isActive: undefined,
})

const form = reactive({
  name: '',
  categoryId: '',
  image: '',
  description: '',
  originalPrice: 0,
  currentPrice: 0,
  memberPrices: [
    { level: 1, levelName: '青铜 Lv1', discount: 1 },
    { level: 2, levelName: '黄金 Lv2', discount: 0.9 },
    { level: 3, levelName: '黑金 Lv3', discount: 0.88 },
  ],
  specs: [] as { name: string; options: string[] }[],
  stock: 999,
  sort: 0,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  originalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }],
  currentPrice: [{ required: true, message: '请输入现价', trigger: 'blur' }],
}

function search() {
  query.page = 1
  loadData()
}

function resetQuery() {
  query.categoryId = ''
  query.name = ''
  query.isActive = undefined
  search()
}

async function loadCategories() {
  categories.value = await getCategories()
}

async function loadData() {
  loading.value = true
  try {
    const res = await getProducts(query)
    tableData.value = (res.list || []).map((item: any) => ({
      ...item,
      isActive: toBool(item?.isActive),
    }))
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function toBool(value: unknown): boolean {
  if (typeof value === 'boolean') return value
  if (typeof value === 'number') return value === 1
  if (typeof value === 'string') return value === '1' || value.toLowerCase() === 'true'
  return false
}

function openForm(row?: Product) {
  editId.value = row?.id || ''
  form.name = row?.name || ''
  form.categoryId = row?.categoryId || ''
  form.image = row?.image || ''
  form.description = row?.description || ''
  form.originalPrice = row?.originalPrice || 0
  form.currentPrice = row?.currentPrice || 0
  form.memberPrices = row?.memberPrices || [
    { level: 1, levelName: '青铜 Lv1', discount: 1 },
    { level: 2, levelName: '黄金 Lv2', discount: 0.9 },
    { level: 3, levelName: '黑金 Lv3', discount: 0.88 },
  ]
  form.specs = normalizeSpecs(row?.specs)
  form.stock = row?.stock ?? 999
  form.sort = row?.sort || 0
  newSpecOption.value = form.specs.map(() => '')
  formVisible.value = true
}

function normalizeSpecs(value: unknown): { name: string; options: string[] }[] {
  if (Array.isArray(value)) return JSON.parse(JSON.stringify(value))
  if (typeof value === 'string') {
    const text = value.trim()
    if (!text) return []
    try {
      const parsed = JSON.parse(text)
      return Array.isArray(parsed) ? parsed : []
    } catch {
      return []
    }
  }
  return []
}

function addSpecOption(si: number) {
  const val = newSpecOption.value[si]?.trim()
  if (val) {
    form.specs[si].options.push(val)
    newSpecOption.value[si] = ''
  }
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editId.value) {
      await updateProduct(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

function openStockDialog(row: Product) {
  stockId.value = row.id
  stockValue.value = row.stock
  stockVisible.value = true
}

async function submitStock() {
  await updateStock(stockId.value, stockValue.value)
  ElMessage.success('库存已更新')
  stockVisible.value = false
  loadData()
}

async function handleToggle(row: Product, val: boolean) {
  await toggleProductActive(row.id, val)
  ElMessage.success(val ? '已上架' : '已下架')
  loadData()
}

async function handleDelete(id: string) {
  await deleteProduct(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadCategories()
  loadData()
})
</script>
