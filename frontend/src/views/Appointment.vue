<template>
  <div class="appointment">
    <div class="page-container">
      <div class="page-title">预约上门回收</div>
      
      <el-tabs v-model="activeTab" class="appointment-tabs">
        <el-tab-pane label="新建预约" name="create">
          <el-card>
            <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" style="max-width: 600px">
              <el-form-item label="垃圾类型" prop="garbageType">
                <el-select v-model="form.garbageType" placeholder="请选择垃圾类型" style="width: 100%">
                  <el-option label="大件垃圾" value="大件垃圾" />
                  <el-option label="废旧家具" value="废旧家具" />
                  <el-option label="废旧家电" value="废旧家电" />
                  <el-option label="可回收物" value="可回收物" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
              <el-form-item label="物品描述" prop="description">
                <el-input 
                  v-model="form.description" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="请详细描述您要回收的物品"
                />
              </el-form-item>
              <el-form-item label="回收地址" prop="address">
                <el-input v-model="form.address" placeholder="请输入详细地址" />
              </el-form-item>
              <el-form-item label="预约时间" prop="appointmentTime">
                <el-date-picker
                  v-model="form.appointmentTime"
                  type="datetime"
                  placeholder="请选择预约时间"
                  style="width: 100%"
                  :disabled-date="disabledDate"
                  format="YYYY-MM-DD HH:mm"
                  value-format="YYYY-MM-DD HH:mm:ss"
                />
              </el-form-item>
              <el-form-item label="联系人" prop="contactName">
                <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
              </el-form-item>
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
              </el-form-item>
              <el-form-item label="备注">
                <el-input v-model="form.remark" type="textarea" placeholder="其他备注信息" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSubmit">
                  <el-icon><Plus /></el-icon>
                  提交预约
                </el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-tab-pane>

        <el-tab-pane label="我的预约" name="list">
          <el-table :data="appointments" style="width: 100%" v-loading="loading">
            <el-table-column prop="garbageType" label="垃圾类型" width="120" />
            <el-table-column prop="description" label="物品描述" show-overflow-tooltip />
            <el-table-column prop="address" label="回收地址" show-overflow-tooltip />
            <el-table-column prop="appointmentTime" label="预约时间" width="180">
              <template #default="scope">
                {{ formatTime(scope.row.appointmentTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="contactName" label="联系人" width="100" />
            <el-table-column prop="contactPhone" label="联系电话" width="130" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-button type="primary" link @click="showDetail(scope.row)">
                  详情
                </el-button>
                <el-button 
                  type="danger" 
                  link 
                  @click="handleCancel(scope.row)"
                  :disabled="scope.row.status >= 1"
                >
                  取消
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadAppointments"
            @current-change="loadAppointments"
            style="margin-top: 20px; text-align: right"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="垃圾类型">{{ currentAppointment.garbageType }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentAppointment.status)" size="small">
            {{ getStatusText(currentAppointment.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="物品描述" :span="2">{{ currentAppointment.description }}</el-descriptions-item>
        <el-descriptions-item label="回收地址" :span="2">{{ currentAppointment.address }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ formatTime(currentAppointment.appointmentTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="完成时间">
          {{ formatTime(currentAppointment.completeTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentAppointment.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentAppointment.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentAppointment.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { createAppointment, getUserAppointments, cancelAppointment } from '@/api/appointment'

const userId = ref(1)
const activeTab = ref('create')
const formRef = ref(null)
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const appointments = ref([])
const detailVisible = ref(false)

const form = reactive({
  garbageType: '',
  description: '',
  address: '',
  appointmentTime: null,
  contactName: '',
  contactPhone: '',
  remark: ''
})

const currentAppointment = reactive({
  garbageType: '',
  description: '',
  address: '',
  appointmentTime: '',
  completeTime: '',
  contactName: '',
  contactPhone: '',
  status: 0,
  remark: ''
})

const rules = {
  garbageType: [
    { required: true, message: '请选择垃圾类型', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入物品描述', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入回收地址', trigger: 'blur' }
  ],
  appointmentTime: [
    { required: true, message: '请选择预约时间', trigger: 'change' }
  ],
  contactName: [
    { required: true, message: '请输入联系人姓名', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '--'
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'success'
    case 3: return 'info'
    default: return ''
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 0: return '待处理'
    case 1: return '已接单'
    case 2: return '已完成'
    case 3: return '已取消'
    default: return '未知'
  }
}

const loadAppointments = async () => {
  loading.value = true
  try {
    const res = await getUserAppointments({
      userId: userId.value,
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    appointments.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await createAppointment({
          userId: userId.value,
          ...form
        })
        ElMessage.success('预约提交成功')
        resetForm()
        activeTab.value = 'list'
        loadAppointments()
      } catch (error) {
        console.error('提交预约失败:', error)
      }
    }
  })
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const showDetail = (row) => {
  Object.assign(currentAppointment, row)
  detailVisible.value = true
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await cancelAppointment(row.id, '用户主动取消')
    ElMessage.success('取消成功')
    loadAppointments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
    }
  }
}

onMounted(() => {
  loadAppointments()
})
</script>

<style scoped>
.appointment {
  height: 100%;
}

.appointment-tabs {
  margin-top: 20px;
}
</style>
