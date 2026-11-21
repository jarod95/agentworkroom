import request from '@/api'

/** MCP 记录 */
export interface McpRecord {
  id: number
  /** 名称 */
  name: string
  /** 类型 http:Streamable HTTP sse:SSE */
  type: string
  /** URL */
  url: string
  /** Header（JSON 字符串） */
  headerMap?: string
}

/** MCP DTO */
export interface McpDTO {
  id?: number
  name: string
  type: string
  url: string
  headerMap?: string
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
