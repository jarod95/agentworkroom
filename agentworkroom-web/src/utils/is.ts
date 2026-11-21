/** 类型判断工具 */

export function isString(val: unknown): val is string {
  return typeof val === 'string'
}

export function isNumber(val: unknown): val is number {
  return typeof val === 'number' && !Number.isNaN(val)
}

export function isBoolean(val: unknown): val is boolean {
  return typeof val === 'boolean'
}

export function isFunction(val: unknown): val is (...args: any[]) => any {
  return typeof val === 'function'
}

export function isArray(val: unknown): val is any[] {
  return Array.isArray(val)
}

export function isObject(val: unknown): val is Record<string, any> {
  return val !== null && typeof val === 'object' && !Array.isArray(val)
}

export function isNull(val: unknown): val is null {
  return val === null
}

export function isUndefined(val: unknown): val is undefined {
  return val === undefined
}

export function isEmpty(val: unknown): boolean {
  if (isNull(val) || isUndefined(val)) return true
  if (isString(val) || isArray(val)) return val.length === 0
  if (isObject(val)) return Object.keys(val).length === 0
  return false
}
