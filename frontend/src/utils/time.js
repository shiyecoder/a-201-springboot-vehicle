import dayjs from 'dayjs'

/**
 * 全局时间格式化函数
 * @param {string|Date} time - 时间值
 * @param {string} format - 格式，默认 YYYY-MM-DD HH:mm:ss
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  return dayjs(time).format(format)
}

/**
 * 格式化日期（不含时间）
 */
export function formatDate(time) {
  return formatTime(time, 'YYYY-MM-DD')
}
