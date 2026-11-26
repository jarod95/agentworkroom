import request from '@/api'

/** 传输协议类型 */
export type McpTransport = 'stdio' | 'sse' | 'http'

/** MCP 记录 */
export interface McpRecord {
  id: number
  /** 名称 */
  name: string
  /** 传输协议：stdio / sse / http */
  transport: McpTransport
  /** 执行命令（stdio 时必填） */
  command?: string
  /** 命令参数，逗号分割（stdio 时选填） */
  args?: string
  /** 环境变量（stdio 时选填，JSON 字符串） */
  env?: string
  /** URL（sse/http 时必填） */
  url?: string
  /** 请求头（sse/http 时选填，JSON 字符串） */
  headers?: string
  /** 查询参数（sse/http 时选填，JSON 字符串） */
  queryParams?: string
  /** 是否允许调用 tools，默认 true */
  toolsEnabled: boolean
  /** 超时时间（秒） */
  timeout?: number
  /** 连接超时时间（秒） */
  initializationTimeout?: number
}

/** MCP DTO */
export interface McpDTO {
  id?: number
  name: string
  transport: McpTransport
  command?: string
  args?: string
  env?: string
  url?: string
  headers?: string
  queryParams?: string
  toolsEnabled: boolean
  timeout?: number
  initializationTimeout?: number
}

/** 查询所有 MCP */
export const getMcpList = () =>
  request.get('/mcp')

/** 根据ID查询 MCP */
export const getMcpById = (id: number) =>
  request.get(`/mcp/${id}`)

/** 新增 MCP */
export const addMcp = (data: McpDTO) =>
  request.post('/mcp', data)

/** 修改 MCP */
export const updateMcp = (data: McpDTO) =>
  request.put('/mcp', data)

/** 删除 MCP */
export const deleteMcp = (id: number) =>
  request.delete(`/mcp/${id}`)
