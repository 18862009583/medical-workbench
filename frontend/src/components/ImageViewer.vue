<template>
  <div class="image-viewer">
    <img :src="filePath" :alt="name" class="preview-image" @error="onError" @load="onLoad" />
    <div v-if="error" class="image-error">
      <el-alert title="图片加载失败" type="error" show-icon :closable="false" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

defineProps<{
  filePath: string
  name: string
}>()

const error = ref(false)

function onError() {
  error.value = true
}

function onLoad() {
  error.value = false
}
</script>

<style scoped>
.image-viewer {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  background: #1a1a1a;
  border-radius: 8px;
  overflow: hidden;
}
.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}
.image-error {
  padding: 40px;
}
</style>
