<template>
  <div class="page-container">
    <el-tabs v-model="activeTab">
      <!-- 商品管理 -->
      <el-tab-pane label="商品管理" name="products">
        <div class="table-card">
          <div class="table-header">
            <span class="title">积分商城商品</span>
            <el-button type="primary" @click="openProductForm()">新增商品</el-button>
          </div>
          <el-table :data="products" v-loading="prodLoading" stripe>
            <el-table-column label="图片" width="80">
              <template #default="{ row }">
                <el-image :src="getAssetUrl(row.image)" fit="cover" style="width: 48px; height: 48px; border-radius: 6px" />
              </template>
            </el-table-column>
            <el-table-column prop="name" label="名称" width="180" />
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.type === 'coupon' ? 'warning' : 'success'" size="small">
                  {{ row.type === 'coupon' ? '虚拟券' : '实物' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="关联对象" width="180">
              <template #default="{ row }">
                <span v-if="row.type === 'coupon'">优惠券ID: {{ row.relatedCouponId || '-' }}</span>
                <span v-else>商品ID: {{ row.relatedProductId || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="兑换价格" width="160">
              <template #default="{ row }">
                <span style="color: #e6a23c; font-weight: 600">{{ row.pointsPrice }}积分</span>
                <span v-if="row.cashPrice > 0"> + ¥{{ row.cashPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column label="原价" width="80">
              <template #default="{ row }">
                <span style="text-decoration: line-through; color: #c0c4cc">¥{{ row.originalPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="80" />
            <el-table-column prop="limitPerUser" label="限购" width="80" />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
                  {{ row.isActive ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openProductForm(row)">编辑</el-button>
                <el-popconfirm title="确定删除？" @confirm="handleDeleteProduct(row.id)">
                  <template #reference>
                    <el-button link type="danger">删除</el-button>
                  </template>
                </el-popconfirm>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="prodQuery.page"
            v-model:page-size="prodQuery.pageSize"
            :total="prodTotal"
            layout="total, prev, pager, next"
            style="margin-top: 16px; justify-content: flex-end"
            @current-change="loadProducts"
          />
        </div>
      </el-tab-pane>

      <!-- 兑换记录 -->
      <el-tab-pane label="兑换记录" name="records">
        <div class="table-card">
          <el-table :data="records" v-loading="recLoading" stripe>
            <el-table-column prop="userName" label="用户" width="120" />
            <el-table-column prop="userPhone" label="手机号" width="130" />
            <el-table-column prop="productName" label="商品" width="200" />
            <el-table-column label="兑换价格" width="160">
              <template #default="{ row }">
                {{ row.pointsPrice }}积分<span v-if="row.cashPrice"> + ¥{{ row.cashPrice }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'completed' ? 'success' : row.status === 'shipped' ? '' : 'warning'" size="small">
                  {{ recStatusMap[row.status] }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="trackingNo" label="物流单号" width="160" />
            <el-table-column label="时间" width="170">
              <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 'pending'"
                  link type="primary"
                  @click="openShipDialog(row)"
                >发货</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 商品弹窗 -->
    <el-dialog v-model="prodFormVisible" :title="prodEditId ? '编辑商品' : '新增商品'" width="540px">
      <el-form ref="prodFormRef" :model="prodForm" :rules="prodRules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="prodForm.name" />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUpload v-model="prodForm.image" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="prodForm.type">
            <el-radio value="coupon">虚拟券</el-radio>
            <el-radio value="physical">实物商品</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="prodForm.type === 'coupon'" label="关联优惠券" prop="relatedCouponId">
          <el-select v-model="prodForm.relatedCouponId" placeholder="请选择优惠券模板" clearable style="width: 100%">
            <el-option
              v-for="c in couponList"
              :key="c.id"
              :value="c.id"
              :label="`[ID:${c.id}] ${c.name} (${couponTypeLabel(c.type)} ${c.value})`"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="prodForm.type === 'physical'" label="关联商品" prop="relatedProductId">
          <el-select v-model="prodForm.relatedProductId" placeholder="请选择要兑换的实物商品" clearable filterable style="width: 100%">
            <el-option
              v-for="p in physicalProductList"
              :key="p.id"
              :value="p.id"
              :label="`[ID:${p.id}] ${p.name}`"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="积分价" prop="pointsPrice">
              <el-input-number v-model="prodForm.pointsPrice" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="现金价">
              <el-input-number v-model="prodForm.cashPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="原价展示">
              <el-input-number v-model="prodForm.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存">
              <el-input-number v-model="prodForm.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="每人限购">
          <el-input-number v-model="prodForm.limitPerUser" :min="0" />
          <span style="margin-left: 8px; color: #909399">0 为不限</span>
        </el-form-item>
        <el-form-item label="上架">
          <el-switch v-model="prodForm.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="prodFormVisible = false">取消</el-button>
        <el-button type="primary" :loading="prodSubmitting" @click="submitProduct">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipVisible" title="发货" width="400px">
      <el-form label-width="80px">
        <el-form-item label="物流单号">
          <el-input v-model="trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确定发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import {
  getPointsProducts,
  createPointsProduct,
  updatePointsProduct,
  deletePointsProduct,
  getExchangeRecords,
  shipExchangeRecord,
  getCoupons,
  type PointsProduct,
  type ExchangeRecord,
  type Coupon,
} from '@/api/marketing'
import { getProducts, type Product } from '@/api/product'
import { formatDate } from '@/utils/format'
import ImageUpload from '@/components/ImageUpload.vue'
import { getAssetUrl } from '@/utils/assetUrl'

const activeTab = ref('products')
const prodLoading = ref(false)
const recLoading = ref(false)
const prodSubmitting = ref(false)
const products = ref<PointsProduct[]>([])
const prodTotal = ref(0)
const records = ref<ExchangeRecord[]>([])
const prodFormVisible = ref(false)
const prodEditId = ref('')
const prodFormRef = ref<FormInstance>()
const shipVisible = ref(false)
const shipRecordId = ref('')
const trackingNo = ref('')

const recStatusMap: Record<string, string> = {
  pending: '待发货',
  shipped: '已发货',
  completed: '已完成',
}

const prodQuery = reactive({ page: 1, pageSize: 10 })
const recQuery = reactive({ page: 1, pageSize: 10 })

const couponList = ref<Coupon[]>([])
const physicalProductList = ref<Product[]>([])

const prodForm = reactive({
  name: '',
  image: '',
  type: 'coupon' as 'coupon' | 'physical',
  relatedCouponId: '' as string | number,
  relatedProductId: '' as string | number,
  pointsPrice: 0,
  cashPrice: 0,
  originalPrice: 0,
  stock: 100,
  limitPerUser: 1,
  isActive: true,
})

function couponTypeLabel(type: string) {
  if (type === 'cash') return '满减券'
  if (type === 'discount') return '折扣券'
  if (type === 'free_delivery') return '免配送费券'
  return type
}

async function loadCouponList() {
  try {
    const res = await getCoupons({ page: 1, pageSize: 200 })
    couponList.value = (res.list || []).filter((c: Coupon) => c.isActive)
  } catch { couponList.value = [] }
}

async function loadPhysicalProductList() {
  try {
    const res = await getProducts({ page: 1, pageSize: 200, isActive: true })
    physicalProductList.value = res.list || []
  } catch { physicalProductList.value = [] }
}

const prodRules: FormRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  pointsPrice: [{ required: true, message: '请输入积分价', trigger: 'blur' }],
}

async function loadProducts() {
  prodLoading.value = true
  try {
    const res = await getPointsProducts(prodQuery)
    products.value = res.list
    prodTotal.value = res.total
  } finally {
    prodLoading.value = false
  }
}

async function loadRecords() {
  recLoading.value = true
  try {
    const res = await getExchangeRecords(recQuery)
    records.value = res.list
  } finally {
    recLoading.value = false
  }
}

function openProductForm(row?: PointsProduct) {
  prodEditId.value = row?.id || ''
  prodForm.name = row?.name || ''
  prodForm.image = row?.image || ''
  prodForm.type = row?.type || 'coupon'
  prodForm.relatedCouponId = row?.relatedCouponId || ''
  prodForm.relatedProductId = row?.relatedProductId || ''
  prodForm.pointsPrice = row?.pointsPrice || 0
  prodForm.cashPrice = row?.cashPrice || 0
  prodForm.originalPrice = row?.originalPrice || 0
  prodForm.stock = row?.stock || 100
  prodForm.limitPerUser = row?.limitPerUser || 1
  prodForm.isActive = row?.isActive ?? true
  prodFormVisible.value = true
  loadCouponList()
  loadPhysicalProductList()
}

async function submitProduct() {
  const valid = await prodFormRef.value?.validate().catch(() => false)
  if (!valid) return
  if (prodForm.type === 'coupon' && !prodForm.relatedCouponId) {
    ElMessage.warning('虚拟券类型请先选择关联优惠券')
    return
  }
  if (prodForm.type === 'physical' && !prodForm.relatedProductId) {
    ElMessage.warning('实物商品类型请先选择关联商品')
    return
  }
  const payload = {
    ...prodForm,
    relatedCouponId: prodForm.type === 'coupon' ? prodForm.relatedCouponId : null,
    relatedProductId: prodForm.type === 'physical' ? prodForm.relatedProductId : null,
  }
  prodSubmitting.value = true
  try {
    if (prodEditId.value) {
      await updatePointsProduct(prodEditId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createPointsProduct(payload)
      ElMessage.success('创建成功')
    }
    prodFormVisible.value = false
    loadProducts()
  } finally {
    prodSubmitting.value = false
  }
}

async function handleDeleteProduct(id: string) {
  await deletePointsProduct(id)
  ElMessage.success('删除成功')
  loadProducts()
}

function openShipDialog(row: ExchangeRecord) {
  shipRecordId.value = row.id
  trackingNo.value = ''
  shipVisible.value = true
}

async function submitShip() {
  if (!trackingNo.value.trim()) {
    ElMessage.warning('请输入物流单号')
    return
  }
  await shipExchangeRecord(shipRecordId.value, trackingNo.value)
  ElMessage.success('发货成功')
  shipVisible.value = false
  loadRecords()
}

onMounted(() => {
  loadProducts()
  loadRecords()
})
</script>
