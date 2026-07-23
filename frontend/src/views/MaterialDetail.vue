<template>
  <div class="page-material-detail">
    <div class="page-header">
      <div>
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">项目列表</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: `/case/${caseId}` }">素材列表</el-breadcrumb-item>
          <el-breadcrumb-item>{{ material.name }}</el-breadcrumb-item>
        </el-breadcrumb>
        <h2>{{ material.name }}</h2>
        <div class="header-meta">
          <el-tag :type="material.type === 'STL' ? 'warning' : material.type === 'DICOM' ? '' : 'success'" size="small">
            {{ material.type === 'IMAGE' ? '图片' : material.type === 'DICOM' ? 'DICOM 影像' : '3D 模型 (STL)' }}
          </el-tag>
          <el-tag :type="statusTag(material.status)" size="small">{{ statusText(material.status) }}</el-tag>
          <span class="meta-text">{{ formatSize(material.fileSize) }}</span>
        </div>
      </div>
      <el-button @click="router.push(`/case/${caseId}`)">
        <el-icon><ArrowLeft /></el-icon> 返回素材列表
      </el-button>
    </div>

    <el-row :gutter="20">
      <!-- Viewer -->
      <el-col :span="16">
        <div class="viewer-container">
          <Model3DViewer
            v-if="material.type === 'STL'"
            :file-paths="[`/api/v1/materials/${materialId}/file`]"
            :model-names="[material.name || 'STL模型']"
          />
          <DicomViewer
            v-else-if="material.type === 'DICOM'"
            :file-path="`/api/v1/materials/${materialId}/file`"
          />
          <ImageViewer
            v-else
            :file-path="`/api/v1/materials/${materialId}/file`"
            :name="material.name"
          />
        </div>
      </el-col>

      <!-- Info & Edit Panel -->
      <el-col :span="8">
        <el-card class="info-card" shadow="never">
          <template #header><span class="card-title">素材信息</span></template>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="名称">{{ material.name }}</el-descriptions-item>
            <el-descriptions-item label="类型">{{ material.type === 'IMAGE' ? '图片' : material.type === 'DICOM' ? 'DICOM' : 'STL' }}</el-descriptions-item>
            <el-descriptions-item label="大小">{{ formatSize(material.fileSize) }}</el-descriptions-item>
            <el-descriptions-item label="来源">{{ material.source || '-' }}</el-descriptions-item>
            <el-descriptions-item label="上传时间">{{ formatDate(material.createdAt) }}</el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-card class="edit-card" shadow="never">
          <template #header><span class="card-title">标签</span></template>
          <div class="tag-area">
            <el-tag
              v-for="tag in tagList" :key="tag"
              closable class="edit-tag"
              @close="removeTag(tag)"
            >{{ tag }}</el-tag>
            <el-input
              v-if="showTagInput"
              ref="tagInputRef"
              v-model="tagInput"
              size="small"
              style="width: 90px"
              @blur="addTag"
              @keyup.enter="addTag"
            />
            <el-button v-else size="small" @click="openTagInput">+ 添加标签</el-button>
          </div>
        </el-card>

        <el-card class="edit-card" shadow="never">
          <template #header><span class="card-title">备注</span></template>
          <el-input
            v-model="notes"
            type="textarea"
            :rows="3"
            placeholder="记录该素材的备注信息..."
            @blur="saveField('notes', notes)"
          />
        </el-card>

        <el-card class="edit-card conclusion-card" shadow="never">
          <template #header><span class="card-title">评审结论</span></template>
          <el-input
            v-model="reviewConclusion"
            type="textarea"
            :rows="4"
            placeholder="记录对该素材的评审结论，如：瓣环直径 26mm，建议选择 29mm 瓣膜..."
            @blur="saveField('reviewConclusion', reviewConclusion)"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getMaterial, updateMaterial } from '@/api/materials'
import Model3DViewer from '@/components/Model3DViewer.vue'
import DicomViewer from '@/components/DicomViewer.vue'
import ImageViewer from '@/components/ImageViewer.vue'

const route = useRoute()
const router = useRouter()
const caseId = Number(route.params.caseId)
const materialId = Number(route.params.id)

const material = ref<any>({})
const notes = ref('')
const reviewConclusion = ref('')

const tagList = ref<string[]>([])
const showTagInput = ref(false)
const tagInput = ref('')
const tagInputRef = ref<any>()

function statusTag(s: string) { return s === 'AVAILABLE' ? 'success' : s === 'LOADING' ? 'warning' : s === 'ERROR' ? 'danger' : 'info' }
function statusText(s: string) { return s === 'AVAILABLE' ? '可用' : s === 'LOADING' ? '加载中' : s === 'ERROR' ? '错误' : '缺失' }
function formatSize(b: number) {
  if (!b) return '-'; if (b < 1024) return b + ' B'; if (b < 1024 * 1024) return (b / 1024).toFixed(1) + ' KB'
  return (b / (1024 * 1024)).toFixed(1) + ' MB'
}
function formatDate(d: string) { return d ? d.replace('T', ' ').substring(0, 16) : '' }

async function fetchMaterial() {
  try {
    const res: any = await getMaterial(materialId)
    material.value = res.data
    tagList.value = res.data.tags ? res.data.tags.split(',').filter(Boolean) : []
    notes.value = res.data.notes || ''
    reviewConclusion.value = res.data.reviewConclusion || ''
  } catch { /* ignore */ }
}

async function saveField(field: string, value: string) {
  try { await updateMaterial(materialId, { [field]: value }) } catch { /* ignore */ }
}

function openTagInput() { showTagInput.value = true; nextTick(() => tagInputRef.value?.focus()) }
async function addTag() {
  if (tagInput.value.trim()) { tagList.value.push(tagInput.value.trim()); tagInput.value = ''; await saveField('tags', tagList.value.join(',')) }
  showTagInput.value = false
}
async function removeTag(tag: string) { tagList.value = tagList.value.filter(t => t !== tag); await saveField('tags', tagList.value.join(',')) }

onMounted(fetchMaterial)
</script>

<style scoped>
.page-material-detail { padding: 24px 32px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.page-header h2 { font-size: 22px; font-weight: 600; color: #1d2129; margin-top: 6px; }
.header-meta { display: flex; align-items: center; gap: 10px; margin-top: 6px; }
.meta-text { font-size: 12px; color: #86909c; }
.viewer-container { min-height: 500px; }
.info-card, .edit-card { margin-bottom: 14px; border-radius: 10px; }
.card-title { font-weight: 600; font-size: 14px; }
.tag-area { display: flex; flex-wrap: wrap; align-items: center; gap: 4px; }
.edit-tag { margin-bottom: 4px; }
.conclusion-card { border-left: 3px solid #409eff; }
</style>
