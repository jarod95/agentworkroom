import type { RouteRecordRaw } from 'vue-router'
import staticRoutes from './static'
import businessRoutes from './modules/business'

const routes: RouteRecordRaw[] = [
  ...staticRoutes,
  ...businessRoutes,
]

export default routes
