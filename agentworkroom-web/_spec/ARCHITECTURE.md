# Vue3 + ElementPlus 前端架构规范

> 本文档定义项目的目录结构、命名约定、样式规范、编码规范和通用组件设计原则，所有参与开发的成员必须严格遵守。

---

## 一、项目目录结构

```
project-root/
├── public/                         # 静态资源（不经过构建）
│   ├── favicon.ico
│   └── index.html
│
├── src/
│   ├── api/                        # ── 接口请求层 ──
│   │   ├── index.ts                # axios 实例 + 拦截器
│   │   ├── types/                  # 接口通用类型
│   │   │   └── global.d.ts         # PageResult、PageParams 等
│   │   └── modules/                # 按业务模块拆分
│   │       ├── system/
│   │       │   ├── user.ts
│   │       │   ├── role.ts
│   │       │   └── menu.ts
│   │       └── business/
│   │           ├── order.ts
│   │           └── product.ts
│   │
│   ├── assets/                     # ── 静态资源（经过构建）──
│   │   ├── images/                 # 图片
│   │   ├── icons/                  # SVG 图标
│   │   └── styles/                 # 全局样式
│   │       ├── variables.scss      # SCSS 变量（颜色、间距、字体）
│   │       ├── mixins.scss         # SCSS mixins
│   │       ├── reset.scss          # 样式重置
│   │       ├── element-override.scss # ElementPlus 覆盖样式
│   │       ├── transition.scss     # 全局过渡动画
│   │       └── index.scss          # 样式入口（按顺序 import 以上文件）
│   │
│   ├── components/                 # ── 全局通用组件 ──
│   │   ├── BaseTable/              # 通用表格
│   │   │   ├── index.vue
│   │   │   └── types.ts
│   │   ├── BaseForm/               # 通用表单
│   │   │   ├── index.vue
│   │   │   └── types.ts
│   │   ├── BaseDialog/             # 通用弹窗
│   │   │   └── index.vue
│   │   ├── BaseSearch/             # 通用搜索栏
│   │   │   └── index.vue
│   │   ├── BasePagination/         # 通用分页
│   │   │   └── index.vue
│   │   ├── DictTag/                # 字典标签
│   │   │   └── index.vue
│   │   ├── FileUpload/             # 文件上传
│   │   │   └── index.vue
│   │   ├── ImageUpload/            # 图片上传
│   │   │   └── index.vue
│   │   ├── RichEditor/             # 富文本
│   │   │   └── index.vue
│   │   └── SvgIcon/                # SVG 图标
│   │       └── index.vue
│   │
│   ├── composables/                # ── 组合式函数（通用 hooks）──
│   │   ├── useTable.ts             # 表格分页、加载、刷新
│   │   ├── useForm.ts              # 表单校验、提交、重置
│   │   ├── useDialog.ts            # 弹窗开关状态管理
│   │   ├── useDict.ts              # 字典数据获取
│   │   ├── usePermission.ts        # 按钮级权限
│   │   ├── useLoading.ts           # 加载状态
│   │   └── useClipboard.ts         # 复制
│   │
│   ├── directives/                 # ── 自定义指令 ──
│   │   ├── index.ts                # 统一注册
│   │   ├── permission.ts           # v-permission
│   │   ├── loading.ts              # v-loading
│   │   └── debounce.ts             # v-debounce
│   │
│   ├── enums/                      # ── 枚举常量 ──
│   │   ├── httpEnum.ts             # HTTP 状态码、请求方法
│   │   ├── roleEnum.ts             # 角色枚举
│   │   └── cacheEnum.ts            # 缓存 key 枚举
│   │
│   ├── layouts/                    # ── 布局 ──
│   │   ├── default/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   │       ├── Sidebar/
│   │   │       │   ├── index.vue
│   │   │       │   ├── SidebarItem.vue
│   │   │       │   └── Logo.vue
│   │   │       ├── Navbar/
│   │   │       │   ├── index.vue
│   │   │       │   ├── Breadcrumb.vue
│   │   │       │   ├── UserDropdown.vue
│   │   │       │   └── Fullscreen.vue
│   │   │       ├── TagsView/
│   │   │       │   └── index.vue
│   │   │       └── AppMain/
│   │   │           └── index.vue
│   │   └── blank/                  # 空白布局（登录、注册等）
│   │       └── index.vue
│   │
│   ├── plugins/                    # ── 插件注册 ──
│   │   ├── element-plus.ts         # ElementPlus 按需引入配置
│   │   ├── echarts.ts              # ECharts 注册
│   │   └── i18n.ts                 # 国际化（可选）
│   │
│   ├── router/                     # ── 路由 ──
│   │   ├── index.ts                # createRouter 实例
│   │   ├── guards.ts               # 路由守卫（权限、登录、标题）
│   │   ├── routes/                 # 静态路由
│   │   │   ├── index.ts            # 路由汇总
│   │   │   ├── static.ts           # 静态路由（登录、404等）
│   │   │   └── modules/            # 按模块拆分的动态路由
│   │   │       ├── system.ts
│   │   │       └── business.ts
│   │   └── helper/                 # 路由工具
│   │       └── asyncRoutes.ts      # 动态路由处理
│   │
│   ├── store/                      # ── 状态管理 (Pinia) ──
│   │   ├── index.ts                # createPinia 实例
│   │   └── modules/
│   │       ├── user.ts             # 用户信息、token
│   │       ├── app.ts              # 应用设置（侧边栏、主题）
│   │       ├── permission.ts       # 权限路由
│   │       ├── tagsView.ts         # 标签页
│   │       └── dict.ts             # 字典缓存
│   │
│   ├── types/                      # ── 全局类型定义 ──
│   │   ├── global.d.ts             # Window 扩展、通用类型
│   │   ├── router.d.ts             # 路由 meta 类型扩展
│   │   ├── env.d.ts                # import.meta.env 类型
│   │   └── vue-shims.d.ts          # .vue 文件声明
│   │
│   ├── utils/                      # ── 工具函数 ──
│   │   ├── request.ts              # axios 封装
│   │   ├── auth.ts                 # token 存取（localStorage）
│   │   ├── storage.ts              # storage 封装（过期时间等）
│   │   ├── validate.ts             # 正则校验（手机号、邮箱等）
│   │   ├── dateUtil.ts             # 日期格式化
│   │   ├── download.ts             # 文件下载
│   │   ├── tree.ts                 # 树形数据转换
│   │   ├── dict.ts                 # 字典工具函数
│   │   ├── permission.ts           # 权限判断
│   │   └── is.ts                   # 类型判断（isString, isArray...）
│   │
│   ├── views/                      # ── 页面（按模块 + 层级）──
│   │   ├── login/
│   │   │   └── index.vue
│   │   ├── dashboard/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   │       ├── PanelGroup.vue
│   │   │       └── Charts.vue
│   │   ├── error/
│   │   │   ├── 403.vue
│   │   │   ├── 404.vue
│   │   │   └── 500.vue
│   │   ├── system/                 # ── 系统管理模块 ──
│   │   │   ├── user/
│   │   │   │   ├── index.vue
│   │   │   │   ├── types.ts
│   │   │   │   └── components/
│   │   │   │       └── UserForm.vue
│   │   │   ├── role/
│   │   │   │   ├── index.vue
│   │   │   │   ├── types.ts
│   │   │   │   └── components/
│   │   │   │       └── RoleForm.vue
│   │   │   └── menu/
│   │   │       ├── index.vue
│   │   │       ├── types.ts
│   │   │       └── components/
│   │   │           └── MenuForm.vue
│   │   └── business/               # ── 业务模块 ──
│   │       ├── order/
│   │       │   ├── index.vue
│   │       │   ├── types.ts
│   │       │   ├── components/
│   │       │   │   └── OrderForm.vue
│   │       │   └── detail/         # 子页面
│   │       │       └── index.vue
│   │       └── product/
│   │           ├── index.vue
│   │           ├── types.ts
│   │           ├── components/
│   │           │   └── ProductForm.vue
│   │           └── category/
│   │               ├── index.vue
│   │               ├── types.ts
│   │               └── components/
│   │                   └── CategoryForm.vue
│   │
│   ├── App.vue
│   ├── main.ts
│   └── env.d.ts
│
├── .editorconfig                   # 编辑器配置
├── .env                            # 通用环境变量
├── .env.development                # 开发环境变量
├── .env.production                 # 生产环境变量
├── .env.staging                    # 预发布环境变量
├── .eslintrc.cjs                   # ESLint 配置
├── .prettierrc                     # Prettier 配置
├── .stylelintrc.cjs                # Stylelint 配置
├── tsconfig.json                   # TypeScript 配置
├── vite.config.ts                  # Vite 配置
├── uno.config.ts                   # UnoCSS 配置（可选）
└── package.json

```

### 1.1 目录设计原则

| 原则 | 说明 |
|------|------|
| **模块隔离** | `views/` 一级目录按业务模块划分（system、business），模块内按功能实体建子目录 |
| **表单独立** | 列表中的新增、修改、查看表单各自独立 `.vue` 文件，放在页面级 `components/` 下 |
| **就近放置** | 仅当前页面使用的组件放在该页面的 `components/` 下；跨页面复用的放 `src/components/` |
| **逻辑抽离** | 表格、表单等重复逻辑抽到 `composables/` 中复用 |
| **单一职责** | 每个 `.vue` 文件只做一件事 |
| **类型伴随** | 页面级类型 `types.ts` 与页面同级放置 |

---

## 二、命名规范

### 2.1 文件与目录命名

| 类别 | 规则 | 示例 |
|------|------|------|
| 页面目录 | `kebab-case` 或 `camelCase` | `user-management/` 或 `order/` |
| 组件目录 | `PascalCase` | `BaseTable/`、`FileUpload/` |
| Vue 组件文件 | `PascalCase.vue` | `UserAddForm.vue`、`BaseDialog.vue` |
| TS 工具文件 | `camelCase.ts` | `useTable.ts`、`request.ts` |
| 样式文件 | `kebab-case.scss` | `element-override.scss` |
| 图片资源 | `kebab-case` | `login-bg.png`、`logo-dark.svg` |

### 2.2 组件命名

| 类别 | 规则 | 示例 |
|------|------|------|
| 表单组件 | `{Entity}{Action}Form` | `UserAddForm`、`OrderEditForm`、`ProductDetailForm` |
| 通用组件 | `Base` 前缀 | `BaseTable`、`BaseDialog`、`BaseSearch` |
| 业务组件 | 语义化 PascalCase | `OrderTimeline`、`PriceCalculator` |
| 布局组件 | 语义化 PascalCase | `Sidebar`、`Navbar`、`TagsView` |

### 2.3 代码命名

| 类别 | 规则 | 示例 |
|------|------|------|
| 变量/函数 | `camelCase` | `tableData`、`handleSubmit` |
| 常量 | `UPPER_SNAKE_CASE` | `MAX_PAGE_SIZE`、`API_BASE_URL` |
| 类型/接口 | `PascalCase` | `UserRecord`、`PageParams` |
| 枚举 | `PascalCase` | `HttpStatusCode`、`RoleEnum` |
| 组合式函数 | `use` + 名词/动词 | `useTable`、`usePermission` |
| 事件处理函数 | `handle` + 动作 | `handleAdd`、`handleSubmit`、`handleDelete` |
| API 函数 | 动词 + 实体 | `getUserList`、`addUser`、`updateRole`、`deleteMenu` |
| Boolean 变量 | `is`/`has`/`can`/`should` 前缀 | `isLoading`、`hasPermission`、`canEdit` |
| ref 引用 | 加 `Ref` 后缀（可选） | `formRef`、`tableRef` |
| CSS 类名 | `kebab-case`（BEM 可选） | `table-toolbar`、`page-container` |

### 2.4 API 函数命名约定

| 操作 | 前缀 | 示例 |
|------|------|------|
| 列表查询 | `get` + 实体 + `List` | `getUserList` |
| 详情查询 | `get` + 实体 + `Detail` | `getUserDetail` |
| 新增 | `add` + 实体 | `addUser` |
| 修改 | `update` + 实体 | `updateUser` |
| 删除 | `delete` + 实体 | `deleteUser` |
| 批量删除 | `batchDelete` + 实体 | `batchDeleteUser` |
| 导出 | `export` + 实体 | `exportUser` |
| 导入 | `import` + 实体 | `importUser` |
| 状态变更 | `change` + 实体 + 状态 | `changeUserStatus` |

---

## 三、样式规范

### 3.1 SCSS 变量体系

```scss
// assets/styles/variables.scss

// ─── 品牌色 ───
 $ color-primary:          #409eff;
 $ color-success:          #67c23a;
 $ color-warning:          #e6a23c;
 $ color-danger:           #f56c6c;
 $ color-info:             #909399;

// ─── 中性色 ───
 $ color-text-primary:     #303133;
 $ color-text-regular:     #606266;
 $ color-text-secondary:   #909399;
 $ color-text-placeholder: #c0c4cc;

 $ color-border-base:      #dcdfe6;
 $ color-border-light:     #e4e7ed;
 $ color-border-lighter:   #ebeef5;

 $ color-bg-page:          #f0f2f5;    // 页面背景
 $ color-bg-container:     #ffffff;    // 卡片/容器背景
 $ color-bg-hover:         #f5f7fa;    // hover 背景

// ─── 间距 ───
 $ spacing-xs:   4px;
 $ spacing-sm:   8px;
 $ spacing-md:   16px;
 $ spacing-lg:   24px;
 $ spacing-xl:   32px;

// ─── 圆角 ───
 $ border-radius-sm:  2px;
 $ border-radius-md:  4px;
 $ border-radius-lg:  8px;

// ─── 字体 ───
 $ font-size-xs:    12px;
 $ font-size-sm:    13px;
 $ font-size-base:  14px;
 $ font-size-md:    16px;
 $ font-size-lg:    18px;
 $ font-size-xl:    20px;
 $ font-size-xxl:   24px;

// ─── 阴影 ───
 $ shadow-sm:  0 1px 2px rgba(0, 0, 0, 0.06);
 $ shadow-md:  0 2px 8px rgba(0, 0, 0, 0.08);
 $ shadow-lg:  0 4px 16px rgba(0, 0, 0, 0.12);

// ─── 布局 ───
 $ sidebar-width:          210px;
 $ sidebar-collapsed-width: 64px;
 $ navbar-height:          50px;
 $ tags-view-height:       34px;

```

### 3.2 全局 Mixins

```scss
// assets/styles/mixins.scss

// 单行省略
@mixin text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

// 多行省略
@mixin multi-ellipsis( $ lines: 2) {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp:  $ lines;
  overflow: hidden;
}

// Flex 居中
@mixin flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

// Flex 两端对齐
@mixin flex-between {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

// 页面容器
@mixin page-container {
  padding:  $ spacing-md;
  background:  $ color-bg-container;
  border-radius:  $ border-radius-md;
}

// 滚动条
@mixin custom-scrollbar {
  &::-webkit-scrollbar {
    width: 6px;
    height: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background: #c0c4cc;
    border-radius: 3px;
  }
  &::-webkit-scrollbar-track {
    background: transparent;
  }
}

```

### 3.3 样式重置

```scss
// assets/styles/reset.scss

*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

html,
body {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
  font-size:  $ font-size-base;
  color:  $ color-text-primary;
  background-color:  $ color-bg-page;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

a {
  color:  $ color-primary;
  text-decoration: none;
}

ul,
ol {
  list-style: none;
}

img {
  max-width: 100%;
  vertical-align: middle;
}

```

### 3.4 ElementPlus 覆盖样式

```scss
// assets/styles/element-override.scss

// 全局覆盖 ElementPlus 默认样式

// 弹窗
.el-dialog__header {
  border-bottom: 1px solid  $ color-border-lighter;
  margin-right: 0 !important;
  padding:  $ spacing-md  $ spacing-lg;
}

.el-dialog__body {
  padding:  $ spacing-lg;
}

.el-dialog__footer {
  border-top: 1px solid  $ color-border-lighter;
  padding:  $ spacing-sm  $ spacing-lg;
}

// 表格
.el-table {
  --el-table-border-color: #{ $ color-border-lighter};

  th.el-table__cell {
    background-color: #fafafa;
    color:  $ color-text-primary;
    font-weight: 600;
  }
}

// 分页
.el-pagination {
  margin-top:  $ spacing-md;
  justify-content: flex-end;
}

// 表单
.el-form-item__label {
  font-weight: 500;
}

// 按钮间距
.el-button + .el-button {
  margin-left:  $ spacing-sm;
}

```

### 3.5 样式入口文件

```scss
// assets/styles/index.scss

@use './variables' as *;
@use './mixins';
@use './reset';
@use './element-override';
@use './transition';

```

### 3.6 组件样式规范

```vue
<!-- 样式编写规则 -->
<style lang="scss" scoped>
// 1. 使用 scoped 防止样式污染
// 2. 使用 SCSS 嵌套
// 3. 类名使用 kebab-case
// 4. 深层选择器使用 :deep()

.page-container {
  padding:  $ spacing-md;

  .table-toolbar {
    @include flex-between;
    margin-bottom:  $ spacing-md;
  }

  .table-pagination {
    margin-top:  $ spacing-md;
    justify-content: flex-end;
  }
}

// 覆盖子组件样式
:deep(.el-table) {
  .el-table__header th {
    background: #fafafa;
  }
}
</style>

```

### 3.7 样式编写禁令

| 禁止项 | 说明 | 替代方案 |
|--------|------|----------|
| ❌ 内联样式 | `<div style="color: red">` | 使用 class |
| ❌ !important | 除非覆盖第三方库 | 提高选择器优先级 |
| ❌ ID 选择器 | `#header { }` | 使用 class |
| ❌ 魔法数字 | `margin: 13px` | 使用 SCSS 变量 |
| ❌ 全局样式写在组件中 | 会污染全局 | 写在 `assets/styles/` |
| ❌ 硬编码颜色值 | `color: #333` | 使用 `$color-text-primary` |

---

## 四、编码规范

### 4.1 Vue SFC 结构顺序

```vue
<template>
  <!-- 模板 -->
</template>

<script setup lang="ts">
// 1. 外部库导入
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 2. 内部模块导入（API、组件、类型、工具）
import { getUserList } from '@/api/modules/system/user'
import UserForm from './components/UserForm.vue'
import type { UserRecord } from './types'

// 3. Props & Emits
const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [val: boolean] }>()

// 4. 响应式数据
const loading = ref(false)
const formData = reactive({ username: '' })

// 5. 计算属性
const isDisabled = computed(() => !formData.username)

// 6. Watch
watch(() => props.visible, (val) => { /* ... */ })

// 7. 方法（事件处理）
const handleSubmit = async () => { /* ... */ }

// 8. 生命周期
onMounted(() => { /* ... */ })

// 9. Expose
defineExpose({ refresh: fetchData })
</script>

<style lang="scss" scoped>
/* 样式 */
</style>

```

### 4.2 Template 规范

```vue
<template>
  <!--
    1. 属性顺序：
       指令 → 静态属性 → 动态绑定 → 事件

    2. 多属性换行（≥3 个属性时）

    3. v-for 必须搭配 :key，禁止与 v-if 同时使用

    4. 组件使用 PascalCase 标签名
  -->

  <!-- ✅ 正确 -->
  <BaseTable
    ref="tableRef"
    :columns="columns"
    :api-fn="getUserList"
    :api-params="searchParams"
    @selection-change="handleSelectionChange"
  />

  <!-- ❌ 错误 -->
  <base-table :columns="columns" :api-fn="getUserList" ref="tableRef" />
</template>

```

### 4.3 属性排列顺序

```
is (v-is)
v-for
v-if / v-else-if / v-else
v-show
v-pre
v-once
id
ref
key
slot
v-model
其他属性（静态 → 动态）
v-on（事件）

```

### 4.4 TypeScript 规范

```ts
// ─── 必须使用类型标注 ───

// ✅ 正确
const list = ref<UserRecord[]>([])
const total = ref<number>(0)
const handleSubmit = async (): Promise<void> => { /* ... */ }

// ❌ 错误（依赖推断，意图不明确）
const list = ref([])
const total = ref(0)

```

```ts
// ─── 接口命名规范 ───

// 数据库实体（对应后端返回）
interface UserRecord {
  id: number
  username: string
  status: number
  createTime: string
}

// 数据传输对象（对应请求参数）
interface UserDTO {
  username: string
  nickname: string
  status: number
}

// 查询参数
interface UserSearchParams {
  username?: string
  status?: number
}

// 枚举
enum UserStatus {
  DISABLED = 0,
  ENABLED = 1,
}

```

### 4.5 禁止项

| 禁止项 | 原因 |
|--------|------|
| ❌ `var` 声明变量 | 使用 `const` / `let` |
| ❌ `any` 类型（非必要） | 破坏类型安全 |
| ❌ `console.log` 提交到生产代码 | 使用日志工具或移除 |
| ❌ `alert()` / `confirm()` | 使用 `ElMessage` / `ElMessageBox` |
| ❌ `@click` 中写复杂逻辑 | 抽成方法 |
| ❌ `defineExpose` 暴露不必要的属性 | 最小暴露原则 |
| ❌ 在模板中写三元以上的复杂表达式 | 抽成 `computed` |

---

## 五、通用组件规范

### 5.1 BaseDialog — 统一弹窗

```vue
<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    :width="width"
    :close-on-click-modal="false"
    :close-on-press-escape="true"
    destroy-on-close
    draggable
    @update:model-value=" $ emit('update:visible',  $ event)"
    @closed=" $ emit('closed')"
  >
    <slot />
    <template #footer>
      <slot name="footer" />
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  visible: boolean
  title: string
  width?: string
}>(), {
  width: '600px',
})

defineEmits<{
  'update:visible': [val: boolean]
  closed: []
}>()
</script>

```

### 5.2 BaseTable — 通用表格

```vue
<template>
  <div class="base-table">
    <el-table
      ref="tableInstance"
      v-loading="loading"
      :data="tableData"
      :border="border"
      :stripe="stripe"
      :height="height"
      :max-height="maxHeight"
      :show-header="showHeader"
      @selection-change="(rows) =>  $ emit('selection-change', rows)"
      @sort-change="(col) =>  $ emit('sort-change', col)"
    >
      <el-table-column
        v-for="col in columns"
        :key="col.prop || col.slot"
        v-bind="col"
      >
        <template v-if="col.slot" #default="scope">
          <slot :name="col.slot" v-bind="scope" />
        </template>
      </el-table-column>

      <!-- 空数据 -->
      <template #empty>
        <slot name="empty">
          <el-empty description="暂无数据" :image-size="100" />
        </slot>
      </template>
    </el-table>

    <el-pagination
      v-if="pagination"
      class="base-table__pagination"
      :current-page="pageParams.pageNum"
      :page-size="pageParams.pageSize"
      :total="total"
      :page-sizes="pageSizes"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="handleSizeChange"
      @current-change="handlePageChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch, onMounted } from 'vue'

const props = withDefaults(
  defineProps<{
    columns: any[]
    apiFn: (params: any) => Promise<any>
    apiParams?: Record<string, any>
    border?: boolean
    stripe?: boolean
    height?: string | number
    maxHeight?: string | number
    showHeader?: boolean
    pagination?: boolean
    immediate?: boolean
    pageSizes?: number[]
    /** 从响应中提取列表数据的函数 */
    dataFormatter?: (res: any) => { list: any[]; total: number }
  }>(),
  {
    border: true,
    stripe: false,
    showHeader: true,
    pagination: true,
    immediate: true,
    pageSizes: () => [10, 20, 50, 100],
  }
)

defineEmits<{
  'selection-change': [rows: any[]]
  'sort-change': [column: any]
}>()

const tableInstance = ref()
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const pageParams = reactive({ pageNum: 1, pageSize: 10 })

const defaultFormatter = (res: any) => {
  const data = res.data ?? res
  return {
    list: data.records ?? data.list ?? data.rows ?? [],
    total: data.total ?? 0,
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { ...pageParams, ...props.apiParams }
    const res = await props.apiFn(params)
    const formatter = props.dataFormatter ?? defaultFormatter
    const { list, total: t } = formatter(res)
    tableData.value = list
    total.value = t
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size: number) => {
  pageParams.pageSize = size
  pageParams.pageNum = 1
  fetchData()
}

const handlePageChange = (page: number) => {
  pageParams.pageNum = page
  fetchData()
}

const refresh = () => fetchData()

watch(
  () => props.apiParams,
  () => {
    pageParams.pageNum = 1
    fetchData()
  },
  { deep: true }
)

onMounted(() => {
  if (props.immediate) fetchData()
})

defineExpose({ refresh, tableInstance, tableData })
</script>

<style lang="scss" scoped>
.base-table {
  &__pagination {
    margin-top:  $ spacing-md;
    justify-content: flex-end;
  }
}
</style>

```

### 5.3 BaseSearch — 通用搜索栏

```vue
<template>
  <el-form
    ref="formRef"
    :model="searchForm"
    :inline="true"
    class="base-search"
    @submit.prevent
  >
    <el-form-item
      v-for="field in fields"
      :key="field.prop"
      :label="field.label"
      :prop="field.prop"
    >
      <!-- 输入框 -->
      <el-input
        v-if="field.type === 'input'"
        v-model="searchForm[field.prop]"
        :placeholder="field.placeholder || `请输入${field.label}`"
        clearable
        @keyup.enter="handleSearch"
      />

      <!-- 下拉框 -->
      <el-select
        v-else-if="field.type === 'select'"
        v-model="searchForm[field.prop]"
        :placeholder="field.placeholder || `请选择${field.label}`"
        clearable
      >
        <el-option
          v-for="opt in field.options"
          :key="opt.value"
          :label="opt.label"
          :value="opt.value"
        />
      </el-select>

      <!-- 日期 -->
      <el-date-picker
        v-else-if="field.type === 'date'"
        v-model="searchForm[field.prop]"
        type="daterange"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        value-format="YYYY-MM-DD"
        clearable
      />

      <!-- 日期时间 -->
      <el-date-picker
        v-else-if="field.type === 'datetime'"
        v-model="searchForm[field.prop]"
        type="datetimerange"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        value-format="YYYY-MM-DD HH:mm:ss"
        clearable
      />
    </el-form-item>

    <el-form-item>
      <el-button type="primary" @click="handleSearch">
        <el-icon><Search /></el-icon>搜索
      </el-button>
      <el-button @click="handleReset">
        <el-icon><Refresh /></el-icon>重置
      </el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'

interface SearchField {
  prop: string
  label: string
  type: 'input' | 'select' | 'date' | 'datetime'
  placeholder?: string
  options?: { label: string; value: string | number }[]
}

const props = defineProps<{
  fields: SearchField[]
}>()

const emit = defineEmits<{
  search: [params: Record<string, any>]
  reset: []
}>()

const formRef = ref<FormInstance>()
const searchForm = reactive<Record<string, any>>({})

const handleSearch = () => {
  emit('search', { ...searchForm })
}

const handleReset = () => {
  formRef.value?.resetFields()
  Object.keys(searchForm).forEach((key) => {
    searchForm[key] = undefined
  })
  emit('reset')
}
</script>

<style lang="scss" scoped>
.base-search {
  padding:  $ spacing-md  $ spacing-md 0;
  margin-bottom:  $ spacing-md;
  background:  $ color-bg-container;
  border-radius:  $ border-radius-md;
}
</style>

```

---

## 六、组合式函数（Composables）规范

### 6.1 useTable

```ts
// composables/useTable.ts
import { ref, shallowRef } from 'vue'

export function useTable<T = any>() {
  const tableRef = ref()
  const selectedRows = shallowRef<T[]>([])
  const selectedIds = ref<number[]>([])

  const handleSelectionChange = (rows: T[]) => {
    selectedRows.value = rows
    selectedIds.value = (rows as any[]).map((r) => r.id)
  }

  const refresh = () => tableRef.value?.refresh()

  return {
    tableRef,
    selectedRows,
    selectedIds,
    handleSelectionChange,
    refresh,
  }
}

```

### 6.2 useDialog

```ts
// composables/useDialog.ts
import { ref, shallowRef } from 'vue'

export function useDialog<T = any>() {
  const visible = ref(false)
  const currentRow = shallowRef<T>()

  const open = (row?: T) => {
    currentRow.value = row
    visible.value = true
  }

  const close = () => {
    visible.value = false
    currentRow.value = undefined
  }

  return { visible, currentRow, open, close }
}

```

### 6.3 useForm

```ts
// composables/useForm.ts
import { ref, reactive } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'

export function useForm<T extends Record<string, any>>(
  getInitData: () => T,
  submitFn: (data: T) => Promise<any>,
  options?: { successMsg?: string }
) {
  const formRef = ref<FormInstance>()
  const formData = reactive<T>(getInitData())
  const submitLoading = ref(false)

  const handleSubmit = async (onSuccess?: () => void) => {
    const valid = await formRef.value?.validate().catch(() => false)
    if (!valid) return

    submitLoading.value = true
    try {
      await submitFn({ ...formData })
      ElMessage.success(options?.successMsg ?? '操作成功')
      onSuccess?.()
    } finally {
      submitLoading.value = false
    }
  }

  const resetForm = () => {
    formRef.value?.resetFields()
    Object.assign(formData, getInitData())
  }

  return { formRef, formData, submitLoading, handleSubmit, resetForm }
}

```

---

## 七、API 层规范

### 7.1 Axios 封装

```ts
// api/index.ts
import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
})

// 请求拦截
service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const { code, message } = response.data
    if (code === 200 || code === 0) {
      return response.data
    }
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message || '请求失败'))
  },
  (error) => {
    if (error.response) {
      const { status } = error.response
      switch (status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          router.push('/login')
          break
        case 403:
          ElMessage.error('没有权限')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(error.message || '网络错误')
      }
    }
    return Promise.reject(error)
  }
)

export default service

```

### 7.2 API 文件模板

```ts
// api/modules/system/user.ts
import request from '@/api'
import type { PageResult, PageParams } from '@/api/types/global'

/** 用户记录 */
export interface UserRecord {
  id: number
  username: string
  nickname: string
  avatar: string
  status: number
  createTime: string
}

/** 用户 DTO */
export interface UserDTO {
  id?: number
  username: string
  nickname: string
  password?: string
  status: number
  roleIds?: number[]
}

/** 用户列表 */
export const getUserList = (params: PageParams & Partial<UserDTO>) =>
  request.get<PageResult<UserRecord>>('/system/user/list', { params })

/** 用户详情 */
export const getUserDetail = (id: number) =>
  request.get<UserRecord>(`/system/user/${id}`)

/** 新增用户 */
export const addUser = (data: UserDTO) =>
  request.post('/system/user', data)

/** 修改用户 */
export const updateUser = (data: UserDTO) =>
  request.put('/system/user', data)

/** 删除用户 */
export const deleteUser = (ids: number[]) =>
  request.delete(`/system/user/${ids.join(',')}`)

/** 修改用户状态 */
export const changeUserStatus = (id: number, status: number) =>
  request.put(`/system/user/${id}/status`, { status })

/** 导出用户 */
export const exportUser = (params?: Partial<UserDTO>) =>
  request.get('/system/user/export', { params, responseType: 'blob' })

```

### 7.3 通用类型

```ts
// api/types/global.d.ts

/** 分页参数 */
export interface PageParams {
  pageNum: number
  pageSize: number
}

/** 分页结果 */
export interface PageResult<T = any> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
}

/** 通用响应 */
export interface ApiResult<T = any> {
  code: number
  message: string
  data: T
}

```

---

## 八、状态管理规范（Pinia）

### 8.1 Store 文件模板

```ts
// store/modules/user.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { login, logout, getUserInfo } from '@/api/modules/system/user'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  // ─── State ───
  const token = ref<string>(getToken() || '')
  const userInfo = ref<any>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  // ─── Getters ───
  const isLoggedIn = computed(() => !!token.value)
  const hasRole = computed(() => (role: string) => roles.value.includes(role))
  const hasPermission = computed(
    () => (perm: string) => permissions.value.includes('*') || permissions.value.includes(perm)
  )

  // ─── Actions ───
  const loginAction = async (loginForm: { username: string; password: string }) => {
    const res = await login(loginForm)
    token.value = res.data.token
    setToken(res.data.token)
  }

  const getUserInfoAction = async () => {
    const res = await getUserInfo()
    userInfo.value = res.data.user
    roles.value = res.data.roles
    permissions.value = res.data.permissions
  }

  const logoutAction = async () => {
    try {
      await logout()
    } finally {
      resetState()
      router.push('/login')
    }
  }

  const resetState = () => {
    token.value = ''
    userInfo.value = null
    roles.value = []
    permissions.value = []
    removeToken()
  }

  return {
    token,
    userInfo,
    roles,
    permissions,
    isLoggedIn,
    hasRole,
    hasPermission,
    loginAction,
    getUserInfoAction,
    logoutAction,
    resetState,
  }
})

```

### 8.2 Store 规范

| 规则 | 说明 |
|------|------|
| 使用 Setup Store 语法 | `defineStore('name', () => { })` |
| 命名以 `use` 开头 | `useUserStore`、`useAppStore` |
| 按职责拆分模块 | 用户、应用设置、权限、字典等 |
| 不在 Store 中直接操作 DOM | Store 只管数据 |
| 持久化数据用 Storage 工具 | 封装在 `utils/storage.ts` |

---

## 九、路由规范

### 9.1 路由模块文件

```ts
// router/routes/modules/system.ts
import type { RouteRecordRaw } from 'vue-router'
import DefaultLayout from '@/layouts/default/index.vue'

const systemRoutes: RouteRecordRaw = {
  path: '/system',
  component: DefaultLayout,
  redirect: '/system/user',
  meta: { title: '系统管理', icon: 'Setting' },
  children: [
    {
      path: 'user',
      name: 'SystemUser',
      component: () => import('@/views/system/user/index.vue'),
      meta: { title: '用户管理', icon: 'User' },
    },
    {
      path: 'role',
      name: 'SystemRole',
      component: () => import('@/views/system/role/index.vue'),
      meta: { title: '角色管理', icon: 'UserFilled' },
    },
    {
      path: 'menu',
      name: 'SystemMenu',
      component: () => import('@/views/system/menu/index.vue'),
      meta: { title: '菜单管理', icon: 'Menu' },
    },
  ],
}

export default systemRoutes

```

### 9.2 路由 Meta 类型

```ts
// types/router.d.ts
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

```

---

## 十、自定义指令规范

### 10.1 v-permission

```ts
// directives/permission.ts
import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/store/modules/user'

export const permission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string | string[]>) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const required = Array.isArray(value) ? value : [value]
      const hasPermission = required.some((p) => userStore.hasPermission(p))
      if (!hasPermission) {
        el.parentNode?.removeChild(el)
      }
    }
  },
}

```

### 10.2 指令注册

```ts
// directives/index.ts
import type { App } from 'vue'
import { permission } from './permission'

export function setupDirectives(app: App) {
  app.directive('permission', permission)
}

```

---

## 十一、环境变量规范

```env
# .env.development
VITE_APP_TITLE=管理系统（开发）
VITE_API_BASE_URL=/api
VITE_APP_ENV=development

# .env.production
VITE_APP_TITLE=管理系统
VITE_API_BASE_URL=https://api.example.com
VITE_APP_ENV=production

```

| 规则 | 说明 |
|------|------|
| 前缀必须为 `VITE_` | Vite 只暴露 `VITE_` 开头的变量 |
| 类型声明在 `env.d.ts` | `interface ImportMetaEnv { readonly VITE_APP_TITLE: string }` |
| 敏感信息不放 `.env` | 密钥等通过后端接口获取 |

---

## 十二、Git 提交规范

### 12.1 Commit Message 格式

```
<type>(<scope>): <subject>

[可选 body]

[可选 footer]

```

### 12.2 Type 类型

| Type | 说明 |
|------|------|
| `feat` | 新功能 |
| `fix` | Bug 修复 |
| `docs` | 文档变更 |
| `style` | 代码格式（不影响逻辑） |
| `refactor` | 重构（非新功能、非修复） |
| `perf` | 性能优化 |
| `test` | 测试 |
| `chore` | 构建/工具变更 |
| `revert` | 回滚 |

### 12.3 示例

```
feat(system): 新增用户管理列表页面
fix(order): 修复订单金额计算精度问题
style(global): 统一按钮间距为 8px
refactor(composables): 重构 useTable 提取分页逻辑

```

---

## 十三、工程化配置

### 13.1 ESLint + Prettier

```jsonc
// .prettierrc
{
  "semi": false,
  "singleQuote": true,
  "tabWidth": 2,
  "trailingComma": "es5",
  "printWidth": 100,
  "endOfLine": "auto",
  "arrowParens": "always",
  "bracketSpacing": true,
  "vueIndentScriptAndStyle": false
}

```

### 13.2 tsconfig 路径别名

```jsonc
// tsconfig.json
{
  "compilerOptions": {
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    }
  }
}

```

### 13.3 Vite 配置要点

```ts
// vite.config.ts（关键配置）
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      imports: ['vue', 'vue-router', 'pinia'],
      resolvers: [ElementPlusResolver()],
      dts: 'src/types/auto-imports.d.ts',
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/types/components.d.ts',
    }),
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    },
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `
          @use "@/assets/styles/variables" as *;
          @use "@/assets/styles/mixins" as *;
        `,
      },
    },
  },
})

```

---

## 十四、页面开发流程清单

开发一个新的 CRUD 页面时，按以下顺序执行：

```
1. 创建目录     views/{module}/{entity}/
2. 定义类型     types.ts（Record、DTO、SearchParams）
3. 编写 API     api/modules/{module}/{entity}.ts
4. 编写表单     components/{Entity}Form.vue (根据参数区分新增，修改，查看)
5. 编写列表页   index.vue（搜索 + 表格 + 弹窗调度）
6. 注册路由     router/routes/modules/{module}.ts

```

---

## 附录 A：完整页面示例（列表页）

```vue
<!-- views/system/user/index.vue -->
<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <BaseSearch :fields="searchFields" @search="handleSearch" @reset="handleReset" />

    <!-- 工具栏 -->
    <div class="table-toolbar">
      <div class="table-toolbar__left">
        <el-button type="primary" @click="addDialog.open()" v-permission="'system:user:add'">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button
          type="danger"
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
          v-permission="'system:user:delete'"
        >
          <el-icon><Delete /></el-icon>批量删除
        </el-button>
      </div>
      <div class="table-toolbar__right">
        <el-button @click="refresh" circle>
          <el-icon><Refresh /></el-icon>
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <BaseTable
      ref="tableRef"
      :columns="columns"
      :api-fn="getUserList"
      :api-params="searchParams"
      @selection-change="handleSelectionChange"
    >
      <template #status="{ row }">
        <el-switch
          v-model="row.status"
          :active-value="1"
          :inactive-value="0"
          @change="(val) => handleStatusChange(row, val as number)"
        />
      </template>
      <template #action="{ row }">
        <el-button link type="primary" @click="detailDialog.open(row)">查看</el-button>
        <el-button link type="primary" @click="editDialog.open(row)" v-permission="'system:user:edit'">
          编辑
        </el-button>
        <el-button link type="danger" @click="handleDelete(row)" v-permission="'system:user:delete'">
          删除
        </el-button>
      </template>
    </BaseTable>

    <!-- 弹窗 -->
    <UserAddForm v-model:visible="addDialog.visible.value" @success="refresh" />
    <UserEditForm v-model:visible="editDialog.visible.value" :data="editDialog.currentRow.value" @success="refresh" />
    <UserDetailForm v-model:visible="detailDialog.visible.value" :data="detailDialog.currentRow.value" />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Refresh } from '@element-plus/icons-vue'
import { getUserList, deleteUser, changeUserStatus } from '@/api/modules/system/user'
import { useTable } from '@/composables/useTable'
import { useDialog } from '@/composables/useDialog'
import UserAddForm from './components/UserAddForm.vue'
import UserEditForm from './components/UserEditForm.vue'
import UserDetailForm from './components/UserDetailForm.vue'
import type { UserRecord } from './types'

// ─── 搜索 ───
const searchParams = ref<Record<string, any>>({})
const searchFields = [
  { prop: 'username', label: '用户名', type: 'input' as const },
  { prop: 'status', label: '状态', type: 'select' as const, options: [
    { label: '启用', value: 1 },
    { label: '禁用', value: 0 },
  ]},
  { prop: 'createTime', label: '创建时间', type: 'date' as const },
]

const handleSearch = (params: Record<string, any>) => {
  searchParams.value = params
}
const handleReset = () => {
  searchParams.value = {}
}

// ─── 表格 ───
const { tableRef, selectedIds, handleSelectionChange, refresh } = useTable<UserRecord>()
const columns = [
  { type: 'selection', width: 50 },
  { prop: 'username', label: '用户名', minWidth: 120 },
  { prop: 'nickname', label: '昵称', minWidth: 120 },
  { prop: 'status', label: '状态', width: 100, slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 180 },
  { label: '操作', slot: 'action', width: 200, fixed: 'right' },
]

// ─── 弹窗 ───
const addDialog = useDialog<UserRecord>()
const editDialog = useDialog<UserRecord>()
const detailDialog = useDialog<UserRecord>()

// ─── 操作 ───
const handleStatusChange = async (row: UserRecord, status: number) => {
  try {
    await changeUserStatus(row.id, status)
    ElMessage.success('状态修改成功')
  } catch {
    row.status = status === 1 ? 0 : 1 // 回滚
  }
}

const handleDelete = async (row: UserRecord) => {
  await ElMessageBox.confirm(`确定删除用户「${row.username}」吗？`, '提示', {
    type: 'warning',
  })
  await deleteUser([row.id])
  ElMessage.success('删除成功')
  refresh()
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(`确定删除选中的 ${selectedIds.value.length} 个用户吗？`, '提示', {
    type: 'warning',
  })
  await deleteUser(selectedIds.value)
  ElMessage.success('删除成功')
  refresh()
}
</script>

<style lang="scss" scoped>
.page-container {
  padding:  $ spacing-md;
}

.table-toolbar {
  @include flex-between;
  margin-bottom:  $ spacing-md;

  &__left {
    display: flex;
    gap:  $ spacing-sm;
  }
}
</style>

```