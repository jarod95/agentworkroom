import type { RouteRecordRaw } from 'vue-router'
import DefaultLayout from '@/layouts/default/index.vue'

const businessRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    component: DefaultLayout,
    redirect: '/welcome',
    meta: { title: '智能体工作平台' },
    children: [
      {
        path: 'welcome',
        name: 'Welcome',
        component: () => import('@/views/welcome/index.vue'),
        meta: { title: '欢迎', icon: 'HomeFilled' },
      },
      {
        path: 'agent-chat/:agentChatId',
        name: 'AgentChat',
        component: () => import('@/views/business/agent-chat/index.vue'),
        meta: { title: '对话', icon: 'ChatDotRound' },
      },
      {
        path: 'workroom',
        name: 'Workroom',
        component: () => import('@/views/business/workroom/index.vue'),
        meta: { title: '工作', icon: 'Briefcase' },
      },
      {
        path: 'work-chat/:workChatId',
        name: 'WorkChat',
        component: () => import('@/views/business/workroom/index.vue'),
        meta: { title: '工作', icon: 'Briefcase' },
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/settings/index.vue'),
        meta: { title: '设置', icon: 'Setting' },
      },
      {
        path: 'help',
        name: 'Help',
        component: () => import('@/views/help/index.vue'),
        meta: { title: '帮助', icon: 'Document' },
      },
    ],
  },
]

export default businessRoutes
