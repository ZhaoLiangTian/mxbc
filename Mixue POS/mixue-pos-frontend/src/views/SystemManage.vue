<template>
  <div class="system-manage">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="系统配置" name="config">
        <ConfigManage />
      </el-tab-pane>
      <el-tab-pane label="操作日志" name="log">
        <LogManage />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import ConfigManage from './ConfigManage.vue'
import LogManage from './LogManage.vue'

const activeTab = ref('config')
</script>

<style scoped>
.system-manage {
  padding: 20px;
}
</style>
