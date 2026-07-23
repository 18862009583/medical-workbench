import api from './index'

export function getCases(projectId: number, params: { page?: number; size?: number }) {
  return api.get(`/projects/${projectId}/cases`, { params }) as Promise<any>
}

export function getCase(id: number) {
  return api.get(`/cases/${id}`) as Promise<any>
}

export function createCase(projectId: number, data: { name: string; description: string }) {
  return api.post(`/projects/${projectId}/cases`, data) as Promise<any>
}

export function updateCase(id: number, data: { name?: string; description?: string; status?: string }) {
  return api.put(`/cases/${id}`, data) as Promise<any>
}

export function deleteCase(id: number) {
  return api.delete(`/cases/${id}`) as Promise<any>
}
