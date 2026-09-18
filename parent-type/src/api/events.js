/**
 * 埋点旁路 — fire-and-forget
 * 500ms 微批合并；任何失败静默丢弃，永不 toast、永不阻塞业务（PRD action-loop §8）
 */
import { post } from './request'

const FLUSH_DELAY = 500
const BATCH_MAX = 20

let queue = []
let timer = null

export function trackEvent(event, props) {
  trackEvents([{ event, props }])
}

export function trackEvents(events, appSource = 'parent_type') {
  queue.push(...events.map(e => ({ event: e.event, props: e.props || null })))
  if (!timer) {
    timer = setTimeout(() => {
      const batch = queue.slice(0, BATCH_MAX)
      queue = []
      timer = null
      if (batch.length) {
        post('/api/v1/common/events', { appSource, events: batch }, { silent: true })
          .catch(() => {})
      }
    }, FLUSH_DELAY)
  }
}
