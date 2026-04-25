<template>
  <div class="garbage-guide">
    <div class="page-container">
      <div class="page-title">垃圾分类指南</div>
      
      <el-tabs v-model="activeTab" class="guide-tabs">
        <el-tab-pane label="分类查询" name="search">
          <div class="search-section">
            <el-input
              v-model="searchKeyword"
              placeholder="请输入垃圾名称进行搜索"
              style="width: 300px; margin-right: 10px"
              clearable
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button type="success" @click="handleVoiceSearch">
              <el-icon><Microphone /></el-icon>
              语音搜索
            </el-button>
          </div>

          <el-row :gutter="20" class="result-section" v-if="searchResults.length > 0">
            <el-col :span="24" class="result-header">
              <div class="result-title">搜索结果</div>
            </el-col>
            <el-col :span="6" v-for="item in searchResults" :key="item.id">
              <el-card class="garbage-card" shadow="hover" @click="showDetail(item)">
                <div class="card-content">
                  <div class="garbage-name">{{ item.name }}</div>
                  <el-tag :type="getTypeTagType(item.typeId)" size="small">
                    {{ getTypeName(item.typeId) }}
                  </el-tag>
                  <div class="garbage-desc">{{ item.description }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>

        <el-tab-pane label="分类列表" name="list">
          <div class="filter-section">
            <el-select
              v-model="selectedTypeId"
              placeholder="选择垃圾类型"
              style="width: 200px; margin-right: 10px"
              clearable
              @change="handleTypeChange"
            >
              <el-option
                v-for="type in garbageTypes"
                :key="type.id"
                :label="type.name"
                :value="type.id"
              />
            </el-select>
          </div>

          <el-table :data="garbageList" style="width: 100%" v-loading="loading">
            <el-table-column prop="name" label="垃圾名称" width="200" />
            <el-table-column prop="typeId" label="垃圾类型" width="150">
              <template #default="scope">
                <el-tag :type="getTypeTagType(scope.row.typeId)" size="small">
                  {{ getTypeName(scope.row.typeId) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="searchCount" label="搜索次数" width="100" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button type="primary" link @click="showDetail(scope.row)">
                  详情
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
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            style="margin-top: 20px; text-align: right"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="detailVisible" title="垃圾详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="垃圾名称">{{ currentGarbage.name }}</el-descriptions-item>
        <el-descriptions-item label="垃圾类型">
          <el-tag :type="getTypeTagType(currentGarbage.typeId)" size="small">
            {{ getTypeName(currentGarbage.typeId) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="描述">{{ currentGarbage.description }}</el-descriptions-item>
        <el-descriptions-item label="投放提示">{{ currentGarbage.tips }}</el-descriptions-item>
        <el-descriptions-item label="搜索次数">{{ currentGarbage.searchCount }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getGarbageTypes, getGarbageList, searchGarbage, voiceSearchGarbage } from '@/api/garbage'

const activeTab = ref('search')
const searchKeyword = ref('')
const searchResults = ref([])
const garbageTypes = ref([])
const garbageList = ref([])
const selectedTypeId = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const detailVisible = ref(false)
const currentGarbage = reactive({
  id: null,
  name: '',
  typeId: null,
  description: '',
  tips: '',
  searchCount: 0
})

const typeMap = computed(() => {
  const map = {}
  garbageTypes.value.forEach(type => {
    map[type.id] = type.name
  })
  return map
})

const getTypeName = (typeId) => {
  return typeMap.value[typeId] || '未知类型'
}

const getTypeTagType = (typeId) => {
  switch (typeId) {
    case 1: return 'primary'
    case 2: return 'danger'
    case 3: return 'success'
    case 4: return 'info'
    default: return ''
  }
}

const loadGarbageTypes = async () => {
  try {
    const res = await getGarbageTypes()
    garbageTypes.value = res.data
  } catch (error) {
    console.error('加载垃圾类型失败:', error)
  }
}

const loadGarbageList = async () => {
  loading.value = true
  try {
    const res = await getGarbageList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      typeId: selectedTypeId.value
    })
    garbageList.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载垃圾列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  try {
    const res = await searchGarbage(searchKeyword.value)
    searchResults.value = res.data
    if (res.data.length === 0) {
      ElMessage.info('未找到相关垃圾信息')
    }
  } catch (error) {
    console.error('搜索失败:', error)
  }
}

const handleVoiceSearch = async () => {
  if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
    const recognition = new SpeechRecognition()
    recognition.continuous = false
    recognition.interimResults = false
    recognition.lang = 'zh-CN'

    ElMessage.info('正在听您说话...')

    recognition.onresult = async (event) => {
      const voiceText = event.results[0][0].transcript
      searchKeyword.value = voiceText
      ElMessage.success(`识别结果：${voiceText}`)
      
      try {
        const res = await voiceSearchGarbage(voiceText)
        searchResults.value = res.data
        if (res.data.length === 0) {
          ElMessage.info('未找到相关垃圾信息')
        }
      } catch (error) {
        console.error('语音搜索失败:', error)
      }
    }

    recognition.onerror = (event) => {
      console.error('语音识别错误:', event.error)
      ElMessage.error('语音识别失败，请重试')
    }

    recognition.start()
  } else {
    ElMessage.warning('您的浏览器不支持语音识别功能')
  }
}

const handleTypeChange = () => {
  currentPage.value = 1
  loadGarbageList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadGarbageList()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadGarbageList()
}

const showDetail = (garbage) => {
  Object.assign(currentGarbage, garbage)
  detailVisible.value = true
}

onMounted(() => {
  loadGarbageTypes()
  loadGarbageList()
})
</script>

<style scoped>
.garbage-guide {
  height: 100%;
}

.search-section {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
}

.result-section {
  margin-top: 20px;
}

.result-header {
  margin-bottom: 15px;
}

.result-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.garbage-card {
  cursor: pointer;
  margin-bottom: 20px;
  height: 180px;
}

.card-content {
  padding: 10px;
}

.garbage-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
}

.garbage-desc {
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.guide-tabs {
  margin-top: 20px;
}
</style>
