<template>
  <div class="viewer-3d">
    <div v-if="error" class="viewer-error">
      <el-alert :title="error" type="error" show-icon :closable="false" />
      <el-button type="primary" style="margin-top: 12px" @click="initScene">重试</el-button>
    </div>

    <div v-if="loading && !error" class="viewer-loading">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>正在加载3D模型...</p>
    </div>

    <div ref="containerRef" class="canvas-container" v-show="!error"></div>

    <div class="viewer-toolbar" v-if="!error">
      <el-button-group>
        <el-button size="small" @click="resetView" title="复位视角">复位</el-button>
        <el-button size="small" @click="toggleWireframe">{{ wireframe ? '实体' : '线框' }}</el-button>
      </el-button-group>
      <span class="hint">鼠标拖动旋转 | 滚轮缩放 | 右键平移</span>
    </div>

    <div class="model-toggle-panel" v-if="models.length > 1">
      <div class="panel-title">模型显隐</div>
      <el-checkbox
        v-for="(m, i) in models"
        :key="i"
        v-model="m.visible"
        :label="m.name"
        size="small"
        @change="updateVisibility(i)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { STLLoader } from 'three/examples/jsm/loaders/STLLoader.js'

const props = defineProps<{
  filePaths: string[]
  modelNames?: string[]
}>()

const containerRef = ref<HTMLDivElement>()
const loading = ref(true)
const error = ref('')
const wireframe = ref(false)
const models = ref<{ name: string; mesh: THREE.Mesh; visible: boolean }[]>([])

let scene: THREE.Scene | null = null
let camera: THREE.PerspectiveCamera | null = null
let renderer: THREE.WebGLRenderer | null = null
let controls: OrbitControls | null = null
let animationId = 0
let modelCount = 0
const colors = [0x66ccff, 0xff9966, 0x99cc99, 0xff9999, 0xcccc99, 0xcc99cc]

function initScene() {
  if (!containerRef.value) return
  error.value = ''
  loading.value = true
  models.value = []
  modelCount = 0

  // Dispose old scene
  if (renderer) {
    renderer.dispose()
    if (containerRef.value.firstChild) {
      containerRef.value.removeChild(containerRef.value.firstChild)
    }
  }
  if (animationId) cancelAnimationFrame(animationId)

  try {
    scene = new THREE.Scene()
    scene.background = new THREE.Color(0x2c2c2c)

    const width = containerRef.value.clientWidth || 800
    const height = containerRef.value.clientHeight || 600
    camera = new THREE.PerspectiveCamera(45, width / height, 0.1, 1000)
    camera.position.set(50, 30, 80)

    renderer = new THREE.WebGLRenderer({ antialias: true })
    renderer.setSize(width, height)
    renderer.setPixelRatio(window.devicePixelRatio)
    containerRef.value.appendChild(renderer.domElement)

    // Lights
    scene.add(new THREE.AmbientLight(0xffffff, 0.6))
    const dirLight = new THREE.DirectionalLight(0xffffff, 0.8)
    dirLight.position.set(0, 1, 1)
    scene.add(dirLight)
    const dirLight2 = new THREE.DirectionalLight(0xffffff, 0.4)
    dirLight2.position.set(0, -0.5, -0.5)
    scene.add(dirLight2)

    // Grid
    const gridHelper = new THREE.GridHelper(100, 20, 0x444444, 0x333333)
    scene.add(gridHelper)

    // Controls
    controls = new OrbitControls(camera, renderer.domElement)
    controls.enableDamping = true
    controls.dampingFactor = 0.1

    // Load all STLs
    const loader = new STLLoader()
    const paths = props.filePaths
    const names = props.modelNames || paths.map((p, i) => `模型 ${i + 1}`)

    const promises = paths.map((path, i) => {
      return new Promise<void>((resolve, reject) => {
        loader.load(
          path,
          (geometry) => {
            const material = new THREE.MeshPhongMaterial({
              color: colors[i % colors.length],
              specular: 0x111111,
              shininess: 30,
              transparent: true,
              opacity: 0.85,
              wireframe: wireframe.value,
            })
            const mesh = new THREE.Mesh(geometry, material)
            mesh.name = names[i]
            scene!.add(mesh)
            models.value.push({ name: names[i], mesh, visible: true })
            modelCount++
            resolve()
          },
          undefined,
          (err) => {
            console.error(`Failed to load ${path}:`, err)
            reject(err)
          }
        )
      })
    })

    Promise.allSettled(promises).then((results) => {
      loading.value = false
      const failed = results.filter((r) => r.status === 'rejected')
      if (failed.length > 0 && modelCount === 0) {
        error.value = '所有3D模型加载失败，请检查文件格式是否正确（仅支持STL）'
      } else if (failed.length > 0) {
        // Partial failure - don't set error, just some models missing
      }
      fitCameraToScene()
    })

    animate()
  } catch (e: any) {
    loading.value = false
    error.value = '3D场景初始化失败：' + e.message
  }
}

function animate() {
  animationId = requestAnimationFrame(animate)
  if (controls) controls.update()
  if (renderer && scene && camera) renderer.render(scene, camera)
}

function fitCameraToScene() {
  if (!scene || !camera || !controls) return
  const box = new THREE.Box3().setFromObject(scene)
  const size = box.getSize(new THREE.Vector3())
  const center = box.getCenter(new THREE.Vector3())
  const maxDim = Math.max(size.x, size.y, size.z)
  camera.position.set(center.x + maxDim * 0.8, center.y + maxDim * 0.5, center.z + maxDim * 1.2)
  camera.lookAt(center)
  controls.target.copy(center)
  controls.update()
}

function resetView() {
  fitCameraToScene()
}

function toggleWireframe() {
  wireframe.value = !wireframe.value
  models.value.forEach((m) => {
    const mat = m.mesh.material as THREE.MeshPhongMaterial
    mat.wireframe = wireframe.value
  })
}

function updateVisibility(index: number) {
  const model = models.value[index]
  if (model) model.mesh.visible = model.visible
}

function onResize() {
  if (!containerRef.value || !renderer || !camera) return
  const w = containerRef.value.clientWidth
  const h = containerRef.value.clientHeight
  camera.aspect = w / h
  camera.updateProjectionMatrix()
  renderer.setSize(w, h)
}

watch(() => props.filePaths, () => {
  if (props.filePaths.length > 0) {
    nextTick(initScene)
  }
}, { deep: true })

onMounted(() => {
  if (props.filePaths.length > 0) {
    nextTick(initScene)
  }
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  if (animationId) cancelAnimationFrame(animationId)
  if (renderer) renderer.dispose()
})
</script>

<style scoped>
.viewer-3d {
  position: relative;
  width: 100%;
  height: 100%;
  min-height: 400px;
  background: #2c2c2c;
  border-radius: 8px;
  overflow: hidden;
}
.canvas-container {
  width: 100%;
  height: 100%;
}
.viewer-loading,
.viewer-error {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #ccc;
  z-index: 10;
}
.viewer-toolbar {
  position: absolute;
  bottom: 12px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 10;
  background: rgba(0,0,0,0.6);
  padding: 6px 12px;
  border-radius: 6px;
}
.hint {
  color: #aaa;
  font-size: 12px;
}
.model-toggle-panel {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(0,0,0,0.7);
  padding: 10px 14px;
  border-radius: 6px;
  z-index: 10;
  color: #ddd;
  font-size: 13px;
}
.panel-title {
  font-weight: 500;
  margin-bottom: 6px;
  color: #fff;
}
.model-toggle-panel :deep(.el-checkbox) {
  display: block;
  margin-bottom: 4px;
  color: #ddd;
}
</style>
