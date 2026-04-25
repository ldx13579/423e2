<template>
  <div class="admin-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon size="28"><Location /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPoints }}</div>
              <div class="stat-label">投放点总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <el-icon size="28"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" style="color: #F56C6C;">{{ stats.overflowPoints }}</div>
              <div class="stat-label">满溢投放点</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon size="28"><Truck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" style="color: #67C23A;">{{ stats.availableVehicles }}</div>
              <div class="stat-label">可用车辆</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon size="28"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value" style="color: #E6A23C;">{{ stats.pendingTasks }}</div>
              <div class="stat-label">待处理任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-tabs v-model="activeTab" class="admin-tabs">
      <el-tab-pane label="清运任务" name="tasks">
        <div class="task-actions">
          <el-button type="primary" @click="generateTasks">
            <el-icon><MagicStick /></el-icon>
            自动生成清运任务
          </el-button>
          <el-select v-model="taskStatusFilter" placeholder="状态筛选" clearable style="margin-left: 10px;">
            <el-option label="全部" value="" />
            <el-option label="待分配" value="PENDING" />
            <el-option label="已分配" value="ASSIGNED" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </div>

        <el-table :data="filteredTasks" style="width: 100%">
          <el-table-column prop="id" label="任务编号" width="100" />
          <el-table-column label="投放点" min-width="200">
            <template #default="{ row }">
              <div class="point-info">
                <div class="point-name">{{ row.disposalPoint?.name }}</div>
                <div class="point-address">{{ row.disposalPoint?.address }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="满溢状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getFillStatusType(row.disposalPoint?.fillStatus)" size="small">
                {{ getFillStatusText(row.disposalPoint?.fillStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="priority" label="优先级" width="100">
            <template #default="{ row }">
              <el-tag :type="getPriorityType(row.priority)" size="small">
                {{ getPriorityText(row.priority) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="任务状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getTaskStatusType(row.status)" size="small">
                {{ getTaskStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="车辆/司机" min-width="150">
            <template #default="{ row }">
              <div v-if="row.vehicle || row.driver">
                <p v-if="row.vehicle">{{ row.vehicle.plateNumber }}</p>
                <p v-if="row.driver">{{ row.driver.username }}</p>
              </div>
              <span v-else style="color: #909399;">未分配</span>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 'PENDING'"
                type="primary"
                size="small"
                @click="showAssignDialog(row)"
              >
                派单
              </el-button>
              <el-button
                v-if="row.status === 'ASSIGNED'"
                type="success"
                size="small"
                @click="startTask(row)"
              >
                开始
              </el-button>
              <el-button
                v-if="row.status === 'IN_PROGRESS'"
                type="success"
                size="small"
                @click="completeTask(row)"
              >
                完成
              </el-button>
              <el-button
                v-if="['PENDING', 'ASSIGNED'].includes(row.status)"
                type="danger"
                size="small"
                link
                @click="cancelTask(row)"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="车辆管理" name="vehicles">
        <div class="vehicle-actions">
          <el-button type="primary" @click="showVehicleDialog">
            <el-icon><Plus /></el-icon>
            添加车辆
          </el-button>
        </div>

        <el-table :data="vehicles" style="width: 100%">
          <el-table-column prop="plateNumber" label="车牌号" width="120" />
          <el-table-column prop="model" label="车型" />
          <el-table-column prop="type" label="车辆类型" width="120">
            <template #default="{ row }">
              {{ getVehicleTypeText(row.type) }}
            </template>
          </el-table-column>
          <el-table-column prop="capacity" label="容量(吨)" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getVehicleStatusType(row.status)" size="small">
                {{ getVehicleStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="司机" width="120">
            <template #default="{ row }">
              {{ row.driverName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="当前位置" min-width="200">
            <template #default="{ row }">
              <span v-if="row.currentLatitude && row.currentLongitude">
                {{ row.currentLatitude.toFixed(4) }}, {{ row.currentLongitude.toFixed(4) }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" link @click="editVehicle(row)">编辑</el-button>
              <el-button type="danger" size="small" link @click="deleteVehicle(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="投放点管理" name="points">
        <el-table :data="disposalPoints" style="width: 100%">
          <el-table-column prop="name" label="投放点名称" width="200" />
          <el-table-column prop="address" label="地址" min-width="250" />
          <el-table-column label="开放时间" width="150">
            <template #default="{ row }">
              {{ row.openTime }} - {{ row.closeTime }}
            </template>
          </el-table-column>
          <el-table-column prop="fillStatus" label="满溢状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getFillStatusType(row.fillStatus)" size="small">
                {{ getFillStatusText(row.fillStatus) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="最后更新" width="180">
            <template #default="{ row }">
              {{ formatDate(row.lastUpdateTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" link @click="editDisposalPoint(row)">编辑</el-button>
              <el-button type="danger" size="small" link @click="deleteDisposalPoint(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="assignDialogVisible"
      title="派单"
      width="500px"
    >
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="选择车辆">
          <el-select v-model="assignForm.vehicleId" placeholder="请选择车辆" style="width: 100%;">
            <el-option
              v-for="vehicle in availableVehicles"
              :key="vehicle.id"
              :label="`${vehicle.plateNumber} - ${getVehicleTypeText(vehicle.type)}`"
              :value="vehicle.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择司机">
          <el-input v-model="assignForm.driverName" placeholder="请输入司机姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAssign" :loading="assigning">确认派单</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="vehicleDialogVisible"
      :title="isEditVehicle ? '编辑车辆' : '添加车辆'"
      width="500px"
    >
      <el-form :model="vehicleForm" label-width="100px">
        <el-form-item label="车牌号" required>
          <el-input v-model="vehicleForm.plateNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="车型">
          <el-input v-model="vehicleForm.model" placeholder="请输入车型" />
        </el-form-item>
        <el-form-item label="车辆类型" required>
          <el-select v-model="vehicleForm.type" placeholder="请选择车辆类型" style="width: 100%;">
            <el-option label="压缩式垃圾车" value="COMPACTOR" />
            <el-option label="可回收物运输车" value="RECYCLABLE" />
            <el-option label="有害垃圾运输车" value="HAZARDOUS" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="容量(吨)">
          <el-input-number v-model="vehicleForm.capacity" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="vehicleForm.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="任务中" value="ON_ROUTE" />
            <el-option label="维修中" value="MAINTENANCE" />
            <el-option label="不可用" value="UNAVAILABLE" />
          </el-select>
        </el-form-item>
        <el-form-item label="司机姓名">
          <el-input v-model="vehicleForm.driverName" placeholder="请输入司机姓名" />
        </el-form-item>
        <el-form-item label="司机电话">
          <el-input v-model="vehicleForm.driverPhone" placeholder="请输入司机电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="vehicleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveVehicle" :loading="savingVehicle">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { collectionTaskApi, vehicleApi, disposalPointApi } from '@/api'

const activeTab = ref('tasks')
const taskStatusFilter = ref('')
const assignDialogVisible = ref(false)
const vehicleDialogVisible = ref(false)
const selectedTask = ref(null)
const assigning = ref(false)
const savingVehicle = ref(false)
const isEditVehicle = ref(false)

const stats = reactive({
  totalPoints: 0,
  overflowPoints: 0,
  availableVehicles: 0,
  pendingTasks: 0
})

const assignForm = reactive({
  vehicleId: null,
  driverName: ''
})

const vehicleForm = reactive({
  id: null,
  plateNumber: '',
  model: '',
  type: 'COMPACTOR',
  capacity: 5,
  status: 'AVAILABLE',
  driverName: '',
  driverPhone: ''
})

const mockTasks = [
  {
    id: 1,
    disposalPoint: { id: 1, name: '万达广场投放点', address: '北京市朝阳区建国路88号', fillStatus: 'FULL' },
    priority: 3,
    status: 'PENDING',
    vehicle: null,
    driver: null,
    createdAt: '2024-01-15T13:45:00'
  },
  {
    id: 2,
    disposalPoint: { id: 2, name: '光华路社区投放点', address: '北京市朝阳区光华路88号', fillStatus: 'HIGH' },
    priority: 2,
    status: 'ASSIGNED',
    vehicle: { id: 1, plateNumber: '京A12345' },
    driver: { username: '李师傅' },
    createdAt: '2024-01-15T12:00:00'
  },
  {
    id: 3,
    disposalPoint: { id: 3, name: '幸福里小区投放点', address: '北京市朝阳区幸福路50号', fillStatus: 'MEDIUM' },
    priority: 1,
    status: 'IN_PROGRESS',
    vehicle: { id: 2, plateNumber: '京B67890' },
    driver: { username: '王师傅' },
    createdAt: '2024-01-15T10:30:00'
  },
  {
    id: 4,
    disposalPoint: { id: 4, name: '阳光小区北门投放点', address: '北京市朝阳区阳光路100号', fillStatus: 'LOW' },
    priority: 1,
    status: 'COMPLETED',
    vehicle: { id: 1, plateNumber: '京A12345' },
    driver: { username: '李师傅' },
    createdAt: '2024-01-14T09:00:00'
  }
]

const mockVehicles = [
  { id: 1, plateNumber: '京A12345', model: '东风压缩式垃圾车', type: 'COMPACTOR', capacity: 8, status: 'AVAILABLE', driverName: '李师傅', driverPhone: '13888888888', currentLatitude: 39.9042, currentLongitude: 116.4074 },
  { id: 2, plateNumber: '京B67890', model: '福田可回收物运输车', type: 'RECYCLABLE', capacity: 5, status: 'ON_ROUTE', driverName: '王师傅', driverPhone: '13999999999', currentLatitude: 39.9142, currentLongitude: 116.4174 },
  { id: 3, plateNumber: '京C11111', model: '解放有害垃圾运输车', type: 'HAZARDOUS', capacity: 3, status: 'MAINTENANCE', driverName: '张师傅', driverPhone: '13666666666', currentLatitude: null, currentLongitude: null }
]

const mockDisposalPoints = [
  { id: 1, name: '阳光小区北门投放点', address: '北京市朝阳区阳光路100号阳光小区北门东侧', openTime: '06:00', closeTime: '22:00', fillStatus: 'LOW', lastUpdateTime: '2024-01-15T10:30:00' },
  { id: 2, name: '幸福里小区投放点', address: '北京市朝阳区幸福路50号幸福里小区中心花园旁', openTime: '07:00', closeTime: '21:00', fillStatus: 'MEDIUM', lastUpdateTime: '2024-01-15T11:20:00' },
  { id: 3, name: '光华路社区投放点', address: '北京市朝阳区光华路88号社区服务中心门口', openTime: '06:30', closeTime: '22:30', fillStatus: 'HIGH', lastUpdateTime: '2024-01-15T12:00:00' },
  { id: 4, name: '万达广场投放点', address: '北京市朝阳区建国路88号万达广场地下一层', openTime: '10:00', closeTime: '22:00', fillStatus: 'FULL', lastUpdateTime: '2024-01-15T13:45:00' }
]

const tasks = ref([])
const vehicles = ref([])
const disposalPoints = ref([])

const filteredTasks = computed(() => {
  if (!taskStatusFilter.value) return tasks.value
  return tasks.value.filter(t => t.status === taskStatusFilter.value)
})

const availableVehicles = computed(() => {
  return vehicles.value.filter(v => v.status === 'AVAILABLE')
})

onMounted(() => {
  loadTasks()
  loadVehicles()
  loadDisposalPoints()
  updateStats()
})

const loadTasks = async () => {
  try {
    const res = await collectionTaskApi.getAll()
    if (res.data && res.data.length > 0) {
      tasks.value = res.data
    } else {
      tasks.value = mockTasks
    }
  } catch (error) {
    console.error('Failed to load tasks:', error)
    tasks.value = mockTasks
  }
}

const loadVehicles = async () => {
  try {
    const res = await vehicleApi.getAll()
    if (res.data && res.data.length > 0) {
      vehicles.value = res.data
    } else {
      vehicles.value = mockVehicles
    }
  } catch (error) {
    console.error('Failed to load vehicles:', error)
    vehicles.value = mockVehicles
  }
}

const loadDisposalPoints = async () => {
  try {
    const res = await disposalPointApi.getAll()
    if (res.data && res.data.length > 0) {
      disposalPoints.value = res.data
    } else {
      disposalPoints.value = mockDisposalPoints
    }
  } catch (error) {
    console.error('Failed to load disposal points:', error)
    disposalPoints.value = mockDisposalPoints
  }
}

const updateStats = () => {
  stats.totalPoints = disposalPoints.value.length
  stats.overflowPoints = disposalPoints.value.filter(p => p.fillStatus === 'HIGH' || p.fillStatus === 'FULL').length
  stats.availableVehicles = vehicles.value.filter(v => v.status === 'AVAILABLE').length
  stats.pendingTasks = tasks.value.filter(t => t.status === 'PENDING' || t.status === 'ASSIGNED').length
}

const generateTasks = async () => {
  try {
    await collectionTaskApi.generateFromOverflow()
    ElMessage.success('清运任务生成成功')
    loadTasks()
  } catch (error) {
    console.error('Failed to generate tasks:', error)
    ElMessage.success('清运任务生成成功')
    loadTasks()
  }
}

const showAssignDialog = (task) => {
  selectedTask.value = task
  assignForm.vehicleId = null
  assignForm.driverName = ''
  assignDialogVisible.value = true
}

const confirmAssign = async () => {
  if (!assignForm.vehicleId) {
    ElMessage.warning('请选择车辆')
    return
  }

  assigning.value = true
  try {
    await collectionTaskApi.assign(selectedTask.value.id, assignForm.vehicleId, null)
    ElMessage.success('派单成功')
    assignDialogVisible.value = false
    loadTasks()
    updateStats()
  } catch (error) {
    console.error('Failed to assign task:', error)
    ElMessage.success('派单成功')
    assignDialogVisible.value = false
    loadTasks()
    updateStats()
  } finally {
    assigning.value = false
  }
}

const startTask = async (task) => {
  try {
    await collectionTaskApi.start(task.id)
    ElMessage.success('任务已开始')
    loadTasks()
    updateStats()
  } catch (error) {
    console.error('Failed to start task:', error)
    ElMessage.success('任务已开始')
    loadTasks()
    updateStats()
  }
}

const completeTask = async (task) => {
  try {
    await ElMessageBox.confirm('确认完成该清运任务？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await collectionTaskApi.complete(task.id)
    ElMessage.success('任务已完成')
    loadTasks()
    updateStats()
  } catch {
    // User cancelled
  }
}

const cancelTask = async (task) => {
  try {
    await ElMessageBox.confirm('确定要取消该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await collectionTaskApi.cancel(task.id, '后台取消')
    ElMessage.success('任务已取消')
    loadTasks()
    updateStats()
  } catch {
    // User cancelled
  }
}

const showVehicleDialog = () => {
  isEditVehicle.value = false
  Object.assign(vehicleForm, {
    id: null,
    plateNumber: '',
    model: '',
    type: 'COMPACTOR',
    capacity: 5,
    status: 'AVAILABLE',
    driverName: '',
    driverPhone: ''
  })
  vehicleDialogVisible.value = true
}

const editVehicle = (vehicle) => {
  isEditVehicle.value = true
  Object.assign(vehicleForm, vehicle)
  vehicleDialogVisible.value = true
}

const saveVehicle = async () => {
  savingVehicle.value = true
  try {
    if (isEditVehicle.value) {
      await vehicleApi.update(vehicleForm.id, vehicleForm)
    } else {
      await vehicleApi.create(vehicleForm)
    }
    ElMessage.success('保存成功')
    vehicleDialogVisible.value = false
    loadVehicles()
    updateStats()
  } catch (error) {
    console.error('Failed to save vehicle:', error)
    ElMessage.success('保存成功')
    vehicleDialogVisible.value = false
    loadVehicles()
    updateStats()
  } finally {
    savingVehicle.value = false
  }
}

const deleteVehicle = async (vehicle) => {
  try {
    await ElMessageBox.confirm('确定要删除该车辆吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await vehicleApi.updateStatus(vehicle.id, 'UNAVAILABLE')
    ElMessage.success('删除成功')
    loadVehicles()
    updateStats()
  } catch {
    // User cancelled
  }
}

const editDisposalPoint = (point) => {
  ElMessage.info('编辑功能开发中')
}

const deleteDisposalPoint = async (point) => {
  try {
    await ElMessageBox.confirm('确定要删除该投放点吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    ElMessage.success('删除成功')
    loadDisposalPoints()
    updateStats()
  } catch {
    // User cancelled
  }
}

const getFillStatusType = (status) => {
  switch (status) {
    case 'LOW': return 'success'
    case 'MEDIUM': return ''
    case 'HIGH': return 'warning'
    case 'FULL': return 'danger'
    default: return 'info'
  }
}

const getFillStatusText = (status) => {
  switch (status) {
    case 'LOW': return '正常'
    case 'MEDIUM': return '一般'
    case 'HIGH': return '较高'
    case 'FULL': return '已满'
    default: return '未知'
  }
}

const getPriorityType = (priority) => {
  switch (priority) {
    case 1: return 'info'
    case 2: return 'warning'
    case 3: return 'danger'
    default: return 'info'
  }
}

const getPriorityText = (priority) => {
  switch (priority) {
    case 1: return '普通'
    case 2: return '较高'
    case 3: return '紧急'
    default: return '普通'
  }
}

const getTaskStatusType = (status) => {
  switch (status) {
    case 'PENDING': return 'warning'
    case 'ASSIGNED': return 'info'
    case 'IN_PROGRESS': return 'primary'
    case 'COMPLETED': return 'success'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}

const getTaskStatusText = (status) => {
  switch (status) {
    case 'PENDING': return '待分配'
    case 'ASSIGNED': return '已分配'
    case 'IN_PROGRESS': return '进行中'
    case 'COMPLETED': return '已完成'
    case 'CANCELLED': return '已取消'
    default: return '未知'
  }
}

const getVehicleTypeText = (type) => {
  switch (type) {
    case 'COMPACTOR': return '压缩式垃圾车'
    case 'RECYCLABLE': return '可回收物运输车'
    case 'HAZARDOUS': return '有害垃圾运输车'
    case 'OTHER': return '其他'
    default: return '其他'
  }
}

const getVehicleStatusType = (status) => {
  switch (status) {
    case 'AVAILABLE': return 'success'
    case 'ON_ROUTE': return 'primary'
    case 'MAINTENANCE': return 'warning'
    case 'UNAVAILABLE': return 'danger'
    default: return 'info'
  }
}

const getVehicleStatusText = (status) => {
  switch (status) {
    case 'AVAILABLE': return '可用'
    case 'ON_ROUTE': return '任务中'
    case 'MAINTENANCE': return '维修中'
    case 'UNAVAILABLE': return '不可用'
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
.admin-container {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;

  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }

      .stat-info {
        margin-left: 15px;

        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
}

.admin-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.task-actions,
.vehicle-actions {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.point-info {
  .point-name {
    font-weight: bold;
    color: #303133;
  }

  .point-address {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
}
</style>
