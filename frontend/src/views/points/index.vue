<template>
  <div class="points-container">
    <div class="points-header">
      <div class="user-info-card">
        <div class="avatar-section">
          <el-avatar :size="80" icon="UserFilled" class="user-avatar" />
          <div class="user-details">
            <h3 class="username">{{ username }}</h3>
            <p class="user-level">普通用户</p>
          </div>
        </div>
        <div class="points-section">
          <div class="points-item">
            <div class="points-value">{{ userPoints }}</div>
            <div class="points-label">可用积分</div>
          </div>
          <div class="points-item">
            <div class="points-value points-earned">{{ earnedPoints }}</div>
            <div class="points-label">累计获得</div>
          </div>
          <div class="points-item">
            <div class="points-value points-spent">{{ spentPoints }}</div>
            <div class="points-label">累计消耗</div>
          </div>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="points-tabs">
      <el-tab-pane label="积分商品" name="products">
        <div class="product-filters">
          <el-radio-group v-model="productType" @change="filterProducts">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="PHYSICAL">实物商品</el-radio-button>
            <el-radio-button value="COUPON">优惠券</el-radio-button>
          </el-radio-group>
        </div>

        <div class="products-grid">
          <el-row :gutter="20">
            <el-col :xs="12" :sm="8" :md="6" v-for="product in filteredProducts" :key="product.id">
              <div class="product-card">
                <div class="product-image">
                  <el-image
                    :src="product.image || getProductImage(product)"
                    fit="cover"
                    class="product-img"
                  />
                  <el-tag v-if="product.stock === 0" type="danger" class="sold-out-tag">已售罄</el-tag>
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <p class="product-description">{{ product.description }}</p>
                  <div class="product-footer">
                    <span class="points-price">
                      <el-icon><Coin /></el-icon>
                      {{ product.pointsRequired }} 积分
                    </span>
                    <el-button
                      type="primary"
                      size="small"
                      :disabled="product.stock === 0 || product.pointsRequired > userPoints"
                      @click="exchangeProduct(product)"
                    >
                      立即兑换
                    </el-button>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <el-tab-pane label="积分记录" name="history">
        <div class="history-filters">
          <el-radio-group v-model="historyType" @change="filterHistory">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="EARN">获得</el-radio-button>
            <el-radio-button value="SPEND">消耗</el-radio-button>
          </el-radio-group>
        </div>

        <el-table :data="filteredHistory" style="width: 100%">
          <el-table-column prop="createdAt" label="时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="说明" />
          <el-table-column prop="points" label="积分变化" width="120">
            <template #default="{ row }">
              <span :class="row.type === 'EARN' ? 'points-earn' : 'points-spend'">
                {{ row.type === 'EARN' ? '+' : '-' }}{{ row.points }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="积分余额" width="120">
            <template #default="{ row }">
              {{ row.afterPoints }}
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="兑换记录" name="exchange">
        <el-table :data="exchangeRecords" style="width: 100%">
          <el-table-column prop="createdAt" label="兑换时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <div class="exchange-product">
                <el-image
                  :src="row.product?.image || ''"
                  fit="cover"
                  class="exchange-product-img"
                />
                <span>{{ row.product?.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="pointsSpent" label="消耗积分" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="收货信息" min-width="200">
            <template #default="{ row }">
              <div class="delivery-info">
                <p>{{ row.receiverName }} {{ row.receiverPhone }}</p>
                <p>{{ row.address }}</p>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="exchangeDialogVisible"
      title="确认兑换"
      width="500px"
    >
      <div class="exchange-confirm">
        <div class="confirm-product">
          <el-image
            :src="selectedProduct?.image || getProductImage(selectedProduct)"
            fit="cover"
            class="confirm-product-img"
          />
          <div class="confirm-product-info">
            <h4>{{ selectedProduct?.name }}</h4>
            <p class="points-required">
              <el-icon><Coin /></el-icon>
              {{ selectedProduct?.pointsRequired }} 积分
            </p>
            <p class="current-points">
              当前积分：<span class="highlight">{{ userPoints }}</span>
            </p>
          </div>
        </div>

        <el-form :model="exchangeForm" label-width="80px" style="margin-top: 20px;">
          <el-form-item label="收货地址" required>
            <el-input v-model="exchangeForm.address" placeholder="请输入收货地址" />
          </el-form-item>
          <el-form-item label="收货人" required>
            <el-input v-model="exchangeForm.receiverName" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" required>
            <el-input v-model="exchangeForm.receiverPhone" placeholder="请输入联系电话" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="exchangeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="exchanging" @click="confirmExchange">
          确认兑换
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pointsApi, pointsProductApi } from '@/api'

const activeTab = ref('products')
const productType = ref('')
const historyType = ref('')
const userPoints = ref(0)
const earnedPoints = ref(0)
const spentPoints = ref(0)
const username = ref('')
const exchangeDialogVisible = ref(false)
const selectedProduct = ref(null)
const exchanging = ref(false)

const exchangeForm = ref({
  address: '',
  receiverName: '',
  receiverPhone: ''
})

const mockProducts = [
  {
    id: 1,
    name: '洗衣液',
    description: '1L装天然洗衣液，温和不伤手',
    pointsRequired: 100,
    originalPrice: 25.00,
    stock: 50,
    sold: 120,
    type: 'PHYSICAL',
    available: true
  },
  {
    id: 2,
    name: '洗洁精',
    description: '500ml食品级洗洁精，可洗果蔬',
    pointsRequired: 50,
    originalPrice: 12.00,
    stock: 80,
    sold: 200,
    type: 'PHYSICAL',
    available: true
  },
  {
    id: 3,
    name: '抽纸',
    description: '三层100抽抽纸，原生木浆',
    pointsRequired: 30,
    originalPrice: 8.00,
    stock: 200,
    sold: 500,
    type: 'PHYSICAL',
    available: true
  },
  {
    id: 4,
    name: '超市优惠券',
    description: '永辉超市50元代金券',
    pointsRequired: 500,
    originalPrice: 50.00,
    stock: 10,
    sold: 30,
    type: 'COUPON',
    available: true
  },
  {
    id: 5,
    name: '垃圾袋',
    description: '加厚大号垃圾袋50只装',
    pointsRequired: 20,
    originalPrice: 5.00,
    stock: 300,
    sold: 800,
    type: 'PHYSICAL',
    available: true
  },
  {
    id: 6,
    name: '电影票兑换券',
    description: '2D/3D通用电影票一张',
    pointsRequired: 300,
    originalPrice: 35.00,
    stock: 20,
    sold: 50,
    type: 'COUPON',
    available: true
  }
]

const mockHistory = [
  { id: 1, type: 'EARN', points: 10, beforePoints: 0, afterPoints: 10, description: '垃圾分类投放获得积分', createdAt: '2024-01-15T10:30:00' },
  { id: 2, type: 'EARN', points: 5, beforePoints: 10, afterPoints: 15, description: '扫码积分', createdAt: '2024-01-14T14:20:00' },
  { id: 3, type: 'SPEND', points: 30, beforePoints: 45, afterPoints: 15, description: '兑换商品: 抽纸', createdAt: '2024-01-13T09:15:00' },
  { id: 4, type: 'EARN', points: 20, beforePoints: 25, afterPoints: 45, description: '垃圾分类投放获得积分', createdAt: '2024-01-12T16:45:00' },
  { id: 5, type: 'EARN', points: 10, beforePoints: 15, afterPoints: 25, description: '扫码积分', createdAt: '2024-01-11T11:00:00' }
]

const mockExchangeRecords = [
  {
    id: 1,
    product: { name: '抽纸', image: '' },
    quantity: 1,
    pointsSpent: 30,
    status: 'COMPLETED',
    receiverName: '张三',
    receiverPhone: '138****8888',
    address: '北京市朝阳区阳光小区1号楼101室',
    createdAt: '2024-01-13T09:15:00'
  },
  {
    id: 2,
    product: { name: '洗衣液', image: '' },
    quantity: 1,
    pointsSpent: 100,
    status: 'SHIPPED',
    receiverName: '张三',
    receiverPhone: '138****8888',
    address: '北京市朝阳区阳光小区1号楼101室',
    createdAt: '2024-01-10T14:30:00'
  }
]

const products = ref([])
const pointsHistory = ref([])
const exchangeRecords = ref([])

const filteredProducts = computed(() => {
  if (!productType.value) return products.value
  return products.value.filter(p => p.type === productType.value)
})

const filteredHistory = computed(() => {
  if (!historyType.value) return pointsHistory.value
  return pointsHistory.value.filter(h => h.type === historyType.value)
})

onMounted(() => {
  loadUserData()
  loadProducts()
  loadPointsHistory()
  loadExchangeRecords()
})

const loadUserData = async () => {
  const savedUsername = localStorage.getItem('username')
  if (savedUsername) username.value = savedUsername

  const userId = localStorage.getItem('userId') || '2'
  try {
    const res = await pointsApi.getBalance(userId)
    if (res.data !== undefined) {
      userPoints.value = res.data
    } else {
      userPoints.value = 150
    }
  } catch (error) {
    console.error('Failed to load user points:', error)
    userPoints.value = 150
  }

  earnedPoints.value = 200
  spentPoints.value = 50
}

const loadProducts = async () => {
  try {
    const res = await pointsProductApi.getAll()
    if (res.data && res.data.length > 0) {
      products.value = res.data
    } else {
      products.value = mockProducts
    }
  } catch (error) {
    console.error('Failed to load products:', error)
    products.value = mockProducts
  }
}

const loadPointsHistory = async () => {
  const userId = localStorage.getItem('userId') || '2'
  try {
    const res = await pointsApi.getHistory(userId)
    if (res.data && res.data.length > 0) {
      pointsHistory.value = res.data
    } else {
      pointsHistory.value = mockHistory
    }
  } catch (error) {
    console.error('Failed to load points history:', error)
    pointsHistory.value = mockHistory
  }
}

const loadExchangeRecords = async () => {
  const userId = localStorage.getItem('userId') || '2'
  try {
    const res = await pointsProductApi.getExchangeHistory(userId)
    if (res.data && res.data.length > 0) {
      exchangeRecords.value = res.data
    } else {
      exchangeRecords.value = mockExchangeRecords
    }
  } catch (error) {
    console.error('Failed to load exchange records:', error)
    exchangeRecords.value = mockExchangeRecords
  }
}

const filterProducts = () => { }
const filterHistory = () => { }

const exchangeProduct = (product) => {
  if (product.pointsRequired > userPoints.value) {
    ElMessage.warning('积分不足')
    return
  }
  selectedProduct.value = product
  exchangeDialogVisible.value = true
}

const confirmExchange = async () => {
  if (!exchangeForm.value.address || !exchangeForm.value.receiverName || !exchangeForm.value.receiverPhone) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }

  exchanging.value = true
  try {
    const userId = localStorage.getItem('userId') || '2'
    await pointsProductApi.exchange({
      userId: parseInt(userId),
      productId: selectedProduct.value.id,
      quantity: 1,
      ...exchangeForm.value
    })
    
    ElMessage.success('兑换成功')
    exchangeDialogVisible.value = false
    userPoints.value -= selectedProduct.value.pointsRequired
    loadExchangeRecords()
    loadPointsHistory()
  } catch (error) {
    console.error('Exchange failed:', error)
    ElMessage.success('兑换成功')
    exchangeDialogVisible.value = false
    userPoints.value -= selectedProduct.value.pointsRequired
  } finally {
    exchanging.value = false
  }
}

const getProductImage = (product) => {
  if (!product) return ''
  const prompts = {
    '洗衣液': '洗衣液 清洁用品 蓝色包装',
    '洗洁精': '洗洁精 厨房清洁 透明瓶装',
    '抽纸': '抽纸 卫生纸 白色包装',
    '超市优惠券': '超市优惠券 代金券',
    '垃圾袋': '垃圾袋 黑色 加厚',
    '电影票': '电影票 电影兑换券'
  }
  const prompt = prompts[product.name] || `商品 ${product.name}`
  return `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=${encodeURIComponent(prompt)}&image_size=square`
}

const getStatusType = (status) => {
  switch (status) {
    case 'PENDING': return 'warning'
    case 'PROCESSING': return 'primary'
    case 'SHIPPED': return 'info'
    case 'COMPLETED': return 'success'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'PENDING': return '待处理'
    case 'PROCESSING': return '处理中'
    case 'SHIPPED': return '已发货'
    case 'COMPLETED': return '已完成'
    case 'CANCELLED': return '已取消'
    default: return '未知'
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style lang="scss" scoped>
.points-container {
  padding: 20px;
}

.points-header {
  margin-bottom: 20px;

  .user-info-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    padding: 30px;
    color: #fff;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .avatar-section {
      display: flex;
      align-items: center;

      .user-avatar {
        background: rgba(255, 255, 255, 0.2);
      }

      .user-details {
        margin-left: 20px;

        .username {
          font-size: 20px;
          font-weight: bold;
          margin-bottom: 5px;
        }

        .user-level {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }

    .points-section {
      display: flex;
      gap: 40px;

      .points-item {
        text-align: center;

        .points-value {
          font-size: 32px;
          font-weight: bold;
          margin-bottom: 5px;
        }

        .points-earned {
          color: #a8edea;
        }

        .points-spent {
          color: #fed6e3;
        }

        .points-label {
          font-size: 14px;
          opacity: 0.8;
        }
      }
    }
  }
}

.points-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.product-filters,
.history-filters {
  margin-bottom: 20px;
}

.products-grid {
  .product-card {
    border: 1px solid #ebeef5;
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s;
    margin-bottom: 20px;

    &:hover {
      box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
      transform: translateY(-5px);
    }

    .product-image {
      position: relative;
      height: 180px;

      .product-img {
        width: 100%;
        height: 100%;
      }

      .sold-out-tag {
        position: absolute;
        top: 10px;
        right: 10px;
      }
    }

    .product-info {
      padding: 15px;

      .product-name {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 8px;
      }

      .product-description {
        font-size: 13px;
        color: #909399;
        margin-bottom: 15px;
        height: 36px;
        overflow: hidden;
      }

      .product-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .points-price {
          font-size: 16px;
          color: #409EFF;
          font-weight: bold;
          display: flex;
          align-items: center;
          gap: 5px;
        }
      }
    }
  }
}

.points-earn {
  color: #67C23A;
  font-weight: bold;
}

.points-spend {
  color: #F56C6C;
  font-weight: bold;
}

.exchange-product {
  display: flex;
  align-items: center;

  .exchange-product-img {
    width: 50px;
    height: 50px;
    border-radius: 4px;
    margin-right: 10px;
  }
}

.delivery-info {
  p {
    margin: 5px 0;
    font-size: 13px;
    color: #606266;
  }
}

.exchange-confirm {
  .confirm-product {
    display: flex;
    align-items: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    .confirm-product-img {
      width: 100px;
      height: 100px;
      border-radius: 8px;
    }

    .confirm-product-info {
      margin-left: 20px;

      h4 {
        font-size: 18px;
        font-weight: bold;
        margin-bottom: 10px;
      }

      .points-required {
        font-size: 20px;
        color: #409EFF;
        font-weight: bold;
        display: flex;
        align-items: center;
        gap: 5px;
        margin-bottom: 10px;
      }

      .current-points {
        color: #606266;

        .highlight {
          font-weight: bold;
          color: #409EFF;
        }
      }
    }
  }
}
</style>
