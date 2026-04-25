<template>
  <div class="points-center">
    <div class="page-container">
      <div class="page-title">积分中心</div>
      
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon points-icon">
                <el-icon size="32"><Coin /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ userPoints }}</div>
                <div class="stats-label">当前积分</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card" shadow="hover" @click="activeTab = 'records'">
            <div class="stats-content">
              <div class="stats-icon records-icon">
                <el-icon size="32"><Document /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ recordsCount }}</div>
                <div class="stats-label">积分记录</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card" shadow="hover" @click="activeTab = 'products'">
            <div class="stats-content">
              <div class="stats-icon products-icon">
                <el-icon size="32"><Goods /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ productsCount }}</div>
                <div class="stats-label">可兑换商品</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stats-card" shadow="hover" @click="showScanDialog()">
            <div class="stats-content">
              <div class="stats-icon scan-icon">
                <el-icon size="32"><QRCode /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">扫码</div>
                <div class="stats-label">获取积分</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-tabs v-model="activeTab" class="points-tabs">
        <el-tab-pane label="可兑换商品" name="products">
          <div class="products-grid">
            <el-col :span="6" v-for="product in products" :key="product.id">
              <el-card class="product-card" shadow="hover">
                <div class="product-image">
                  <el-icon size="64" color="#909399"><Picture /></el-icon>
                </div>
                <div class="product-info">
                  <div class="product-name">{{ product.name }}</div>
                  <div class="product-desc">{{ product.description }}</div>
                  <div class="product-footer">
                    <div class="product-points">
                      <el-icon color="#f56c6c"><Coin /></el-icon>
                      <span class="points-value">{{ product.points }}</span>
                    </div>
                    <el-button 
                      type="primary" 
                      size="small"
                      :disabled="product.stock <= 0 || userPoints < product.points"
                      @click="handleExchange(product)"
                    >
                      兑换
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </div>
        </el-tab-pane>

        <el-tab-pane label="积分记录" name="records">
          <el-table :data="pointsRecords" style="width: 100%" v-loading="recordsLoading">
            <el-table-column prop="operationTime" label="时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.operationTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="points" label="积分变化" width="120">
              <template #default="scope">
                <span :class="scope.row.type === 1 ? 'text-success' : 'text-danger'">
                  {{ scope.row.type === 1 ? '+' : '' }}{{ scope.row.points }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.type === 1 ? 'success' : 'danger'" size="small">
                  {{ scope.row.type === 1 ? '获得' : '消费' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
          </el-table>

          <el-pagination
            v-model:current-page="recordsPage"
            v-model:page-size="recordsPageSize"
            :page-sizes="[10, 20, 50]"
            :total="recordsTotal"
            layout="total, sizes, prev, pager, next"
            @size-change="loadPointsRecords"
            @current-change="loadPointsRecords"
            style="margin-top: 20px; text-align: right"
          />
        </el-tab-pane>

        <el-tab-pane label="兑换记录" name="exchangeRecords">
          <el-table :data="exchangeRecords" style="width: 100%" v-loading="exchangeLoading">
            <el-table-column prop="exchangeTime" label="兑换时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.exchangeTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="商品名称" width="200" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="totalPoints" label="消耗积分" width="120">
              <template #default="scope">
                <span class="text-danger">-{{ scope.row.totalPoints }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getExchangeStatusType(scope.row.status)" size="small">
                  {{ getExchangeStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" />
          </el-table>

          <el-pagination
            v-model:current-page="exchangePage"
            v-model:page-size="exchangePageSize"
            :page-sizes="[10, 20, 50]"
            :total="exchangeTotal"
            layout="total, sizes, prev, pager, next"
            @size-change="loadExchangeRecords"
            @current-change="loadExchangeRecords"
            style="margin-top: 20px; text-align: right"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="scanVisible" title="扫码获取积分" width="550px">
      <div v-if="!scanSuccess" class="scan-area">
        <div class="scan-placeholder">
          <el-icon size="80" color="#409eff"><QRCode /></el-icon>
          <div class="scan-title">将二维码放入扫描框</div>
          <div class="scan-subtitle">扫描投放点二维码获取积分</div>
        </div>
        <div class="scan-actions">
          <el-button type="primary" @click="startScan">
            <el-icon><Camera /></el-icon>
            开始扫码
          </el-button>
          <el-button @click="manualInput">
            <el-icon><Edit /></el-icon>
            手动输入
          </el-button>
        </div>
      </div>
      
      <div v-else class="scan-result">
        <el-alert title="扫码成功" type="success" :closable="false" show-icon style="margin-bottom: 20px">
          <template #default>
            投放点：{{ currentScanPoint?.name }}
          </template>
        </el-alert>
        <el-form :model="scanForm" label-width="100px">
          <el-form-item label="投放点">
            <el-input :value="currentScanPoint?.name" disabled />
          </el-form-item>
          <el-form-item label="积分数量">
            <el-input-number v-model="scanForm.points" :min="1" :max="100" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="scanForm.description" type="textarea" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="scanVisible = false">取消</el-button>
        <el-button 
          v-if="scanSuccess" 
          type="primary" 
          @click="handleScanPoints"
        >
          确认获取积分
        </el-button>
        <el-button 
          v-else 
          type="primary" 
          @click="startScan"
        >
          模拟扫码
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { 
  getUserPoints, 
  getRecentPointsRecord, 
  getUserPointsRecord, 
  getAvailableProducts, 
  exchangeProduct,
  getUserExchangeRecord,
  scanPoints
} from '@/api/points'
import { getAllDropPoints } from '@/api/dropPoint'

const route = useRoute()
const userStore = useUserStore()

const userId = computed(() => {
  if (route.query.userId) {
    return parseInt(route.query.userId)
  }
  if (userStore.userId) {
    return userStore.userId
  }
  return 1
})
const userPoints = ref(0)
const recordsCount = ref(0)
const productsCount = ref(0)
const activeTab = ref('products')

const products = ref([])
const pointsRecords = ref([])
const recordsLoading = ref(false)
const recordsPage = ref(1)
const recordsPageSize = ref(10)
const recordsTotal = ref(0)

const exchangeRecords = ref([])
const exchangeLoading = ref(false)
const exchangePage = ref(1)
const exchangePageSize = ref(10)
const exchangeTotal = ref(0)

const scanVisible = ref(false)
const scanSuccess = ref(false)
const currentScanPoint = ref(null)
const scanForm = reactive({
  dropPointId: null,
  points: 10,
  description: ''
})
const dropPoints = ref([])

const loadUserPoints = async () => {
  try {
    const res = await getUserPoints(userId.value)
    userPoints.value = res.data
  } catch (error) {
    console.error('加载用户积分失败:', error)
  }
}

const loadProducts = async () => {
  try {
    const res = await getAvailableProducts()
    products.value = res.data
    productsCount.value = res.data.length
  } catch (error) {
    console.error('加载商品失败:', error)
  }
}

const loadPointsRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await getUserPointsRecord({
      userId: userId.value,
      pageNum: recordsPage.value,
      pageSize: recordsPageSize.value
    })
    pointsRecords.value = res.data.records
    recordsTotal.value = res.data.total
    recordsCount.value = res.data.total
  } catch (error) {
    console.error('加载积分记录失败:', error)
  } finally {
    recordsLoading.value = false
  }
}

const loadExchangeRecords = async () => {
  exchangeLoading.value = true
  try {
    const res = await getUserExchangeRecord({
      userId: userId.value,
      pageNum: exchangePage.value,
      pageSize: exchangePageSize.value
    })
    exchangeRecords.value = res.data.records
    exchangeTotal.value = res.data.total
  } catch (error) {
    console.error('加载兑换记录失败:', error)
  } finally {
    exchangeLoading.value = false
  }
}

const loadDropPoints = async () => {
  try {
    const res = await getAllDropPoints()
    dropPoints.value = res.data
  } catch (error) {
    console.error('加载投放点失败:', error)
  }
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '--'
}

const getExchangeStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'success'
    case 2: return 'info'
    default: return ''
  }
}

const getExchangeStatusText = (status) => {
  switch (status) {
    case 0: return '待处理'
    case 1: return '已完成'
    case 2: return '已取消'
    default: return '未知'
  }
}

const handleExchange = async (product) => {
  try {
    await ElMessageBox.confirm(
      `确定要兑换「${product.name}」吗？\n将消耗 ${product.points} 积分`,
      '确认兑换',
      {
        confirmButtonText: '确定兑换',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await exchangeProduct({
      userId: userId.value,
      productId: product.id,
      quantity: 1
    })
    ElMessage.success('兑换成功')
    loadUserPoints()
    loadExchangeRecords()
    loadProducts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('兑换失败:', error)
      ElMessage.error('兑换失败，请稍后重试')
    }
  }
}

const showScanDialog = () => {
  scanSuccess.value = false
  currentScanPoint.value = null
  scanForm.dropPointId = null
  scanForm.points = 10
  scanForm.description = ''
  scanVisible.value = true
}

const startScan = async () => {
  ElMessage.info('正在扫描...')
  
  await new Promise(resolve => setTimeout(resolve, 1500))
  
  if (dropPoints.value.length > 0) {
    const randomIndex = Math.floor(Math.random() * dropPoints.value.length)
    const scannedPoint = dropPoints.value[randomIndex]
    
    currentScanPoint.value = scannedPoint
    scanForm.dropPointId = scannedPoint.id
    scanForm.description = `在${scannedPoint.name}正确分类投放垃圾`
    scanSuccess.value = true
    
    ElMessage.success('扫码成功！')
  } else {
    ElMessage.warning('未找到投放点数据')
  }
}

const manualInput = () => {
  ElMessage.info('手动输入功能：请选择投放点')
  
  if (dropPoints.value.length > 0) {
    const firstPoint = dropPoints.value[0]
    currentScanPoint.value = firstPoint
    scanForm.dropPointId = firstPoint.id
    scanForm.description = `在${firstPoint.name}正确分类投放垃圾`
    scanSuccess.value = true
  }
}

const handleScanPoints = async () => {
  if (!scanSuccess.value) {
    ElMessage.warning('请先扫描投放点二维码')
    return
  }
  
  if (!scanForm.dropPointId) {
    ElMessage.warning('投放点信息无效，请重新扫码')
    return
  }
  
  try {
    await scanPoints({
      userId: userId.value,
      dropPointId: scanForm.dropPointId,
      points: scanForm.points,
      description: scanForm.description
    })
    ElMessage.success('积分获取成功')
    scanVisible.value = false
    loadUserPoints()
    loadPointsRecords()
  } catch (error) {
    console.error('获取积分失败:', error)
    ElMessage.error('获取积分失败，请稍后重试')
  }
}

onMounted(() => {
  loadUserPoints()
  loadProducts()
  loadPointsRecords()
  loadDropPoints()
})
</script>

<style scoped>
.points-center {
  height: 100%;
}

.stats-card {
  cursor: pointer;
}

.stats-content {
  display: flex;
  align-items: center;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.points-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.records-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.products-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.scan-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
}

.stats-info {
  flex: 1;
}

.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.points-tabs {
  margin-top: 20px;
}

.products-grid {
  display: flex;
  flex-wrap: wrap;
  margin: -10px;
}

.products-grid .el-col {
  padding: 10px;
}

.product-card {
  height: 100%;
}

.product-image {
  height: 150px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  margin-bottom: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.product-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-points {
  display: flex;
  align-items: center;
  gap: 3px;
}

.points-value {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.text-success {
  color: #67c23a;
}

.text-danger {
  color: #f56c6c;
}

.scan-area {
  text-align: center;
  padding: 20px 0;
}

.scan-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}

.scan-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-top: 20px;
}

.scan-subtitle {
  font-size: 14px;
  color: #909399;
  margin-top: 10px;
}

.scan-actions {
  margin-top: 30px;
  display: flex;
  justify-content: center;
  gap: 15px;
}

.scan-result {
  padding: 10px 0;
}
</style>
