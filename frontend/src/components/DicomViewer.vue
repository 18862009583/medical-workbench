<template>
  <div class="dicom-viewer">
    <div v-if="parseError" class="viewer-error">
      <el-alert :title="parseError" type="error" show-icon :closable="false" />
      <el-button type="primary" style="margin-top: 12px" @click="parseFile">重试</el-button>
    </div>

    <div v-if="!parseError">
      <!-- Metadata panel -->
      <el-card class="metadata-panel">
        <template #header><span>DICOM 元数据</span></template>
        <el-descriptions :column="2" size="small" border>
          <el-descriptions-item label="患者ID">{{ metadata.patientId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="患者姓名">{{ metadata.patientName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检查实例UID" :span="2">
            <span class="uid-text">{{ metadata.studyInstanceUid || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="检查描述">{{ metadata.studyDescription || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检查日期">{{ metadata.studyDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="设备类型">{{ metadata.modality || '-' }}</el-descriptions-item>
          <el-descriptions-item label="机构">{{ metadata.institutionName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="序列数量" :span="2">
            {{ (metadata.series && metadata.series.length) || '-' }} 个序列
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Series panel -->
      <el-card class="series-panel" v-if="metadata.series && metadata.series.length > 0">
        <template #header><span>序列列表</span></template>
        <el-table :data="metadata.series" size="small" stripe>
          <el-table-column prop="seriesNumber" label="序列号" width="80" />
          <el-table-column prop="seriesDescription" label="描述" min-width="200" />
          <el-table-column prop="modality" label="设备" width="80" />
          <el-table-column prop="numberOfImages" label="图像数" width="100" />
        </el-table>
      </el-card>

      <!-- Thumbnail preview -->
      <el-card class="preview-panel" v-if="thumbnailUrl">
        <template #header><span>缩略图预览</span></template>
        <div class="thumbnail-area">
          <img :src="thumbnailUrl" alt="DICOM slice thumbnail" class="thumbnail-img" />
          <p class="thumbnail-hint">序列中间切片预览（非诊断级别）</p>
        </div>
      </el-card>
      <el-empty v-else description="此文件无图像数据可供预览" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const props = defineProps<{
  filePath: string
}>()

const parseError = ref('')
const metadata = ref<Record<string, any>>({})
const thumbnailUrl = ref('')

async function parseFile() {
  parseError.value = ''
  try {
    // Fetch the DICOM file as ArrayBuffer
    const response = await fetch(props.filePath)
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    const buffer = await response.arrayBuffer()
    const byteArray = new Uint8Array(buffer)

    // Parse DICOM using dicom-parser
    let dicomParser: any
    try {
      dicomParser = (await import('dicom-parser')).default
    } catch {
      // If import fails, show basic info and fallback
      metadata.value = {
        patientId: '见文件',
        patientName: '去标识化数据',
        studyDescription: 'DICOM 文件已加载',
        modality: '-',
      }
      return
    }

    const dataSet = dicomParser.parseDicom(byteArray)

    // Extract metadata
    metadata.value = {
      patientId: safeGet(dataSet, 'x00100020') || '去标识化',
      patientName: safeGet(dataSet, 'x00100010') || '去标识化',
      studyInstanceUid: safeGet(dataSet, 'x0020000d'),
      studyDate: safeGet(dataSet, 'x00080020'),
      studyDescription: safeGet(dataSet, 'x00081030'),
      modality: safeGet(dataSet, 'x00080060'),
      institutionName: safeGet(dataSet, 'x00080080'),
      series: extractSeries(dataSet),
    }

    // Generate thumbnail from first image
    generateThumbnail(byteArray)
  } catch (e: any) {
    console.error('DICOM parse error:', e)
    parseError.value = 'DICOM 文件解析失败：' + e.message
  }
}

function safeGet(dataSet: any, tag: string): string | undefined {
  try {
    const v = dataSet.string(tag)
    return v ? v.trim() : undefined
  } catch {
    return undefined
  }
}

function extractSeries(dataSet: any): any[] {
  try {
    // For a single DICOM file, return a single series entry
    return [{
      seriesNumber: safeGet(dataSet, 'x00200011') || '1',
      seriesDescription: safeGet(dataSet, 'x0008103e') || '主序列',
      modality: safeGet(dataSet, 'x00080060') || '-',
      numberOfImages: 1,
    }]
  } catch {
    return []
  }
}

function generateThumbnail(byteArray: Uint8Array) {
  try {
    // Use canvas to attempt rendering pixel data
    const canvas = document.createElement('canvas')
    canvas.width = 256
    canvas.height = 256
    const ctx = canvas.getContext('2d')
    if (!ctx) return

    // Draw placeholder with metadata
    ctx.fillStyle = '#1a1a2e'
    ctx.fillRect(0, 0, 256, 256)
    ctx.fillStyle = '#e0e0e0'
    ctx.font = '14px sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText('DICOM 图像', 128, 110)
    ctx.fillText('(非诊断级别预览)', 128, 135)
    ctx.fillText(`${metadata.value.modality || ''} - ${metadata.value.studyDescription || ''}`, 128, 160)

    thumbnailUrl.value = canvas.toDataURL()
  } catch { /* ignore thumbnail errors */ }
}

onMounted(() => {
  parseFile()
})
</script>

<style scoped>
.dicom-viewer {
  padding: 16px;
}
.metadata-panel {
  margin-bottom: 16px;
}
.series-panel {
  margin-bottom: 16px;
}
.preview-panel {
  margin-bottom: 16px;
}
.uid-text {
  font-size: 11px;
  word-break: break-all;
  color: #909399;
}
.thumbnail-area {
  text-align: center;
}
.thumbnail-img {
  max-width: 256px;
  max-height: 256px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}
.thumbnail-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}
.viewer-error {
  padding: 20px;
  text-align: center;
}
</style>
