<template>
  <div class="garbage-guide-container">
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="请输入垃圾名称，如：电池、塑料瓶"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
      <div class="voice-search-btn">
        <el-button :type="isRecording ? 'danger' : 'warning'" @click="toggleVoiceSearch">
          <el-icon><Microphone /></el-icon>
          <span>{{ isRecording ? '停止录音' : '语音搜索' }}</span>
        </el-button>
      </div>
    </div>

    <div class="categories-section">
      <h3 class="section-title">垃圾分类</h3>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" v-for="category in categories" :key="category.id">
          <div class="category-card" @click="selectCategory(category)">
            <div class="category-icon" :style="{ backgroundColor: category.color || '#409EFF' }">
              <el-icon size="36" v-if="category.name === '可回收物'"><Box /></el-icon>
              <el-icon size="36" v-else-if="category.name === '有害垃圾'"><Warning /></el-icon>
              <el-icon size="36" v-else-if="category.name === '厨余垃圾'"><Cpu /></el-icon>
              <el-icon size="36" v-else><Document /></el-icon>
            </div>
            <div class="category-name">{{ category.name }}</div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="result-section" v-if="searchResults.length > 0">
      <h3 class="section-title">搜索结果</h3>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" v-for="item in searchResults" :key="item.id">
          <div class="garbage-item-card" @click="showItemDetail(item)">
            <el-image
              class="item-image"
              :src="item.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('垃圾分类 ' + item.name + ' 示例图片') + '&image_size=square'"
              fit="cover"
              :preview-src-list="[item.image || '']"
            />
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-category" :style="{ color: item.category?.color || '#409EFF' }">
                {{ item.category?.name }}
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="detail-section" v-if="selectedItem">
      <el-dialog
        v-model="detailDialogVisible"
        title="垃圾详情"
        width="500px"
        :before-close="closeDetailDialog"
      >
        <div class="detail-content">
          <div class="detail-image">
            <el-image
              :src="selectedItem.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('垃圾分类 ' + selectedItem.name + ' 示例图片') + '&image_size=square'"
              fit="cover"
              class="detail-img"
            />
          </div>
          <div class="detail-info">
            <h3 class="detail-name">{{ selectedItem.name }}</h3>
            <el-tag :type="getCategoryTagType(selectedItem.category?.name)" size="large">
              {{ selectedItem.category?.name }}
            </el-tag>
            <div class="detail-description" v-if="selectedItem.description">
              <h4>说明：</h4>
              <p>{{ selectedItem.description }}</p>
            </div>
            <div class="detail-tips" v-if="selectedItem.tips">
              <h4>投放贴士：</h4>
              <p>{{ selectedItem.tips }}</p>
            </div>
          </div>
        </div>
      </el-dialog>
    </div>

    <div class="category-items-section" v-if="selectedCategory && !searchKeyword">
      <h3 class="section-title">{{ selectedCategory.name }} - 常见垃圾</h3>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" v-for="item in categoryItems" :key="item.id">
          <div class="garbage-item-card" @click="showItemDetail(item)">
            <el-image
              class="item-image"
              :src="item.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('垃圾分类 ' + item.name + ' 示例图片') + '&image_size=square'"
              fit="cover"
            />
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { garbageApi } from '@/api'

const searchKeyword = ref('')
const isRecording = ref(false)
const categories = ref([])
const searchResults = ref([])
const categoryItems = ref([])
const selectedCategory = ref(null)
const selectedItem = ref(null)
const detailDialogVisible = ref(false)

const mockCategories = [
  { id: 1, name: '可回收物', nameEn: 'Recyclable', color: '#1296db', description: '适宜回收和资源利用的垃圾', sort: 1 },
  { id: 2, name: '有害垃圾', nameEn: 'Hazardous', color: '#e53935', description: '对人体健康或自然环境造成直接或潜在危害的垃圾', sort: 2 },
  { id: 3, name: '厨余垃圾', nameEn: 'Kitchen', color: '#43b02a', description: '日常生活产生的易腐性垃圾', sort: 3 },
  { id: 4, name: '其他垃圾', nameEn: 'Other', color: '#9e9e9e', description: '除上述垃圾之外的其他生活垃圾', sort: 4 }
]

const mockGarbageItems = [
  { id: 1, name: '塑料瓶', alias: '矿泉水瓶,饮料瓶', category: { id: 1, name: '可回收物', color: '#1296db' }, description: '空的塑料饮料瓶，需清空内容物', tips: '请将瓶内液体倒空后投放', sort: 1 },
  { id: 2, name: '旧报纸', alias: '报纸,废报纸', category: { id: 1, name: '可回收物', color: '#1296db' }, description: '旧报纸、杂志等纸质物品', tips: '请保持干燥，叠放整齐', sort: 2 },
  { id: 3, name: '废电池', alias: '电池,干电池', category: { id: 2, name: '有害垃圾', color: '#e53935' }, description: '废弃的电池产品', tips: '请投放到专门的有害垃圾收集点', sort: 1 },
  { id: 4, name: '过期药品', alias: '药品,过期药', category: { id: 2, name: '有害垃圾', color: '#e53935' }, description: '过期或失效的药品', tips: '请单独包装后投放', sort: 2 },
  { id: 5, name: '剩饭剩菜', alias: '剩饭,剩菜,餐厨垃圾', category: { id: 3, name: '厨余垃圾', color: '#43b02a' }, description: '日常生活产生的食物残渣', tips: '请沥干水分后投放', sort: 1 },
  { id: 6, name: '果皮', alias: '西瓜皮,香蕉皮,橘子皮', category: { id: 3, name: '厨余垃圾', color: '#43b02a' }, description: '水果皮、果核等', tips: '属于易腐垃圾，需单独投放', sort: 2 },
  { id: 7, name: '用过的纸巾', alias: '纸巾,卫生纸,湿巾', category: { id: 4, name: '其他垃圾', color: '#9e9e9e' }, description: '使用过的纸巾、卫生纸等', tips: '受污染的纸巾不可回收', sort: 1 },
  { id: 8, name: '陶瓷碎片', alias: '陶瓷,碎瓷片', category: { id: 4, name: '其他垃圾', color: '#9e9e9e' }, description: '破碎的陶瓷制品', tips: '请小心包裹，避免划伤', sort: 2 }
]

onMounted(() => {
  loadCategories()
})

const loadCategories = async () => {
  try {
    const res = await garbageApi.getCategories()
    if (res.data && res.data.length > 0) {
      categories.value = res.data
    } else {
      categories.value = mockCategories
    }
  } catch (error) {
    console.error('Failed to load categories:', error)
    categories.value = mockCategories
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    searchResults.value = []
    return
  }

  try {
    const res = await garbageApi.search(searchKeyword.value)
    if (res.data && res.data.length > 0) {
      searchResults.value = res.data
    } else {
      searchResults.value = mockGarbageItems.filter(
        item => item.name.includes(searchKeyword.value) || 
                (item.alias && item.alias.includes(searchKeyword.value))
      )
    }
    selectedCategory.value = null
  } catch (error) {
    console.error('Failed to search:', error)
    searchResults.value = mockGarbageItems.filter(
      item => item.name.includes(searchKeyword.value) || 
              (item.alias && item.alias.includes(searchKeyword.value))
    )
  }
}

const toggleVoiceSearch = () => {
  isRecording.value = !isRecording.value
  if (isRecording.value) {
    ElMessage.info('正在录音，请说话...')
    setTimeout(() => {
      const mockVoiceText = '电池是什么垃圾'
      handleVoiceSearch(mockVoiceText)
      isRecording.value = false
    }, 2000)
  }
}

const handleVoiceSearch = async (voiceText) => {
  try {
    const res = await garbageApi.voiceSearch(voiceText)
    if (res.data && res.data.length > 0) {
      searchResults.value = res.data
    } else {
      searchResults.value = mockGarbageItems.filter(
        item => item.name.includes('电池') || 
                (item.alias && item.alias.includes('电池'))
      )
    }
  } catch (error) {
    console.error('Voice search failed:', error)
    searchResults.value = mockGarbageItems.filter(
      item => item.name.includes('电池') || 
              (item.alias && item.alias.includes('电池'))
    )
  }
}

const selectCategory = async (category) => {
  selectedCategory.value = category
  searchKeyword.value = ''
  searchResults.value = []
  
  try {
    const res = await garbageApi.getItemsByCategory(category.id)
    if (res.data && res.data.length > 0) {
      categoryItems.value = res.data
    } else {
      categoryItems.value = mockGarbageItems.filter(item => item.category?.id === category.id)
    }
  } catch (error) {
    console.error('Failed to load category items:', error)
    categoryItems.value = mockGarbageItems.filter(item => item.category?.id === category.id)
  }
}

const showItemDetail = (item) => {
  selectedItem.value = item
  detailDialogVisible.value = true
}

const closeDetailDialog = () => {
  detailDialogVisible.value = false
}

const getCategoryTagType = (categoryName) => {
  switch (categoryName) {
    case '可回收物': return 'primary'
    case '有害垃圾': return 'danger'
    case '厨余垃圾': return 'success'
    default: return 'info'
  }
}
</script>

<style lang="scss" scoped>
.garbage-guide-container {
  padding: 20px;
}

.search-section {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

  .voice-search-btn {
    margin-top: 15px;
    text-align: center;
  }
}

.categories-section,
.result-section,
.category-items-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

  .section-title {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 2px solid #409EFF;
    display: inline-block;
  }
}

.category-card {
  text-align: center;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;

  &:hover {
    background: #f5f7fa;
    transform: translateY(-5px);
  }

  .category-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 15px;
    color: #fff;
  }

  .category-name {
    font-size: 16px;
    font-weight: bold;
    color: #303133;
  }
}

.garbage-item-card {
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
  }

  .item-image {
    width: 100%;
    height: 150px;
  }

  .item-info {
    padding: 15px;
    background: #fff;

    .item-name {
      font-size: 16px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 8px;
    }

    .item-category {
      font-size: 14px;
      color: #409EFF;
    }
  }
}

.detail-content {
  .detail-image {
    text-align: center;
    margin-bottom: 20px;

    .detail-img {
      width: 200px;
      height: 200px;
      border-radius: 8px;
      object-fit: cover;
    }
  }

  .detail-info {
    .detail-name {
      font-size: 24px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 15px;
    }

    .detail-description,
    .detail-tips {
      margin-top: 20px;

      h4 {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 10px;
      }

      p {
        color: #606266;
        line-height: 1.6;
      }
    }
  }
}
</style>
