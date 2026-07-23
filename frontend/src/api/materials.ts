import api from './index'

export function getMaterials(caseId: number, params?: { type?: string; status?: string }) {
  return api.get(`/cases/${caseId}/materials`, { params }) as Promise<any>
}

export function getMaterial(id: number) {
  return api.get(`/materials/${id}`) as Promise<any>
}

export function uploadMaterials(caseId: number, formData: FormData) {
  return api.post(`/cases/${caseId}/materials/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }) as Promise<any>
}

export function updateMaterial(id: number, data: { tags?: string; notes?: string; reviewConclusion?: string; status?: string }) {
  return api.put(`/materials/${id}`, data) as Promise<any>
}

export function deleteMaterial(id: number) {
  return api.delete(`/materials/${id}`) as Promise<any>
}
