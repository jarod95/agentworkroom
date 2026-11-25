/** 内容块类型枚举 */
export type ContentBlockType =
  | 'Text'
  | 'Thinking'
  | 'ToolUse'
  | 'ToolResult'
  | 'Image'
  | 'Data'
  | 'Audio'
  | 'Video'
  | 'Hint'

/** 通用 source 结构 */
export interface SourceInfo {
  url: string
}

/** Text 块数据 */
export interface TextBlockData {
  text: string
}

/** Thinking 块数据 */
export interface ThinkingBlockData {
  thinking: string
  metadata?: Record<string, any>
}

/** ToolUse 块数据 */
export interface ToolUseBlockData {
  id: string
  name: string
  input: Record<string, any>
  /** 工具输出/结果内容 */
  content?: string
  metadata?: Record<string, any>
  state?: string
}

/** ToolResult 块数据 */
export interface ToolResultBlockData {
  id: string
  name: string
  output: any[]
  metadata?: Record<string, any>
  state?: string
}

/** Image 块数据 */
export interface ImageBlockData {
  source: SourceInfo
  minPixels?: number
  maxPixels?: number
}

/** Data 块数据 */
export interface DataBlockData {
  source: SourceInfo
  id?: string
  name?: string
}

/** Audio 块数据 */
export interface AudioBlockData {
  source: SourceInfo
}

/** Video 块数据 */
export interface VideoBlockData {
  source: SourceInfo
}

/** Hint 块数据 */
export interface HintBlockData {
  id?: string
  hint: string
  source?: string
}

/** 内容块（对应后端 TypeContentBlock） */
export interface TypeContentBlock {
  type: ContentBlockType | string
  data:
    | TextBlockData
    | ThinkingBlockData
    | ToolUseBlockData
    | ToolResultBlockData
    | ImageBlockData
    | DataBlockData
    | AudioBlockData
    | VideoBlockData
    | HintBlockData
    | Record<string, any>
}
