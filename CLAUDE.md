# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Coding interview assignment for 圣德医疗 (Shengde Medical): **Medical DICOM, 3D Material and Plan Review Workbench** — a full-stack prototype for managing, viewing, comparing, and annotating medical images, DICOM data, and 3D models (STL) within a project/case context. Domain: cardiac procedure planning (TAVR/structural heart).

## Tech Stack (decided)

- **Backend**: Spring Boot 3.x + Java 17 + Maven + H2 (file mode) + Spring Data JPA
- **Frontend**: Vue 3 + TypeScript + Vite + Element Plus + Three.js (STL) + dicom-parser
- **State management**: Pinia
- **HTTP client**: Axios

See `docs/技术设计文档.md` for detailed module structure, data models, and API design.

## Available Demo Data

- **STL models** (`DEMO SET/stl/`): `aorta.stl`, `CB.stl`, `LA.stl`, `LVOT.stl` — cardiac structures, 4–14 MB each
- **DICOM data** (`DEMO SET/dicom/`): 3 de-identified sample DICOM files (2 CT + 1 MR), generated via pydicom
- **PNG images** (`DEMO SET/png/`): 4 simulated medical image screenshots (CT/MR/3D reconstruction/ultrasound views)

## Development Commands

```bash
# Backend
cd backend
mvn spring-boot:run          # Start backend (port 8080)

# Frontend
cd frontend
npm install                   # Install dependencies
npm run dev                   # Start dev server with HMR (port 5173, proxies /api to :8080)
npm run build                 # Production build
```

> **IDEA users**: When running from IDEA, the working directory is the project root. The application is configured for this (`./backend/data/`, `./backend/uploads/`). If running from CLI with `cd backend && mvn`, change the paths in `application.yml` back to `./data/` and `./uploads/`.

## Project Structure

```
backend/                      # Spring Boot 3.2 + Java 17 + H2 + JPA
frontend/                     # Vue 3 + TypeScript + Vite + Element Plus
DEMO SET/                     # Sample data files (STL + PNG + DICOM)
docs/                         # Design & planning documents
  ├── 需求分析文档.md          # Requirements analysis (users, scenarios, modules)
  ├── 技术设计文档.md          # Technical design (stack, data model, APIs, components)
  └── 开发计划.md              # 7-phase development plan (all completed)
```

## Design Documents

Before writing code, read `docs/` documents in order:
1. **需求分析文档** — target users (surgeons/radiologists/reviewers), 5 business scenarios, 6 functional modules
2. **技术设计文档** — data model (Project→Case→Material with JSON metadata), API endpoints (`/api/v1/...`), page routes, error handling strategy, trade-off decisions
3. **开发计划** — 7 phases: scaffolding → project CRUD → case CRUD → material management → 3D viewer → DICOM viewer + comparison → review + docs + delivery

## Demo Data Initialization

On first startup, `DataInitializer.java` auto-populates the database with 1 project, 2 cases, and 13 materials (STL/PNG/DICOM) copied from `DEMO SET/`. All materials include pre-filled tags, notes, and review conclusions. Subsequent startups skip initialization if data already exists.

## Key Design Decisions

- **Single Material table** with JSON metadata field (vs. separate tables per type) — simpler, sufficient for prototype
- **Browser-side DICOM parsing** (dicom-parser) — keeps backend stateless, only metadata/thumbnail extraction needed
- **H2 file mode** — zero-config startup for demo; production would migrate to PostgreSQL
- **No authentication** — explicitly out of scope per requirements
- **Local file storage** — paths stored in DB; no OSS/MinIO needed for prototype
