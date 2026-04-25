<template>
  <div class="drop-point-map">
    <div class="page-container">
      <div class="page-title">投放点地图</div>
      
      <el-row :gutter="20">
        <el-col :span="16">
          <div class="map-container">
            <div class="map-placeholder">
              <el-icon size="64" color="#409eff"><Location /></el-icon>
              <div class="map-title">地图区域</div>
              <div class="map-subtitle">此处可集成高德/百度地图API</div>
              <div class="map-points" v-if="dropPoints.length > 0">
                <div 
                  class="map-point" 
                  v-for="point in dropPoints" 
                  :key="point.id"
                  :class="{ 'point-full': point.fillLevel >= 80 }"
                  @click="showPointDetail(point)"
                >
                  <el-tooltip :content="point.name" placement="top">
                    <el-icon :size="24" :color="point.fillLevel >= 80 ? '#f56c6c' : '#409eff'">
                      <Location />
                    </el-icon>
                  </el-tooltip>
                </div>
              </div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="8">
          <div class="point-list-container">
            <div class="list-header">
              <div class="list-title">投放点列表</div>
              <el-input
                v-model="searchKeyword"
                placeholder="搜索投放点"
                clearable
                style="width: 100%; margin-top: 10px"
                @input="filterPoints"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </div>
            
            <div class="point-list" v-loading="loading">
              <div 
                class="point-item" 
                v-for="point in filteredPoints" 
                :key="point.id"
                @click="showPointDetail(point)"
              >
                <div class="point-info">
                  <div class="point-name">{{ point.name }}</div>
                  <div class="point-address">{{ point.address }}</div>
                  <div class="point-time">
                    <el-icon><Clock /></el-icon>
                    开放时间: {{ point.openTime }} - {{ point.closeTime }}
                  </div>
                </div>
                <div class="point-status">
                  <el-progress 
                    type="dashboard" 
                    :percentage="point.fillLevel" 
                    :width="60"
                    :color="getStatusColor(point.fillLevel)"
                  />
                  <div class="status-text" :class="getTextColorClass(point.fillLevel)">
                    {{ point.statusText }}
                  </div>
                </div>
              </div>
              
              <el-empty v-if="filteredPoints.length === 0" description="暂无投放点数据" />
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="detailVisible" title="投放点详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="投放点名称" :span="2">
          {{ currentPoint.name }}
        </el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">
          {{ currentPoint.address }}
        </el-descriptions-item>
        <el-descriptions-item label="经度">{{ currentPoint.longitude }}</el-descriptions-item>
        <el-descriptions-item label="纬度">{{ currentPoint.latitude }}</el-descriptions-item>
        <el-descriptions-item label="开放时间">
          {{ currentPoint.openTime }} - {{ currentPoint.closeTime }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getTagType(currentPoint.statusCode)">
            {{ currentPoint.statusText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="满溢程度" :span="2">
          <el-progress 
            :percentage="currentPoint.fillLevel" 
            :color="getStatusColor(currentPoint.fillLevel)"
          />
        </el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">
          {{ currentPoint.description || '暂无描述' }}
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 20px">
        <el-button type="primary" @click="handleScan(currentPoint)">
          <el-icon><QRCode /></el-icon>
          扫码投放
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllDropPoints } from '@/api/dropPoint'

const dropPoints = ref([])
const filteredPoints = ref([])
const searchKeyword = ref('')
const loading = ref(false)
const detailVisible = ref(false)
const currentPoint = reactive({
  id: null,
  name: '',
  address: '',
  longitude: '',
  latitude: '',
  openTime: '',
  closeTime: '',
  description: '',
  fillLevel: 0,
  statusCode: 0,
  statusText: ''
})

const loadDropPoints = async () => {
  loading.value = true
  try {
    const res = await getAllDropPoints()
    dropPoints.value = res.data
    filteredPoints.value = res.data
  } catch (error) {
    console.error('加载投放点失败:', error)
    ElMessage.error('加载投放点失败')
  } finally {
    loading.value = false
  }
}

const filterPoints = () => {
  if (!searchKeyword.value.trim()) {
    filteredPoints.value = dropPoints.value
  } else {
    const keyword = searchKeyword.value.trim().toLowerCase()
    filteredPoints.value = dropPoints.value.filter(point => 
      point.name.toLowerCase().includes(keyword) || 
      point.address.toLowerCase().includes(keyword)
    )
  }
}

const getStatusColor = (fillLevel) => {
  if (fillLevel >= 80) return '#f56c6c'
  if (fillLevel >= 50) return '#e6a23c'
  return '#67c23a'
}

const getTextColorClass = (fillLevel) => {
  if (fillLevel >= 80) return 'text-danger'
  if (fillLevel >= 50) return 'text-warning'
  return 'text-success'
}

const getTagType = (statusCode) => {
  switch (statusCode) {
    case 0: return 'success'
    case 1: return 'danger'
    case 2: return 'warning'
    default: return 'info'
  }
}

const showPointDetail = (point) => {
  Object.assign(currentPoint, point)
  detailVisible.value = true
}

const handleScan = (point) => {
  ElMessage.info(`扫码功能：当前投放点 - ${point.name}`)
}

onMounted(() => {
  loadDropPoints()
})
</script>

<style scoped>
.drop-point-map {
  height: 100%;
}

.map-container {
  height: 600px;
  background: #eef2f7;
  border-radius: 8px;
  position: relative;
  overflow: hidden;
}

.map-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.map-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-top: 10px;
}

.map-subtitle {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.map-points {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: auto;
}

.map-point {
  position: absolute;
  cursor: pointer;
  transition: transform 0.2s;
}

.map-point:hover {
  transform: scale(1.2);
}

.point-list-container {
  height: 600px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

.list-header {
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
}

.list-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.point-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.point-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
  margin-bottom: 10px;
  border: 1px solid #ebeef5;
}

.point-item:hover {
  background-color: #f5f7fa;
}

.point-info {
  flex: 1;
}

.point-name {
  font-size: 15px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.point-address {
  font-size: 13px;
  color: #606266;
  margin-bottom: 5px;
}

.point-time {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 3px;
}

.point-status {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-text {
  font-size: 12px;
  margin-top: 5px;
}

.text-danger {
  color: #f56c6c;
}

.text-warning {
  color: #e6a23c;
}

.text-success {
  color: #67c23a;
}
</style>
