import request from '@/api'

/** MCP（简略） */
export interface WorkspaceMcpRef {
  id: number
  name: string
}

/** 技能（简略） */
export interface WorkspaceSkillRef {
  id: number
  name: string
}

/** 工作空间记录 */
export interface WorkspaceRecord {
  id: number
  /** 名称 */
  name: string
  /** 地址 */
  location: string
  /** 介绍 */
  descript?: string
  /** MCP（可选） */
  mcps?: WorkspaceMcpRef[]
  /** 技能（可选） */
  skills?: WorkspaceSkillRef[]
}

/** 工作空间 DTO */
export interface WorkspaceDTO {
  id?: number
  name: string
  location: string
  descript?: string
  mcps?: WorkspaceMcpRef[]
  skills?: WorkspaceSkillRef[]
}

/** 查询所有工作空间 */
export const getWorkspaceList = () =>
  request.get('/workspace')

/** 根据ID查询工作空间 */
export const getWorkspaceById = (id: number) =>
  request.get(`/workspace/${id}`)

/** 新增工作空间 */
export const addWorkspace = (data: WorkspaceDTO) =>
  request.post('/workspace', data)

/** 修改工作空间 */
export const updateWorkspace = (data: WorkspaceDTO) =>
  request.put('/workspace', data)

/** 删除工作空间 */
export const deleteWorkspace = (id: number) =>
  request.delete(`/workspace/${id}`)
