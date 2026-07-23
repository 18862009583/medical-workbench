import { createRouter, createWebHistory } from 'vue-router'
import AppLayout from '@/components/AppLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: AppLayout,
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('@/views/ProjectList.vue'),
        },
        {
          path: 'project/:id',
          name: 'caseList',
          component: () => import('@/views/CaseList.vue'),
        },
        {
          path: 'case/:id',
          name: 'caseDetail',
          component: () => import('@/views/CaseDetail.vue'),
        },
        {
          path: 'case/:caseId/material/:id',
          name: 'materialDetail',
          component: () => import('@/views/MaterialDetail.vue'),
        },
      ],
    },
  ],
})

export default router
