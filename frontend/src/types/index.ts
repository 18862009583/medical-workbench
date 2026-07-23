export interface Project {
  id: number
  name: string
  description: string
  status: string
  caseCount?: number
  createdAt: string
  updatedAt: string
}

export interface CaseInfo {
  id: number
  projectId: number
  name: string
  description: string
  status: string
  materialCount?: number
  createdAt: string
  updatedAt: string
}

export interface Material {
  id: number
  caseId: number
  type: 'IMAGE' | 'DICOM' | 'STL'
  name: string
  filePath: string
  fileSize: number
  source: string
  status: 'AVAILABLE' | 'LOADING' | 'ERROR' | 'MISSING'
  tags: string
  notes: string
  reviewConclusion: string
  metadataJson: string | null
  createdAt: string
  updatedAt: string
}
