<script setup>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

onLaunch(() => {
    console.log('App Launch')
})

onShow(() => {
    console.log('App Show')
})

onHide(() => {
    console.log('App Hide')
})
</script>

<style lang="scss">
@import './uni.scss';
@import './styles/utilities.css';

view,
text,
button,
image,
input,
textarea {
    box-sizing: border-box;
}

page {
    background-color: #f5f7fa;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
    font-size: 28rpx;
    line-height: 1.5;
    color: #333;
}

.tag {
    display: inline-block;
    padding: 8rpx 20rpx;
    border-radius: 24rpx;
    font-size: 24rpx;
    font-weight: 500;
}

.tag-primary {
    background: rgba(102, 126, 234, 0.1);
    color: #667eea;
}

.tag-success {
    background: rgba(76, 175, 80, 0.1);
    color: #4caf50;
}

.tag-warning {
    background: rgba(255, 193, 7, 0.1);
    color: #ffc107;
}

.tag-info {
    background: rgba(33, 150, 243, 0.1);
    color: #2196f3;
}

.btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 12rpx;
    padding: 20rpx 40rpx;
    border-radius: 40rpx;
    font-size: 28rpx;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s;
    border: none;
}

.btn-primary {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.btn-secondary {
    background: #f0f2f5;
    color: #666;
}

.btn-outline {
    background: transparent;
    border: 4rpx solid #667eea;
    color: #667eea;
}

.empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 120rpx 40rpx;
    text-align: center;
}

.empty-state-icon {
    font-size: 128rpx;
    margin-bottom: 40rpx;
    opacity: 0.3;
}

.empty-state-title {
    font-size: 32rpx;
    font-weight: 600;
    color: #666;
    margin-bottom: 16rpx;
}

.empty-state-desc {
    font-size: 26rpx;
    color: #999;
    margin-bottom: 40rpx;
}

.card {
    background: #fff;
    border-radius: 24rpx;
    padding: 32rpx;
    margin: 24rpx;
    box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

input,
textarea {
    -webkit-appearance: none;
    appearance: none;
    outline: none;
    border: none;
    background: transparent;
    font-family: inherit;
    width: 100%;
    height: 100%;
    padding: 0;
    margin: 0;
    box-sizing: border-box;
    line-height: 1.5;
}

input::-webkit-input-placeholder,
textarea::-webkit-input-placeholder {
    color: #9ca3af;
}

input:focus,
textarea:focus {
    outline: none;
}

input[type="date"]::-webkit-calendar-picker-indicator {
    cursor: pointer;
}
</style>
