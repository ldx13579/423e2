<template>
  <div class="disposal-map-container">
    <div class="map-controls">
      <el-button type="primary" @click="locateUser">
        <el-icon><Location /></el-icon>
        定位当前位置
      </el-button>
      <el-select v-model="selectedStatus" placeholder="满溢状态筛选" @change="filterByStatus" style="margin-left: 10px;">
        <el-option label="全部" value="" />
        <el-option label="正常" value="LOW" />
        <el-option label="一般" value="MEDIUM" />
        <el-option label="较高" value="HIGH" />
        <el-option label="已满" value="FULL" />
      </el-select>
    </div>

    <div class="map-wrapper">
      <div class="map-placeholder">
        <el-icon size="64" color="#409EFF"><Location /></el-icon>
        <h3>投放点地图</h3>
        <p>此处可集成百度地图/高德地图API</p>
        <p>当前显示模拟投放点数据</p>
      </div>
    </div>

    <div class="points-list">
      <div class="list-header">
        <h3>周边投放点列表</h3>
        <el-input
          v-model="searchText"
          placeholder="搜索投放点名称"
          style="width: 250px;"
          clearable
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <el-table :data="filteredPoints" style="width: 100%" :row-key="row => row.id">
        <el-table-column prop="name" label="投放点名称" width="200">
          <template #default="{ row }">
            <span class="point-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" />
        <el-table-column label="开放时间" width="180">
          <template #default="{ row }">
            <span>{{ row.openTime }} - {{ row.closeTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fillStatus" label="满溢状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.fillStatus)" size="small">
              {{ getStatusText(row.fillStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showPointDetail(row)">详情</el-button>
            <el-button type="success" link @click="navigateToPoint(row)">导航</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="totalPoints"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      title="投放点详情"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="投放点名称">{{ selectedPoint?.name }}</el-descriptions-item>
        <el-descriptions-item label="详细地址">{{ selectedPoint?.address }}</el-descriptions-item>
        <el-descriptions-item label="开放时间">
          {{ selectedPoint?.openTime }} - {{ selectedPoint?.closeTime }}
        </el-descriptions-item>
        <el-descriptions-item label="满溢状态">
          <el-tag :type="getStatusType(selectedPoint?.fillStatus)">
            {{ getStatusText(selectedPoint?.fillStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="最后更新时间">
          {{ selectedPoint?.lastUpdateTime ? formatDate(selectedPoint.lastUpdateTime) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注说明">{{ selectedPoint?.description || '无' }}</el-descriptions-item>
      </el-descriptions>

      <div class="point-image" v-if="selectedPoint?.image">
        <el-image
          :src="selectedPoint.image"
          fit="cover"
          style="width: 100%; height: 200px; border-radius: 4px;"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { disposalPointApi } from '@/api'

const searchText = ref('')
const selectedStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const detailDialogVisible = ref(false)
const selectedPoint = ref(null)

const mockPoints = [
  {
    id: 1,
    name: '阳光小区北门投放点',
    address: '北京市朝阳区阳光路100号阳光小区北门东侧',
    latitude: 39.9042,
    longitude: 116.4074,
    openTime: '06:00',
    closeTime: '22:00',
    fillStatus: 'LOW',
    description: '设有可回收物、有害垃圾、厨余垃圾、其他垃圾四种分类垃圾桶',
    lastUpdateTime: '2024-01-15T10:30:00'
  },
  {
    id: 2,
    name: '幸福里小区投放点',
    address: '北京市朝阳区幸福路50号幸福里小区中心花园旁',
    latitude: 39.9142,
    longitude: 116.4174,
    openTime: '07:00',
    closeTime: '21:00',
    fillStatus: 'MEDIUM',
    description: '新建投放点，设施齐全',
    lastUpdateTime: '2024-01-15T11:20:00'
  },
  {
    id: 3,
    name: '光华路社区投放点',
    address: '北京市朝阳区光华路88号社区服务中心门口',
    latitude: 39.9242,
    longitude: 116.4274,
    openTime: '06:30',
    closeTime: '22:30',
    fillStatus: 'HIGH',
    description: '人流量大，建议提前投放',
    lastUpdateTime: '2024-01-15T12:00:00'
  },
  {
    id: 4,
    name: '万达广场投放点',
    address: '北京市朝阳区建国路88号万达广场地下一层',
    latitude: 39.9342,
    longitude: 116.4374,
    openTime: '10:00',
    closeTime: '22:00',
    fillStatus: 'FULL',
    description: '商场垃圾投放点，已满请等待清运',
    lastUpdateTime: '2024-01-15T13:45:00'
  },
  {
    id: 5,
    name: '丽景家园投放点',
    address: '北京市朝阳区丽景路10号丽景家园南门',
    latitude: 39.9442,
    longitude: 116.4474,
    openTime: '06:00',
    closeTime: '23:00',
    fillStatus: 'LOW',
    description: '智能投放箱，支持扫码积分',
    lastUpdateTime: '2024-01-15T09:15:00'
  }
]

const disposalPoints = ref([])

const filteredPoints = computed(() => {
  let result = disposalPoints.value

  if (searchText.value) {
    result = result.filter(point => 
      point.name.includes(searchText.value) || 
      point.address.includes(searchText.value)
    )
  }

  if (selectedStatus.value) {
    result = result.filter(point => point.fillStatus === selectedStatus.value)
  }

  return result
})

const totalPoints = computed(() => filteredPoints.value.length)

onMounted(() => {
  loadDisposalPoints()
})

const loadDisposalPoints = async () => {
  try {
    const res = await disposalPointApi.getAll()
    if (res.data && res.data.length > 0) {
      disposalPoints.value = res.data
    } else {
      disposalPoints.value = mockPoints
    }
  } catch (error) {
    console.error('Failed to load disposal points:', error)
    disposalPoints.value = mockPoints
  }
}

const locateUser = () => {
  ElMessage.info('正在获取当前位置...')
  setTimeout(() => {
    ElMessage.success('定位成功，已显示周边投放点')
  }, 1000)
}

const filterByStatus = () => {
  currentPage.value = 1
}

const getStatusType = (status) => {
  switch (status) {
    case 'LOW': return 'success'
    case 'MEDIUM': return ''
    case 'HIGH': return 'warning'
    case 'FULL': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'LOW': return '正常'
    case 'MEDIUM': return '一般'
    case 'HIGH': return '较高'
    case 'FULL': return '已满'
    default: return '未知'
  }
}

const showPointDetail = (point) => {
  selectedPoint.value = point
  detailDialogVisible.value = true
}

const navigateToPoint = (point) => {
  ElMessage.info(`正在导航到：${point.name}`)
}

const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style lang="scss" scoped>
.disposal-map-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.map-controls {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
}

.map-wrapper {
  height: 300px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;

  .map-placeholder {
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);

    h3 {
      margin: 15px 0 10px;
      color: #303133;
    }

    p {
      color: #606266;
      margin: 5px 0;
    }
  }
}

.points-list {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  flex: 1;

  .list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h3 {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
      margin: 0;
    }
  }

  .point-name {
    font-weight: bold;
    color: #409EFF;
  }
}

.point-image {
  margin-top: 20px;
}
</style>
