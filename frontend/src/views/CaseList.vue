<template>
  <div class="page-case-list">
    <div class="page-header">
      <div>
        <el-breadcrumb separator=">">
          <el-breadcrumb-item :to="{ path: '/' }">项目列表</el-breadcrumb-item>
          <el-breadcrumb-item>{{ projectName }}</el-breadcrumb-item>
        </el-breadcrumb>
        <h2>{{ projectName }}</h2>
        <div class="header-meta">
          <el-tag :type="projectStatus === 'ACTIVE' ? 'success' : 'info'" size="small">{{ projectStatus === 'ACTIVE' ? '进行中' : '已完成' }}</el-tag>
          <span class="meta-text">{{ cases.length }} 个病例</span>
        </div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建病例</el-button>
    </div>

    <!-- Case cards -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="8" v-for="c in cases" :key="c.id" style="margin-bottom: 16px">
        <el-card class="case-card" shadow="hover" @click="goDetail(c)">
          <div class="case-type-icon">
            <el-icon :size="28"><Reading /></el-icon>
          </div>
          <div class="case-name">{{ c.name }}</div>
          <div class="case-desc">{{ c.description || '暂无描述' }}</div>
          <div class="case-bottom">
            <el-tag :type="c.status === 'DRAFT' ? 'info' : c.status === 'IN_REVIEW' ? 'warning' : 'success'" size="small">
              {{ c.status === 'DRAFT' ? '草稿' : c.status === 'IN_REVIEW' ? '评审中' : '已完成' }}
            </el-tag>
            <span class="case-date">{{ formatDate(c.createdAt) }}</span>
            <span class="case-actions" @click.stop>
              <el-button link type="primary" size="small" :icon="Edit" @click="openEdit(c)" />
              <el-button link type="danger" size="small" :icon="Delete" @click="handleDelete(c)" />
            </span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && cases.length === 0" description="暂无病例" />

    <el-pagination
      v-if="total > pageSize"
      class="pagination"
      v-model:current-page="pageNum"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑病例' : '新建病例'" width="480px" :close-on-click-modal="false">
      <el-form :model="form" label-width="80px">
        <el-form-item label="病例名称" required>
          <el-input v-model="form.name" placeholder="如：术前CT评估" maxlength="200" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="病例描述（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Reading, Edit, Delete } from '@element-plus/icons-vue'
import { getCases, createCase, updateCase, deleteCase } from '@/api/cases'
import { getProject } from '@/api/projects'

const route = useRoute()
const router = useRouter()
const projectId = Number(route.params.id)
const projectName = ref('')
const projectStatus = ref('')

const cases = ref<any[]>([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const form = ref({ name: '', description: '' })

function formatDate(d: string) { return d ? d.replace('T', ' ').substring(0, 10) : '' }

async function fetchProject() {
  try {
    const res: any = await getProject(projectId)
    projectName.value = res.data.name
    projectStatus.value = res.data.status
  } catch { /* ignore */ }
}

async function fetchList() {
  loading.value = true
  try {
    const res: any = await getCases(projectId, { page: pageNum.value - 1, size: pageSize.value })
    cases.value = res.data.content || []
    total.value = res.data.totalElements || 0
  } finally { loading.value = false }
}

function openCreate() { editingId.value = null; form.value = { name: '', description: '' }; dialogVisible.value = true }
function openEdit(row: any) { editingId.value = row.id; form.value = { name: row.name, description: row.description || '' }; dialogVisible.value = true }

async function handleSubmit() {
  if (!form.value.name.trim()) { ElMessage.warning('请输入病例名称'); return }
  submitting.value = true
  try {
    editingId.value ? await updateCase(editingId.value, form.value) : await createCase(projectId, form.value)
    ElMessage.success(editingId.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchList()
  } finally { submitting.value = false }
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定删除病例"${row.name}"？`, '确认删除', { type: 'warning' })
    await deleteCase(row.id)
    ElMessage.success('删除成功')
    fetchList()
  } catch { /* cancelled */ }
}

function goDetail(row: any) { router.push(`/case/${row.id}`) }

onMounted(() => { fetchProject(); fetchList() })
</script>

<style scoped>
.page-case-list { padding: 24px 32px; max-width: 1200px; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 24px; }
.page-header h2 { font-size: 22px; font-weight: 600; color: #1d2129; margin-top: 8px; }
.header-meta { display: flex; align-items: center; gap: 12px; margin-top: 6px; }
.meta-text { font-size: 13px; color: #86909c; }
.case-card { cursor: pointer; border-radius: 10px; transition: all 0.2s; }
.case-card:hover { transform: translateY(-2px); box-shadow: 0 4px 16px rgba(0,0,0,0.08); }
.case-type-icon { width: 48px; height: 48px; background: #e8f3ff; color: #409eff; border-radius: 10px; display: flex; align-items: center; justify-content: center; margin-bottom: 12px; }
.case-name { font-size: 16px; font-weight: 600; color: #1d2129; margin-bottom: 8px; }
.case-desc { font-size: 13px; color: #4e5969; min-height: 36px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.case-bottom { margin-top: 14px; padding-top: 12px; border-top: 1px solid #f2f3f5; display: flex; align-items: center; gap: 8px; }
.case-date { font-size: 12px; color: #c9cdd4; margin-left: auto; }
.pagination { margin-top: 20px; justify-content: center; }
</style>
