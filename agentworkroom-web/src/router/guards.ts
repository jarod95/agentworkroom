import type { Router } from 'vue-router'

export function setupGuards(router: Router) {
  router.beforeEach((to, from, next) => {
    // 设置页面标题
    const appTitle = import.meta.env.VITE_APP_TITLE
    if (to.meta.title) {
      document.title = `${to.meta.title} - ${appTitle}`
    } else {
      document.title = appTitle
    }
    next()
  })
}
