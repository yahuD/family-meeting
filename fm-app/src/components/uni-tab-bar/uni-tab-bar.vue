<template>
    <view class="uni-tab-bar">
        <scroll-view scroll-x class="uni-scroll-view">
            <view class="uni-tab-scroll">
                <view 
                    v-for="(item, index) in tabList" 
                    :key="index"
                    class="uni-tab-item"
                    :class="{ active: currentTab === index }"
                    @click="switchTab(index)"
                >
                    <text class="uni-tab-icon">{{ item.icon }}</text>
                    <text class="uni-tab-label">{{ item.text }}</text>
                </view>
            </view>
        </scroll-view>
    </view>
</template>

<script setup>
import { ref } from 'vue'

const currentTab = ref(0)

const tabList = [
    { text: '首页', icon: '🏠' },
    { text: '主题', icon: '💡' },
    { text: '会议', icon: '📅' },
    { text: '对比', icon: '📊' },
    { text: '家庭', icon: '👨‍👩‍👧‍👦' }
]

const switchTab = (index) => {
    currentTab.value = index
}
</script>

<style lang="scss" scoped>
.uni-tab-bar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 120rpx;
    background: #fff;
    border-top: 2rpx solid #e0e0e0;
    z-index: 100;
}

.uni-scroll-view {
    height: 100%;
}

.uni-tab-scroll {
    display: flex;
    justify-content: space-around;
    align-items: center;
    height: 100%;
    padding-bottom: 16rpx;
}

.uni-tab-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8rpx;
    padding: 16rpx 24rpx;
    border-radius: 16rpx;
    transition: all 0.3s;
    
    &.active {
        .uni-tab-icon {
            color: #667eea;
        }
        
        .uni-tab-label {
            color: #667eea;
            font-weight: 600;
        }
    }
}

.uni-tab-icon {
    font-size: 40rpx;
    color: #999;
}

.uni-tab-label {
    font-size: 20rpx;
    color: #999;
}
</style>
