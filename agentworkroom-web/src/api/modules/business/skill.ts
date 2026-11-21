import request from '@/api'

/** 技能记录 */
export interface SkillRecord {
  id: number
  name: string
  type: string
  location: string
  descript: string
}

/** 技能 DTO */
export interface SkillDTO {
  id?: number
  name: string
  type: string
  location: string
  descript?: string
}

/** 查询所有技能 */
export const getSkillList = () =>
  request.get('/skill')

/** 根据ID查询技能 */
export const getSkillById = (id: number) =>
  request.get(`/skill/${id}`)

/** 新增技能 */
export const addSkill = (data: SkillDTO) =>
  request.post('/skill', data)

/** 修改技能 */
export const updateSkill = (data: SkillDTO) =>
  request.put('/skill', data)

/** 删除技能 */
export const deleteSkill = (id: number) =>
  request.delete(`/skill/${id}`)
