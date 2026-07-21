/**
 * App全局配置 API
 */
import { get } from './request'

/**
 * 获取小程序功能开关配置
 * @returns {Promise} — resolve: { aiChatEnabled: boolean }
 */
export function getAppConfig() {
  return get('/api/v1/app/config')
}

export default { getAppConfig }
