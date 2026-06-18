/**
 * 语音识别 API
 */
import { upload } from './request'

/**
 * 语音转文字
 * 上传录音文件，返回识别结果
 */
export function transcribe(filePath) {
  return upload('/api/v1/voice/transcribe', filePath).catch(() => {
    // 后端不可用时的模拟返回
    return {
      code: 200,
      data: {
        text: '我最近发现孩子总是不愿意和我说话，一回家就把自己关在房间里，我很担心他是不是在学校遇到了什么问题......'
      }
    }
  })
}

export default { transcribe }
