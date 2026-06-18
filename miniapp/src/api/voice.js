/**
 * 语音识别 API
 * 主路径：客户端 WechatSI 插件（voice-recorder 组件内）
 * 备用路径：上传音频到后端转写
 */
import { upload } from './request'

/**
 * 语音转文字（后端路径，用于兜底）
 * 上传录音文件，返回识别结果
 */
export function transcribe(filePath, duration = 0) {
  return upload('/api/v1/voice/transcribe', filePath, { duration })
}

export default { transcribe }
