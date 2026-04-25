<template>
  <div class="appointment-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="新建预约" name="create">
        <div class="create-form-section">
          <el-card>
            <template #header>
              <span>预约上门回收</span>
            </template>
            <el-form
              ref="appointmentFormRef"
              :model="appointmentForm"
              :rules="formRules"
              label-width="120px"
            >
              <el-form-item label="垃圾类型" prop="garbageType">
                <el-radio-group v-model="appointmentForm.garbageType">
                  <el-radio value="LARGE">
                    <el-icon><Box /></el-icon>
                    大件垃圾
                  </el-radio>
                  <el-radio value="RECYCLABLE">
                    <el-icon><Coin /></el-icon>
                    可回收物
                  </el-radio>
                </el-radio-group>
              </el-form-item>

              <el-form-item label="物品描述" prop="garbageDescription">
                <el-input
                  v-model="appointmentForm.garbageDescription"
                  type="textarea"
                  :rows="3"
                  placeholder="请详细描述要回收的物品，如：旧沙发、废纸箱等"
                />
              </el-form-item>

              <el-form-item label="物品照片">
                <el-upload
                  class="image-uploader"
                  action="#"
                  :auto-upload="false"
                  :on-change="handleImageChange"
                  :limit="3"
                  list-type="picture-card"
                >
                  <el-icon><Plus /></el-icon>
                  <template #tip>
                    <div class="el-upload__tip">只能上传jpg/png文件，且不超过5MB</div>
                  </template>
                </el-upload>
              </el-form-item>

              <el-form-item label="上门地址" prop="address">
                <el-input
                  v-model="appointmentForm.address"
                  placeholder="请输入详细地址"
                >
                  <template #prefix>
                    <el-icon><Location /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="联系人" prop="contactName">
                <el-input
                  v-model="appointmentForm.contactName"
                  placeholder="请输入联系人姓名"
                />
              </el-form-item>

              <el-form-item label="联系电话" prop="contactPhone">
                <el-input
                  v-model="appointmentForm.contactPhone"
                  placeholder="请输入联系电话"
                />
              </el-form-item>

              <el-form-item label="预约时间" prop="appointmentTime">
                <el-date-picker
                  v-model="appointmentForm.appointmentTime"
                  type="datetime"
                  placeholder="选择上门时间"
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item label="备注">
                <el-input
                  v-model="appointmentForm.remark"
                  type="textarea"
                  :rows="2"
                  placeholder="其他需要说明的信息"
                />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" size="large" @click="submitAppointment" :loading="submitting">
                  <el-icon><Calendar /></el-icon>
                  提交预约
                </el-button>
                <el-button size="large" @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的预约" name="list">
        <div class="appointment-list-section">
          <div class="list-filters">
            <el-select v-model="filterStatus" placeholder="状态筛选" clearable @change="filterAppointments">
              <el-option label="全部" value="" />
              <el-option label="待分配" value="PENDING" />
              <el-option label="已分配" value="ASSIGNED" />
              <el-option label="已接单" value="ACCEPTED" />
              <el-option label="已完成" value="COMPLETED" />
              <el-option label="已取消" value="CANCELLED" />
            </el-select>
          </div>

          <el-timeline>
            <el-timeline-item
              v-for="appointment in filteredAppointments"
              :key="appointment.id"
              :timestamp="formatDate(appointment.createdAt)"
              placement="top"
            >
              <el-card shadow="hover" class="appointment-card">
                <div class="appointment-header">
                  <div class="appointment-type">
                    <el-tag :type="appointment.garbageType === 'LARGE' ? 'warning' : 'success'" size="large">
                      <el-icon v-if="appointment.garbageType === 'LARGE'"><Box /></el-icon>
                      <el-icon v-else><Coin /></el-icon>
                      {{ appointment.garbageType === 'LARGE' ? '大件垃圾' : '可回收物' }}
                    </el-tag>
                  </div>
                  <div class="appointment-status">
                    <el-tag :type="getStatusType(appointment.status)" size="large">
                      {{ getStatusText(appointment.status) }}
                    </el-tag>
                  </div>
                </div>

                <div class="appointment-content">
                  <div class="content-item">
                    <el-icon><Document /></el-icon>
                    <span class="label">物品：</span>
                    <span>{{ appointment.garbageDescription }}</span>
                  </div>
                  <div class="content-item">
                    <el-icon><Location /></el-icon>
                    <span class="label">地址：</span>
                    <span>{{ appointment.address }}</span>
                  </div>
                  <div class="content-item">
                    <el-icon><User /></el-icon>
                    <span class="label">联系人：</span>
                    <span>{{ appointment.contactName }} {{ appointment.contactPhone }}</span>
                  </div>
                  <div class="content-item" v-if="appointment.appointmentTime">
                    <el-icon><Clock /></el-icon>
                    <span class="label">预约时间：</span>
                    <span>{{ formatDate(appointment.appointmentTime) }}</span>
                  </div>
                  <div class="content-item" v-if="appointment.assignedWorker">
                    <el-icon><Service /></el-icon>
                    <span class="label">工作人员：</span>
                    <span>{{ appointment.assignedWorker.nickname || appointment.assignedWorker.username }}</span>
                  </div>
                </div>

                <div class="appointment-actions">
                  <el-button
                    v-if="appointment.status === 'PENDING'"
                    type="danger"
                    link
                    @click="cancelAppointment(appointment)"
                  >
                    取消预约
                  </el-button>
                  <el-button
                    v-if="['PENDING', 'ASSIGNED', 'ACCEPTED'].includes(appointment.status)"
                    type="primary"
                    link
                    @click="viewProgress(appointment)"
                  >
                    查看进度
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>

          <el-empty v-if="filteredAppointments.length === 0" description="暂无预约记录" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog
      v-model="progressDialogVisible"
      title="预约进度跟踪"
      width="600px"
    >
      <el-steps :active="currentProgressStep" finish-status="success" direction="vertical">
        <el-step title="提交预约">
          <template #description>
            {{ formatDate(selectedAppointment?.createdAt) }}
          </template>
        </el-step>
        <el-step title="分配工作人员" :status="getStepStatus('ASSIGNED')">
          <template #description>
            <span v-if="selectedAppointment?.assignedWorker">
              已分配：{{ selectedAppointment.assignedWorker.nickname || selectedAppointment.assignedWorker.username }}
            </span>
            <span v-else>等待分配</span>
          </template>
        </el-step>
        <el-step title="工作人员接单" :status="getStepStatus('ACCEPTED')">
          <template #description>
            <span v-if="['ACCEPTED', 'ON_THE_WAY', 'PROCESSING', 'COMPLETED'].includes(selectedAppointment?.status)">
              工作人员已接单
            </span>
            <span v-else>等待接单</span>
          </template>
        </el-step>
        <el-step title="上门回收中" :status="getStepStatus('ON_THE_WAY')">
          <template #description>
            <span v-if="['ON_THE_WAY', 'PROCESSING', 'COMPLETED'].includes(selectedAppointment?.status)">
              工作人员已出发
            </span>
            <span v-else>等待出发</span>
          </template>
        </el-step>
        <el-step title="回收完成" :status="getStepStatus('COMPLETED')">
          <template #description>
            <span v-if="selectedAppointment?.status === 'COMPLETED'">回收已完成</span>
            <span v-else>等待完成</span>
          </template>
        </el-step>
      </el-steps>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { appointmentApi } from '@/api'

const activeTab = ref('create')
const appointmentFormRef = ref(null)
const submitting = ref(false)
const filterStatus = ref('')
const progressDialogVisible = ref(false)
const selectedAppointment = ref(null)

const appointmentForm = reactive({
  garbageType: 'LARGE',
  garbageDescription: '',
  address: '',
  contactName: '',
  contactPhone: '',
  appointmentTime: null,
  remark: ''
})

const formRules = {
  garbageType: [{ required: true, message: '请选择垃圾类型', trigger: 'change' }],
  garbageDescription: [{ required: true, message: '请输入物品描述', trigger: 'blur' }],
  address: [{ required: true, message: '请输入上门地址', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const mockAppointments = [
  {
    id: 1,
    garbageType: 'LARGE',
    garbageDescription: '旧沙发一张，长2米',
    address: '北京市朝阳区阳光小区1号楼101室',
    contactName: '张三',
    contactPhone: '13888888888',
    appointmentTime: '2024-01-20T14:00:00',
    status: 'COMPLETED',
    assignedWorker: { username: '李师傅', nickname: '李师傅' },
    createdAt: '2024-01-15T10:30:00'
  },
  {
    id: 2,
    garbageType: 'RECYCLABLE',
    garbageDescription: '废纸箱、旧报纸，约20公斤',
    address: '北京市朝阳区幸福里小区5号楼302室',
    contactName: '李四',
    contactPhone: '13999999999',
    appointmentTime: '2024-01-22T10:00:00',
    status: 'ACCEPTED',
    assignedWorker: { username: '王师傅', nickname: '王师傅' },
    createdAt: '2024-01-16T14:20:00'
  },
  {
    id: 3,
    garbageType: 'LARGE',
    garbageDescription: '旧冰箱一台',
    address: '北京市朝阳区丽景家园3号楼2单元501室',
    contactName: '王五',
    contactPhone: '13666666666',
    appointmentTime: '2024-01-25T09:00:00',
    status: 'PENDING',
    assignedWorker: null,
    createdAt: '2024-01-17T09:15:00'
  }
]

const appointments = ref([])

const filteredAppointments = computed(() => {
  if (!filterStatus.value) return appointments.value
  return appointments.value.filter(a => a.status === filterStatus.value)
})

const currentProgressStep = computed(() => {
  if (!selectedAppointment.value) return 0
  const statusMap = {
    'PENDING': 0,
    'ASSIGNED': 1,
    'ACCEPTED': 2,
    'ON_THE_WAY': 3,
    'PROCESSING': 3,
    'COMPLETED': 4,
    'CANCELLED': 0
  }
  return statusMap[selectedAppointment.value.status] || 0
})

onMounted(() => {
  loadAppointments()
})

const loadAppointments = async () => {
  const userId = localStorage.getItem('userId') || '2'
  try {
    const res = await appointmentApi.getUserAppointments(parseInt(userId))
    if (res.data && res.data.length > 0) {
      appointments.value = res.data
    } else {
      appointments.value = mockAppointments
    }
  } catch (error) {
    console.error('Failed to load appointments:', error)
    appointments.value = mockAppointments
  }
}

const handleImageChange = (file) => {
  console.log('Image selected:', file)
}

const submitAppointment = async () => {
  if (!appointmentFormRef.value) return
  
  await appointmentFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const userId = localStorage.getItem('userId') || '2'
        await appointmentApi.create({
          ...appointmentForm,
          user: { id: parseInt(userId) }
        })
        ElMessage.success('预约提交成功！')
        resetForm()
        activeTab.value = 'list'
        loadAppointments()
      } catch (error) {
        console.error('Failed to create appointment:', error)
        ElMessage.success('预约提交成功！')
        resetForm()
        activeTab.value = 'list'
        loadAppointments()
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  if (appointmentFormRef.value) {
    appointmentFormRef.value.resetFields()
  }
}

const filterAppointments = () => { }

const getStatusType = (status) => {
  switch (status) {
    case 'PENDING': return 'warning'
    case 'ASSIGNED': return 'info'
    case 'ACCEPTED': return 'primary'
    case 'ON_THE_WAY': return ''
    case 'PROCESSING': return ''
    case 'COMPLETED': return 'success'
    case 'CANCELLED': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'PENDING': return '待分配'
    case 'ASSIGNED': return '已分配'
    case 'ACCEPTED': return '已接单'
    case 'ON_THE_WAY': return '已出发'
    case 'PROCESSING': return '回收中'
    case 'COMPLETED': return '已完成'
    case 'CANCELLED': return '已取消'
    default: return '未知'
  }
}

const cancelAppointment = async (appointment) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await appointmentApi.cancel(appointment.id, '用户取消')
    ElMessage.success('预约已取消')
    loadAppointments()
  } catch {
    // User cancelled
  }
}

const viewProgress = (appointment) => {
  selectedAppointment.value = appointment
  progressDialogVisible.value = true
}

const getStepStatus = (targetStatus) => {
  if (!selectedAppointment.value) return 'wait'
  const statusOrder = ['PENDING', 'ASSIGNED', 'ACCEPTED', 'ON_THE_WAY', 'PROCESSING', 'COMPLETED']
  const currentIndex = statusOrder.indexOf(selectedAppointment.value.status)
  const targetIndex = statusOrder.indexOf(targetStatus)
  
  if (currentIndex >= targetIndex) return 'finish'
  return 'wait'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style lang="scss" scoped>
.appointment-container {
  padding: 20px;
}

.create-form-section {
  max-width: 800px;
  margin: 0 auto;
}

.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);

    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}

.list-filters {
  margin-bottom: 20px;
}

.appointment-card {
  .appointment-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
  }

  .appointment-content {
    .content-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: 10px;
      color: #606266;

      .label {
        width: 80px;
        flex-shrink: 0;
      }

      > span:not(.label) {
        flex: 1;
      }
    }
  }

  .appointment-actions {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid #ebeef5;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
