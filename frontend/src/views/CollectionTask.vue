<template>
  <div class="collection-task">
    <div class="page-container">
      <div class="page-title">清运调度管理</div>
      
      <el-card style="margin-bottom: 20px">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="任务状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="待分配" :value="0" />
              <el-option label="已分配" :value="1" />
              <el-option label="进行中" :value="2" />
              <el-option label="已完成" :value="3" />
              <el-option label="已取消" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="任务编号/备注" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card>
        <template #header>
          <div class="card-header">
            <span>任务列表</span>
            <div>
              <el-button type="success" @click="handleAutoGenerate">
                <el-icon><MagicStick /></el-icon>
                自动生成任务
              </el-button>
              <el-button type="primary" @click="showCreateDialog">
                <el-icon><Plus /></el-icon>
                新建任务
              </el-button>
            </div>
          </div>
        </template>

        <el-table :data="tasks" style="width: 100%" v-loading="loading" stripe>
          <el-table-column prop="taskNo" label="任务编号" width="200" />
          <el-table-column prop="dropPointId" label="投放点" width="150">
            <template #default="scope">
              {{ getDropPointName(scope.row.dropPointId) }}
            </template>
          </el-table-column>
          <el-table-column prop="fillLevel" label="满溢程度" width="120">
            <template #default="scope">
              <el-progress 
                :percentage="scope.row.fillLevel" 
                :color="getStatusColor(scope.row.fillLevel)"
                :stroke-width="10"
              />
            </template>
          </el-table-column>
          <el-table-column prop="vehicleId" label="车辆" width="120">
            <template #default="scope">
              {{ getVehiclePlate(scope.row.vehicleId) }}
            </template>
          </el-table-column>
          <el-table-column prop="driverId" label="司机" width="100">
            <template #default="scope">
              {{ getDriverName(scope.row.driverId) }}
            </template>
          </el-table-column>
          <el-table-column prop="appointmentTime" label="预约时间" width="180">
            <template #default="scope">
              {{ formatTime(scope.row.appointmentTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getTaskStatusType(scope.row.status)" size="small">
                {{ getTaskStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="scope">
              <el-button 
                type="primary" 
                link 
                @click="showDetail(scope.row)"
              >
                详情
              </el-button>
              <el-button 
                type="success" 
                link 
                @click="showAssignDialog(scope.row)"
                :disabled="scope.row.status !== 0"
              >
                分配
              </el-button>
              <el-button 
                type="warning" 
                link 
                @click="handleStart(scope.row)"
                :disabled="scope.row.status !== 1"
              >
                开始
              </el-button>
              <el-button 
                type="success" 
                link 
                @click="handleComplete(scope.row)"
                :disabled="scope.row.status !== 2"
              >
                完成
              </el-button>
              <el-button 
                type="danger" 
                link 
                @click="handleCancel(scope.row)"
                :disabled="scope.row.status >= 3"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadTasks"
          @current-change="loadTasks"
          style="margin-top: 20px; text-align: right"
        />
      </el-card>
    </div>

    <el-dialog v-model="createVisible" title="新建清运任务" width="600px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="120px">
        <el-form-item label="投放点" prop="dropPointId">
          <el-select 
            v-model="createForm.dropPointId" 
            placeholder="请选择投放点" 
            style="width: 100%"
            :disabled="createLoading"
          >
            <el-option
              v-for="point in dropPoints"
              :key="point.id"
              :label="point.name"
              :value="point.id"
            />
          </el-select>
          <div v-if="selectedDropPoint" class="drop-point-info">
            <el-tag :type="selectedDropPoint.fillLevel >= 80 ? 'danger' : 'success'" size="small">
              满溢程度: {{ selectedDropPoint.fillLevel }}%
            </el-tag>
            <el-tag size="small" style="margin-left: 10px">
              {{ selectedDropPoint.statusText }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="满溢程度" prop="fillLevel">
          <el-slider 
            v-model="createForm.fillLevel" 
            :min="0" 
            :max="100" 
            :disabled="createLoading"
          />
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
            v-model="createForm.appointmentTime"
            type="datetime"
            placeholder="请选择预约时间（不选则默认为当前时间+1小时）"
            style="width: 100%"
            :disabled-date="disabledDate"
            :disabled="createLoading"
          />
          <div class="form-tip">
            <el-icon><Warning /></el-icon>
            注意：如果不指定预约时间，系统将默认设置为当前时间+1小时
          </div>
        </el-form-item>
        <el-form-item label="路线">
          <el-input 
            v-model="createForm.route" 
            type="textarea" 
            placeholder="请输入清运路线（可选）"
            :disabled="createLoading"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input 
            v-model="createForm.remark" 
            type="textarea" 
            placeholder="请输入备注信息（可选）"
            :disabled="createLoading"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false" :disabled="createLoading">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="createLoading">
          创建任务
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignVisible" title="分配任务" width="500px">
      <el-form :model="assignForm" :rules="assignRules" ref="assignFormRef" label-width="100px">
        <el-form-item label="任务编号">
          <el-input :value="currentTask.taskNo" disabled />
        </el-form-item>
        <el-form-item label="投放点">
          <el-input :value="getDropPointName(currentTask.dropPointId)" disabled />
        </el-form-item>
        <el-form-item label="车辆" prop="vehicleId">
          <el-select 
            v-model="assignForm.vehicleId" 
            placeholder="请选择车辆" 
            style="width: 100%"
          >
            <el-option
              v-for="vehicle in availableVehicles"
              :key="vehicle.id"
              :label="`${vehicle.plateNumber} (${vehicle.model})`"
              :value="vehicle.id"
            />
          </el-select>
          <div v-if="availableVehicles.length === 0" class="warning-text">
            <el-icon><Warning /></el-icon>
            暂无可用车辆，请先添加车辆或等待车辆空闲
          </div>
        </el-form-item>
        <el-form-item label="司机" prop="driverId">
          <el-select 
            v-model="assignForm.driverId" 
            placeholder="请选择司机" 
            style="width: 100%"
          >
            <el-option
              v-for="driver in availableDrivers"
              :key="driver.id"
              :label="`${driver.name} (${driver.phone})`"
              :value="driver.id"
            />
          </el-select>
          <div v-if="availableDrivers.length === 0" class="warning-text">
            <el-icon><Warning /></el-icon>
            暂无可用司机，请先添加司机或等待司机空闲
          </div>
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
            v-model="assignForm.appointmentTime"
            type="datetime"
            placeholder="请选择预约时间（可调整）"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
          <div class="form-tip">
            <el-icon><InfoFilled /></el-icon>
            分配任务时可以调整预约时间，时间将更新为新的预约时间
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="assignForm.remark" type="textarea" placeholder="请输入备注信息（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssign">确认分配</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="任务详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="任务编号">{{ currentTask.taskNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getTaskStatusType(currentTask.status)" size="small">
            {{ getTaskStatusText(currentTask.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="投放点">
          {{ getDropPointName(currentTask.dropPointId) }}
        </el-descriptions-item>
        <el-descriptions-item label="满溢程度">
          <el-progress 
            :percentage="currentTask.fillLevel" 
            :color="getStatusColor(currentTask.fillLevel)"
            :stroke-width="10"
            style="width: 200px"
          />
        </el-descriptions-item>
        <el-descriptions-item label="车辆">{{ getVehiclePlate(currentTask.vehicleId) }}</el-descriptions-item>
        <el-descriptions-item label="司机">{{ getDriverName(currentTask.driverId) }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ formatTime(currentTask.appointmentTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="实际开始时间">
          {{ formatTime(currentTask.actualStartTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="实际结束时间">
          {{ formatTime(currentTask.actualEndTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="路线">{{ currentTask.route || '无' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentTask.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getTaskPage,
  createTask,
  assignTask,
  startTask,
  completeTask,
  cancelTask,
  autoGenerateTasks
} from '@/api/collectionTask'
import { getAllDropPoints } from '@/api/dropPoint'
import { getAvailableVehicles } from '@/api/vehicle'
import { getAvailableDrivers } from '@/api/driver'

const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tasks = ref([])
const dropPoints = ref([])
const availableVehicles = ref([])
const availableDrivers = ref([])

const searchForm = reactive({
  status: null,
  keyword: ''
})

const createVisible = ref(false)
const createLoading = ref(false)
const createFormRef = ref(null)
const createForm = reactive({
  dropPointId: null,
  fillLevel: 50,
  appointmentTime: null,
  route: '',
  remark: ''
})

const createRules = {
  dropPointId: [
    { required: true, message: '请选择投放点', trigger: 'change' }
  ]
}

const assignVisible = ref(false)
const assignFormRef = ref(null)
const currentTask = reactive({
  id: null,
  taskNo: '',
  dropPointId: null,
  fillLevel: 0,
  vehicleId: null,
  driverId: null,
  appointmentTime: '',
  actualStartTime: '',
  actualEndTime: '',
  status: 0,
  route: '',
  remark: ''
})

const assignForm = reactive({
  taskId: null,
  vehicleId: null,
  driverId: null,
  appointmentTime: null,
  remark: ''
})

const assignRules = {
  vehicleId: [
    { required: true, message: '请选择车辆', trigger: 'change' }
  ],
  driverId: [
    { required: true, message: '请选择司机', trigger: 'change' }
  ]
}

const detailVisible = ref(false)

const selectedDropPoint = computed(() => {
  if (!createForm.dropPointId) return null
  return dropPoints.value.find(p => p.id === createForm.dropPointId)
})

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '--'
}

const getStatusColor = (fillLevel) => {
  if (fillLevel >= 80) return '#f56c6c'
  if (fillLevel >= 50) return '#e6a23c'
  return '#67c23a'
}

const getTaskStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'danger'
    case 3: return 'success'
    case 4: return 'info'
    default: return ''
  }
}

const getTaskStatusText = (status) => {
  switch (status) {
    case 0: return '待分配'
    case 1: return '已分配'
    case 2: return '进行中'
    case 3: return '已完成'
    case 4: return '已取消'
    default: return '未知'
  }
}

const getDropPointName = (id) => {
  if (!id) return '--'
  const point = dropPoints.value.find(p => p.id === id)
  return point ? point.name : '--'
}

const getVehiclePlate = (id) => {
  if (!id) return '--'
  const vehicle = availableVehicles.value.find(v => v.id === id)
  return vehicle ? vehicle.plateNumber : '--'
}

const getDriverName = (id) => {
  if (!id) return '--'
  const driver = availableDrivers.value.find(d => d.id === id)
  return driver ? driver.name : '--'
}

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getTaskPage({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      status: searchForm.status,
      keyword: searchForm.keyword
    })
    tasks.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载任务列表失败:', error)
  } finally {
    loading.value = false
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

const loadAvailableResources = async () => {
  try {
    const [vehicleRes, driverRes] = await Promise.all([
      getAvailableVehicles(),
      getAvailableDrivers()
    ])
    availableVehicles.value = vehicleRes.data
    availableDrivers.value = driverRes.data
  } catch (error) {
    console.error('加载可用资源失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadTasks()
}

const handleReset = () => {
  searchForm.status = null
  searchForm.keyword = ''
  currentPage.value = 1
  loadTasks()
}

const showCreateDialog = () => {
  createForm.dropPointId = null
  createForm.fillLevel = 50
  createForm.appointmentTime = null
  createForm.route = ''
  createForm.remark = ''
  createVisible.value = true
}

const handleCreate = async () => {
  if (!createFormRef.value) return
  
  await createFormRef.value.validate(async (valid) => {
    if (valid) {
      createLoading.value = true
      try {
        const dropPoint = dropPoints.value.find(p => p.id === createForm.dropPointId)
        if (!dropPoint) {
          ElMessage.error('投放点不存在，请重新选择')
          return
        }
        if (dropPoint.statusCode !== undefined && dropPoint.statusCode !== 0 && dropPoint.statusCode !== 1) {
          ElMessage.error('投放点状态异常，无法创建任务')
          return
        }

        await createTask({
          dropPointId: createForm.dropPointId,
          fillLevel: createForm.fillLevel,
          appointmentTime: createForm.appointmentTime,
          route: createForm.route,
          remark: createForm.remark
        })
        ElMessage.success('任务创建成功')
        createVisible.value = false
        loadTasks()
      } catch (error) {
        console.error('创建任务失败:', error)
      } finally {
        createLoading.value = false
      }
    }
  })
}

const showAssignDialog = (row) => {
  Object.assign(currentTask, row)
  assignForm.taskId = row.id
  assignForm.vehicleId = null
  assignForm.driverId = null
  assignForm.appointmentTime = row.appointmentTime ? dayjs(row.appointmentTime).toDate() : null
  assignForm.remark = ''
  loadAvailableResources()
  assignVisible.value = true
}

const handleAssign = async () => {
  if (!assignFormRef.value) return
  
  await assignFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const vehicle = availableVehicles.value.find(v => v.id === assignForm.vehicleId)
        if (!vehicle) {
          ElMessage.error('所选车辆不存在或已不可用，请重新选择')
          return
        }

        const driver = availableDrivers.value.find(d => d.id === assignForm.driverId)
        if (!driver) {
          ElMessage.error('所选司机不存在或已不可用，请重新选择')
          return
        }

        await assignTask({
          taskId: assignForm.taskId,
          vehicleId: assignForm.vehicleId,
          driverId: assignForm.driverId,
          appointmentTime: assignForm.appointmentTime,
          remark: assignForm.remark
        })
        ElMessage.success('任务分配成功')
        assignVisible.value = false
        loadTasks()
        loadAvailableResources()
      } catch (error) {
        console.error('分配任务失败:', error)
      }
    }
  })
}

const showDetail = (row) => {
  Object.assign(currentTask, row)
  detailVisible.value = true
}

const handleStart = async (row) => {
  try {
    await ElMessageBox.confirm('确定要开始该任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await startTask(row.id)
    ElMessage.success('任务已开始')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('开始任务失败:', error)
    }
  }
}

const handleComplete = async (row) => {
  try {
    const { value: remark } = await ElMessageBox.prompt('请输入完成备注（可选）', '完成任务', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.*/,
      inputErrorMessage: '请输入备注'
    })
    
    await completeTask(row.id, remark)
    ElMessage.success('任务已完成')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成任务失败:', error)
    }
  }
}

const handleCancel = async (row) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消任务', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.*/,
      inputErrorMessage: '请输入取消原因'
    })
    
    await cancelTask(row.id, reason)
    ElMessage.success('任务已取消')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消任务失败:', error)
    }
  }
}

const handleAutoGenerate = async () => {
  try {
    await ElMessageBox.confirm('确定要根据满溢状态自动生成清运任务吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await autoGenerateTasks()
    ElMessage.success('自动生成任务完成')
    loadTasks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('自动生成任务失败:', error)
    }
  }
}

onMounted(() => {
  loadTasks()
  loadDropPoints()
})
</script>

<style scoped>
.collection-task {
  height: 100%;
}

.search-form {
  margin-bottom: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.drop-point-info {
  margin-top: 10px;
}

.form-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}

.warning-text {
  margin-top: 10px;
  font-size: 13px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>
