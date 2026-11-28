import request from '@/api'

/** 员工（简略） */
export interface WorkroomEmployeeRef {
  id: number
  name: string
}

/** MCP（简略） */
export interface WorkroomMcpRef {
  id: number
  name: string
}

/** 技能（简略） */
export interface WorkroomSkillRef {
  id: number
  name: string
}

/** 权限规则 */
export type PermissionRule = 'default' | 'accept_edits' | 'explore' | 'bypass' | 'dont_ask'

/** 工作室记录 */
export interface WorkroomRecord {
  id: number
  /** 名称 */
  name: string
  /** 工作区ID */
  workspaceId: number
  /** 是否启用计划模式 */
  enablePlan: boolean
  /** 权限规则 */
  permissionRule: PermissionRule
  /** 负责人ID */
  managerId: number
  /** 文件目录 */
  filePath: string
  /** 介绍 */
  descript?: string
  /** 员工（可选） */
  employes?: WorkroomEmployeeRef[]
  /** MCP（可选） */
  mcps?: WorkroomMcpRef[]
  /** 技能（可选） */
  skills?: WorkroomSkillRef[]
}

/** 工作室 DTO */
export interface WorkroomDTO {
  id?: number
  name: string
  workspaceId: number
  enablePlan: boolean
  permissionRule: PermissionRule
  managerId: number
  filePath: string
  descript?: string
  employes?: WorkroomEmployeeRef[]
  mcps?: WorkroomMcpRef[]
  skills?: WorkroomSkillRef[]
}

/** 查询所有工作室 */
export const getWorkroomList = () =>
  request.get('/workroom')

/** 根据ID查询工作室 */
export const getWorkroomById = (id: number) =>
  request.get(`/workroom/${id}`)

/** 根据工作区ID查询工作室 */
export const getWorkroomByWorkspaceId = (workspaceId: number) =>
  request.get(`/workroom/by-workspace/${workspaceId}`)

/** 新增工作室 */
export const addWorkroom = (data: WorkroomDTO) =>
  request.post('/workroom', data)

/** 修改工作室 */
export const updateWorkroom = (data: WorkroomDTO) =>
  request.put('/workroom', data)

/** 删除工作室 */
export const deleteWorkroom = (id: number) =>
  request.delete(`/workroom/${id}`)
