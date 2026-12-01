<script setup lang="ts">
import { onMounted, ref } from 'vue'

const status = ref('检查中')
async function check() {
  status.value = '检查中'
  try {
    const response = await fetch('/api/v1/health')
    if (!response.ok) throw new Error('Health check failed')
    const result = await response.json()
    status.value = result.data.status === 'UP' ? '数据库与算法服务已连接' : '服务暂不可用'
  } catch {
    status.value = '服务暂不可用'
  }
}
onMounted(check)
</script>

<template>
  <main>
    <h1>密影智诊</h1>
    <h2>开发环境</h2>
    <p role="status">{{ status }}</p>
    <button type="button" @click="check">重新检查</button>
  </main>
</template>
