<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useAppStore } from '@/store/app'

const appStore = useAppStore()

onLaunch(() => {
  console.log('[App] 家晤小程序启动 v2.0.0')
  appStore.init()
})

onShow(() => {
  console.log('[App] 前台显示')
})

onHide(() => {
  console.log('[App] 后台隐藏')
})
</script>

<style lang="scss">
@import '@/styles/global.scss';
</style>
