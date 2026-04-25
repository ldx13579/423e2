<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="logo">
            <el-icon size="32"><Trash /></el-icon>
            <span class="title">生活垃圾管理平台</span>
          </div>
          <el-menu
            :default-active="activeMenu"
            class="header-menu"
            mode="horizontal"
            router
            background-color="transparent"
            text-color="#fff"
            active-text-color="#ffd04b"
          >
            <el-menu-item index="/garbage-guide">
              <template #title>
                <el-icon><Search /></el-icon>
                <span>垃圾分类指南</span>
              </template>
            </el-menu-item>
            <el-menu-item index="/drop-point-map">
              <template #title>
                <el-icon><Location /></el-icon>
                <span>投放点地图</span>
              </template>
            </el-menu-item>
            <el-menu-item index="/points-center">
              <template #title>
                <el-icon><Coin /></el-icon>
                <span>积分中心</span>
              </template>
            </el-menu-item>
            <el-menu-item index="/appointment">
              <template #title>
                <el-icon><Calendar /></el-icon>
                <span>预约上门回收</span>
              </template>
            </el-menu-item>
            <el-sub-menu index="admin">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>后台管理</span>
              </template>
              <el-menu-item index="/collection-task">清运调度管理</el-menu-item>
              <el-menu-item index="/vehicle-management">车辆管理</el-menu-item>
              <el-menu-item index="/driver-management">司机管理</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.el-container {
  height: 100%;
}

.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0 20px;
  height: 60px !important;
  line-height: 60px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  color: #fff;
  font-size: 20px;
  font-weight: bold;
}

.logo .title {
  margin-left: 10px;
}

.header-menu {
  border-bottom: none;
  background: transparent;
}

.el-menu--horizontal > .el-menu-item {
  border-bottom: none;
  height: 60px;
  line-height: 60px;
}

.el-menu--horizontal > .el-sub-menu .el-sub-menu__title {
  height: 60px;
  line-height: 60px;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.page-container {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #303133;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
  display: inline-block;
}
</style>
