<template>
  <div class="page-case-detail">
    <div class="page-header">
      <div>
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">项目列表</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: `/project/${caseData.projectId}` }">{{ projectName }}</el-breadcrumb-item>
          <el-breadcrumb-item>{{ caseData.name }}</el-breadcrumb-item>
        </el-breadcrumb>
        <h2>{{ caseData.name }}</h2>
        <div class="header-meta">
          <el-tag :type="caseStatusType" size="small">{{ caseStatusText }}</el-tag>
          <span class="meta-text" v-if="materials.length > 0">{{ materials.length }} 个素材</span>
          <el-button link type="primary" size="small" @click="toggleCaseStatus">
            {{ caseData.status === 'DRAFT' ? '开始评审' : caseData.status === 'IN_REVIEW' ? '完成评审' : '重新打开' }}
          </el-button>
        </div>
      </div>
      <el-button type="primary" :icon="Upload" @click="showUpload = true">上传素材</el-button>
    </div>

    <!-- Filter bar -->
    <div class="toolbar">
      <div class="filter-group">
        <el-radio-group v-model="filterType" @change="fetchList" size="small">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="IMAGE"><el-icon><PictureFilled /></el-icon> 图片</el-radio-button>
          <el-radio-button value="DICOM"><el-icon><DataAnalysis /></el-icon> DICOM</el-radio-button>
          <el-radio-button value="STL"><el-icon><Box /></el-icon> 3D模型</el-radio-button>
        </el-radio-group>
        <el-select v-model="filterStatus" placeholder="状态" clearable size="small" style="width: 120px" @change="fetchList">
          <el-option label="可用" value="AVAILABLE" />
          <el-option label="加载中" value="LOADING" />
          <el-option label="错误" value="ERROR" />
          <el-option label="缺失" value="MISSING" />
        </el-select>
      </div>
      <el-checkbox v-model="compareMode" v-if="materials.length > 1">比较模式</el-checkbox>
    </div>

    <!-- Material grid -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="6" :md="6" :sm="12" v-for="m in materials" :key="m.id" style="margin-bottom: 16px">
        <el-card class="material-card" :class="{ selected: compareChecked.includes(m.id) }" shadow="hover" @click="compareMode ? toggleCheck(m.id) : goMaterial(m)">
          <div class="card-check-wrap" v-if="compareMode">
            <el-checkbox :model-value="compareChecked.includes(m.id)" @click.stop />
          </div>
          <div class="card-preview" :class="`preview-${m.type.toLowerCase()}`">
            <el-icon :size="40" v-if="m.type === 'IMAGE'"><PictureFilled /></el-icon>
            <el-icon :size="40" v-else-if="m.type === 'DICOM'"><DataAnalysis /></el-icon>
            <el-icon :size="40" v-else><Box /></el-icon>
          </div>
          <div class="card-body">
            <div class="card-name" :title="m.name">{{ m.name }}</div>
            <div class="card-meta-row">
              <el-tag :type="statusTag(m.status)" size="small">{{ statusText(m.status) }}</el-tag>
              <span class="card-size">{{ formatSize(m.fileSize) }}</span>
            </div>
            <div class="card-tags" v-if="m.tags">
              <el-tag v-for="t in parseTags(m.tags).slice(0, 3)" :key="t" size="small" class="mini-tag">{{ t }}</el-tag>
              <span v-if="parseTags(m.tags).length > 3" class="more-tag">+{{ parseTags(m.tags).length - 3 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && materials.length === 0" description="暂无素材，点击右上角「上传素材」开始添加">
      <el-button type="primary" @click="showUpload = true">上传素材</el-button>
    </el-empty>

    <!-- Review summary panel -->
    <div class="review-panel" v-if="materials.length > 0">
      <el-card shadow="never">
        <template #header>
          <div class="panel-header">
            <span>评审总览</span>
            <el-button type="primary" size="small" @click="showComparePanel = true" :disabled="compareChecked.length < 2">
              <el-icon><Connection /></el-icon> 素材比较 ({{ compareChecked.length }})
            </el-button>
          </div>
        </template>
        <el-table :data="materials" size="small" stripe highlight-current-row>
          <el-table-column prop="name" label="素材" min-width="160">
            <template #default="{ row }">
              <el-link type="primary" @click="goMaterial(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row.type === 'STL' ? 'warning' : row.type === 'DICOM' ? '' : 'success'" size="small" effect="plain">
                {{ row.type === 'IMAGE' ? '图片' : row.type === 'DICOM' ? 'DICOM' : 'STL' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tags" label="标签" min-width="150">
            <template #default="{ row }">
              <el-tag v-for="t in parseTags(row.tags)" :key="t" size="small" style="margin:1px 3px">{{ t }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" min-width="120" show-overflow-tooltip />
          <el-table-column prop="reviewConclusion" label="评审结论" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.reviewConclusion" class="conclusion-text">{{ row.reviewConclusion }}</span>
              <span v-else style="color: #c9cdd4">-</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- Upload Dialog -->
    <el-dialog v-model="showUpload" title="上传素材" width="540px" :close-on-click-modal="false">
      <el-form :model="uploadForm" label-width="80px">
        <el-form-item label="素材名称">
          <el-input v-model="uploadForm.name" placeholder="选填，默认使用文件名" maxlength="200" />
        </el-form-item>
        <el-form-item label="来源说明">
          <el-input v-model="uploadForm.source" placeholder="如：开源数据集、DICOM样本" maxlength="200" />
        </el-form-item>
        <el-form-item label="选择文件" required>
          <el-upload
            v-model:file-list="uploadForm.files"
            :auto-upload="false"
            :limit="10"
            list-type="text"
            accept=".jpg,.jpeg,.png,.dcm,.stl,.obj,.glb,.gltf"
            drag
            multiple
          >
            <el-icon class="el-icon--upload" :size="40"><UploadFilled /></el-icon>
            <div class="el-upload__text">拖拽文件或<em>点击上传</em></div>
            <template #tip>
              <div class="el-upload__tip">支持 JPG/PNG/DICOM(.dcm)/STL，单文件 ≤100MB，最多10个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUpload = false; resetUpload()">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="doUpload">上传</el-button>
      </template>
    </el-dialog>

    <!-- Compare Panel -->
    <el-dialog v-model="showComparePanel" title="素材比较" width="92%" top="3vh" :close-on-click-modal="false">
      <div class="compare-grid" v-if="compareList.length > 0">
        <div v-for="m in compareList" :key="m.id" class="compare-cell">
          <div class="compare-label">{{ m.name }}</div>
          <div class="compare-viewer">
            <img v-if="m.type === 'IMAGE'" :src="`/api/v1/materials/${m.id}/file`" class="compare-img" />
            <div v-else class="compare-alt">
              <el-icon :size="48"><DataAnalysis v-if="m.type === 'DICOM'" /><Box v-else /></el-icon>
              <p>{{ m.type === 'DICOM' ? 'DICOM 影像' : '3D 模型' }}</p>
              <el-button size="small" type="primary" @click="goMaterial(m)">在查看器中打开</el-button>
            </div>
          </div>
          <div class="compare-info">
            <el-tag v-for="t in parseTags(m.tags)" :key="t" size="small" style="margin:2px">{{ t }}</el-tag>
            <p v-if="m.reviewConclusion" class="compare-conclusion">{{ m.reviewConclusion }}</p>
          </div>
        </div>
      </div>
      <template #footer><el-button @click="showComparePanel = false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Upload, UploadFilled, PictureFilled, DataAnalysis, Box, Connection } from '@element-plus/icons-vue'
import { getCase } from '@/api/cases'
import { getProject } from '@/api/projects'
import { getMaterials, uploadMaterials } from '@/api/materials'
import { updateCase } from '@/api/cases'

const route = useRoute()
const router = useRouter()
const caseId = Number(route.params.id)
const caseData = ref<any>({ name: '', projectId: 0, status: 'DRAFT' })
const projectName = ref('')

const materials = ref<any[]>([])
const loading = ref(false)
const filterType = ref('')
const filterStatus = ref('')
const compareMode = ref(false)
const compareChecked = ref<number[]>([])

const showUpload = ref(false)
const showComparePanel = ref(false)
const uploading = ref(false)
const uploadForm = reactive({ files: [] as any[], name: '', source: '' })

const caseStatusType = computed(() => {
  const s = caseData.value.status
  return s === 'DRAFT' ? 'info' : s === 'IN_REVIEW' ? 'warning' : 'success'
})
const caseStatusText = computed(() => {
  const s = caseData.value.status
  return s === 'DRAFT' ? '草稿' : s === 'IN_REVIEW' ? '评审中' : '已完成'
})

const compareList = computed(() => materials.value.filter((m: any) => compareChecked.value.includes(m.id)))

function statusTag(s: string) { return s === 'AVAILABLE' ? 'success' : s === 'LOADING' ? 'warning' : s === 'ERROR' ? 'danger' : 'info' }
function statusText(s: string) { return s === 'AVAILABLE' ? '可用' : s === 'LOADING' ? '加载中' : s === 'ERROR' ? '错误' : '缺失' }
function formatSize(bytes: number) {
  if (!bytes) return ''
  if (bytes < 1024) return bytes + 'B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + 'KB'
  return (bytes / (1024 * 1024)).toFixed(1) + 'MB'
}
function parseTags(tags: string): string[] { return tags ? tags.split(',').filter(Boolean) : [] }

async function fetchCaseData() {
  try {
    const res: any = await getCase(caseId)
    caseData.value = res.data
    const projRes: any = await getProject(res.data.projectId)
    projectName.value = projRes.data.name
  } catch { /* ignore */ }
}

async function fetchList() {
  loading.value = true
  try {
    const params: any = {}
    if (filterType.value) params.type = filterType.value
    if (filterStatus.value) params.status = filterStatus.value
    const res: any = await getMaterials(caseId, params)
    materials.value = res.data.content || []
  } finally { loading.value = false }
}

async function doUpload() {
  if (uploadForm.files.length === 0) { ElMessage.warning('请选择文件'); return }
  uploading.value = true
  try {
    const formData = new FormData()
    uploadForm.files.forEach((f: any) => formData.append('files', f.raw || f))
    if (uploadForm.name) formData.append('name', uploadForm.name)
    if (uploadForm.source) formData.append('source', uploadForm.source)
    await uploadMaterials(caseId, formData)
    ElMessage.success('上传成功')
    showUpload.value = false
    resetUpload()
    fetchList()
  } finally { uploading.value = false }
}

function resetUpload() { uploadForm.files = []; uploadForm.name = ''; uploadForm.source = '' }

async function toggleCaseStatus() {
  const next = caseData.value.status === 'DRAFT' ? 'IN_REVIEW' : caseData.value.status === 'IN_REVIEW' ? 'COMPLETED' : 'DRAFT'
  try {
    await updateCase(caseId, { status: next })
    caseData.value.status = next
    ElMessage.success(`状态已切换为"${caseStatusText.value}"`)
  } catch { /* ignore */ }
}

function toggleCheck(id: number) {
  const idx = compareChecked.value.indexOf(id)
  if (idx >= 0) compareChecked.value.splice(idx, 1)
  else compareChecked.value.push(id)
}

function goMaterial(m: any) {
  if (!compareMode.value) router.push(`/case/${caseId}/material/${m.id}`)
}

onMounted(() => { fetchCaseData(); fetchList() })
</script>

<style scoped>
.page-case-detail { padding: 24px 32px; max-width: 1300px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 20px; }
.page-header h2 { font-size: 22px; font-weight: 600; color: #1d2129; margin-top: 6px; }
.header-meta { display: flex; align-items: center; gap: 10px; margin-top: 6px; }
.meta-text { font-size: 13px; color: #86909c; }
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.filter-group { display: flex; gap: 10px; align-items: center; }

.material-card { border-radius: 10px; transition: all 0.2s; border: 2px solid transparent; position: relative; }
.material-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.08); }
.material-card.selected { border-color: #409eff; box-shadow: 0 0 0 2px rgba(64,158,255,0.15); }
.card-check-wrap { position: absolute; top: 8px; right: 8px; z-index: 2; }
.card-preview { height: 120px; display: flex; align-items: center; justify-content: center; border-radius: 8px; margin-bottom: 10px; }
.preview-image { background: linear-gradient(135deg, #e8f4e8, #d4edd4); color: #52c41a; }
.preview-dicom { background: linear-gradient(135deg, #e8e8f4, #d8d8e8); color: #722ed1; }
.preview-stl { background: linear-gradient(135deg, #fef3e8, #fde8d0); color: #fa8c16; }
.card-body { padding: 0 4px; }
.card-name { font-weight: 600; font-size: 14px; color: #1d2129; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 6px; }
.card-meta-row { display: flex; align-items: center; justify-content: space-between; }
.card-size { font-size: 11px; color: #c9cdd4; }
.card-tags { margin-top: 6px; }
.mini-tag { margin-right: 2px; margin-bottom: 2px; }
.more-tag { font-size: 11px; color: #86909c; }

.review-panel { margin-top: 24px; }
.panel-header { display: flex; justify-content: space-between; align-items: center; }
.conclusion-text { color: #409eff; font-size: 13px; }

.compare-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 16px; }
.compare-cell { border: 1px solid #ebeef5; border-radius: 8px; padding: 12px; }
.compare-label { font-weight: 600; margin-bottom: 8px; font-size: 14px; }
.compare-viewer { height: 300px; background: #1a1a1a; border-radius: 6px; display: flex; align-items: center; justify-content: center; overflow: hidden; }
.compare-img { max-width: 100%; max-height: 100%; object-fit: contain; }
.compare-alt { text-align: center; color: #ccc; }
.compare-alt p { margin: 8px 0; }
.compare-info { margin-top: 8px; }
.compare-conclusion { margin-top: 6px; font-size: 13px; color: #409eff; }
</style>
