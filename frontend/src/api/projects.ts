import api from './index'
import type { Project } from '@/types'

export function getProjects(params: { page?: number; size?: number; keyword?: string }) {
  return api.get('/projects', { params }) as Promise<any>
}

export function getProject(id: number) {
  return api.get(`/projects/${id}`) as Promise<any>
}

export function createProject(data: { name: string; description: string }) {
  return api.post('/projects', data) as Promise<any>
}

export function updateProject(id: number, data: { name: string; description: string }) {
  return api.put(`/projects/${id}`, data) as Promise<any>
}

export function deleteProject(id: number) {
  return api.delete(`/projects/${id}`) as Promise<any>
}
