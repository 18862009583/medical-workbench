# 医疗 DICOM、3D 素材与方案评审工作台

Medical DICOM / 3D Material Review Workbench — 面向心脏结构手术（TAVR/结构性心脏病）术前规划与方案评审的全栈 Web 原型。

## 核心功能

- **项目与病例管理**：以项目→病例的二级结构组织医疗素材，支持项目/病例的创建、编辑、删除
- **多类型素材管理**：统一管理图片、DICOM 影像、STL 三维心脏解剖模型三种素材类型
- **素材浏览与筛选**：按类型（图片/DICOM/STL）和状态（可用/错误/缺失）筛选，支持标签和备注
- **DICOM 元数据查看**：浏览器端解析 DICOM 文件，展示患者信息、检查参数、序列列表及缩略图预览
- **3D 模型交互查看**：基于 Three.js 的 WebGL 渲染，支持旋转、缩放、平移、视角复位、模型显隐切换
- **素材比较与评审**：图片并列对比视图，素材标签、备注和评审结论的录入与追溯

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + TypeScript + Vite + Element Plus + Pinia |
| 3D 渲染 | Three.js + STLLoader |
| DICOM 解析 | dicom-parser（浏览器端） |
| 后端 | Spring Boot 3.2 + Java 17 |
| 数据持久化 | H2 Database（file mode），Spring Data JPA |
| 构建工具 | Maven (后端) + Vite (前端) |

## 快速启动

### 环境要求

- JDK 17+
- Node.js 18+
- Maven 3.3+

### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端运行在 http://localhost:8080，H2 控制台 http://localhost:8080/h2-console

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 http://localhost:5173，API 请求自动代理到后端 8080 端口。

### 3. 演示数据（自动预置）

首次启动后端时，`DataInitializer` 会自动从 `DEMO SET/` 复制素材文件并创建演示数据，无需手动上传：

- **1 个项目**：TAVR-2026-张某某（进行中）
- **2 个病例**：术前CTA评估（评审中，11个素材）+ 术后随访评估（草稿，2个素材）
- **13 个素材**：4个STL心脏模型 + 4张影像截图 + 3个DICOM文件 + 2张随访影像
- 所有素材已预填标签、备注和评审结论

### 4. 手动上传素材

也可以自行上传素材文件。项目已内置心脏 STL 模型示例数据（`DEMO SET/stl/`）：

- `aorta.stl` — 主动脉模型（3.8 MB）
- `CB.stl` — 钙化灶模型（4.1 MB）
- `LA.stl` — 左心房模型（14 MB）
- `LVOT.stl` — 左室流出道模型（7.7 MB）

### DICOM 样本数据

本项目使用去标识化的开源 DICOM 样本数据。推荐数据来源：

- **TCIA (The Cancer Imaging Archive)**：https://www.cancerimagingarchive.net/ — 需注册，提供大量去标识化影像数据集
- **Slicer Sample Data**：https://www.slicer.org/ — 3D Slicer 项目提供的示例 DICOM 数据
- **OsiriX DICOM datasets**：https://www.osirix-viewer.com/resources/dicom-image-library/

获取 DICOM 数据后，放置于 `DEMO SET/dicom/` 目录，使用时通过前端上传功能导入系统。所有数据均已去标识化，仅用于原型开发和技术验证。

## 模块划分

```
backend/
├── entity/        JPA 实体（Project, Case, Material）
├── repository/    Spring Data JPA 数据访问层
├── service/       业务逻辑层
├── controller/    REST 控制器
├── dto/           数据传输对象
├── config/        CORS 配置
├── common/        统一响应格式
└── exception/     全局异常处理

frontend/src/
├── api/           Axios API 封装层
├── components/    可复用组件（Model3DViewer, DicomViewer, ImageViewer）
├── views/         页面视图（ProjectList, CaseList, CaseDetail, MaterialDetail）
├── router/        Vue Router 路由配置
├── stores/        Pinia 状态管理
├── types/         TypeScript 类型定义
└── utils/         工具函数
```

## 技术取舍说明

| 决策 | 理由 |
|------|------|
| H2 file mode 而非 PostgreSQL | 原型阶段零配置启动，生产迁移仅需修改 datasource 配置 |
| 单表 Material + JSON 字段 | 三种素材类型共有字段多，特有字段少，单表方案更简洁 |
| 浏览器端解析 DICOM | 减少后端复杂度，仅解析元数据和缩略图，性能可接受 |
| 本地文件存储 | 原型无需引入 OSS/MinIO |
| 不做用户认证 | 需求明确无此要求 |

## 已知问题

- 大尺寸 STL 文件（>20MB）加载时可能出现短暂卡顿，建议使用 Three.js 的 LoadingManager 进行优化
- DICOM 解析依赖浏览器内存，大型 DICOM 文件（>200MB）可能因浏览器限制无法加载
- 项目当前为单用户原型，未实现并发编辑冲突处理
- STL 模型颜色/材质预设为固定配色方案
- 仅支持 STL 格式的 3D 模型，OBJ/GLB/GLTF 格式在上传接口中接受但前端查看器暂未适配

## 真实医疗场景需补充的能力

此处记录原型与真实医疗软件之间的差距，供后续迭代参考：

1. **权限与角色体系**：医生、影像科医师、评审专家等不同角色的数据访问控制
2. **审计日志**：完整的操作审计链路（谁、何时、对哪个病例做了什么），满足 HIPAA/个保法合规
3. **患者隐私保护**：DICOM 数据自动脱敏管道（清除 PHI 字段）、数据加密存储与传输
4. **合规认证**：医疗器械软件注册（NMPA 二类/三类）、数据安全认证
5. **多人协作**：WebSocket 实时协同标注、操作锁、冲突解决
6. **数据备份与灾难恢复**：医疗数据的不可丢失性保障
