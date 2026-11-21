import 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    /** 页面标题 */
    title: string
    /** 菜单图标 */
    icon?: string
    /** 是否在菜单中隐藏 */
    hidden?: boolean
    /** 是否缓存（keep-alive） */
    keepAlive?: boolean
    /** 权限标识 */
    permissions?: string[]
    /** 角色标识 */
    roles?: string[]
    /** 固定标签 */
    affix?: boolean
    /** 外链 */
    link?: string
    /** 面包屑中不可点击 */
    breadcrumbDisabled?: boolean
    /** 活跃菜单路径（详情页高亮对应菜单） */
    activeMenu?: string
  }
}

export {}
