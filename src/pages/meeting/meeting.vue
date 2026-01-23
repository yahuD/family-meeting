<template>
    <view class="container">
        <view class="content-area">
            <scroll-view scroll-x class="time-filter-scroll">
                <view class="flex gap-2 px-4 mt-4">
                    <view class="filter-chip active">全部</view>
                    <view class="filter-chip">2025年</view>
                    <view class="filter-chip">1月</view>
                    <view class="filter-chip">12月</view>
                </view>
            </scroll-view>
            
            <view class="grid grid-cols-3 gap-3 mx-4 mt-4">
                <view class="text-center p-3 bg-purple-50 rounded-xl">
                    <text class="text-xl font-bold text-purple-600">12</text>
                    <text class="text-xs text-gray-500 block mt-1">总会议数</text>
                </view>
                <view class="text-center p-3 bg-green-50 rounded-xl">
                    <text class="text-xl font-bold text-green-600">89%</text>
                    <text class="text-xs text-gray-500 block mt-1">平均参与</text>
                </view>
                <view class="text-center p-3 bg-blue-50 rounded-xl">
                    <text class="text-xl font-bold text-blue-600">34</text>
                    <text class="text-xs text-gray-500 block mt-1">待办完成</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📅</text>会议记录
                    </text>
                </view>
                <view class="space-y-4">
                    <view class="border-b border-gray-100 pb-4 last:border-0 last:pb-0" @click="navigateToDetail">
                        <view class="flex items-center justify-between mb-2">
                            <view class="flex items-center gap-2">
                                <text class="tag tag-primary">学习习惯</text>
                                <text class="text-xs text-gray-400">第12次</text>
                            </view>
                            <text class="text-xs text-gray-400">1月18日 周六</text>
                        </view>
                        <text class="font-medium text-gray-800 block mb-2">关于如何培养良好学习习惯的讨论</text>
                        <view class="flex items-center justify-between">
                            <view class="flex -space-x-2">
                                <view class="w-7 h-7 bg-purple-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">爸</view>
                                <view class="w-7 h-7 bg-green-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">妈</view>
                                <view class="w-7 h-7 bg-blue-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">明</view>
                                <view class="w-7 h-7 bg-yellow-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">宝</view>
                            </view>
                            <view class="flex items-center gap-3 text-xs text-gray-400">
                                <text><text class="mr-1">📋</text>5项决议</text>
                                <text><text class="mr-1 text-green-500">✓</text>3/5完成</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="border-b border-gray-100 pb-4 last:border-0 last:pb-0" @click="navigateToDetail">
                        <view class="flex items-center justify-between mb-2">
                            <view class="flex items-center gap-2">
                                <text class="tag tag-success">周末活动</text>
                                <text class="text-xs text-gray-400">第11次</text>
                            </view>
                            <text class="text-xs text-gray-400">1月11日 周六</text>
                        </view>
                        <text class="font-medium text-gray-800 block mb-2">安排寒假家庭旅行计划</text>
                        <view class="flex items-center justify-between">
                            <view class="flex -space-x-2">
                                <view class="w-7 h-7 bg-purple-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">爸</view>
                                <view class="w-7 h-7 bg-green-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">妈</view>
                                <view class="w-7 h-7 bg-blue-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">明</view>
                                <view class="w-7 h-7 bg-yellow-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">宝</view>
                            </view>
                            <view class="flex items-center gap-3 text-xs text-gray-400">
                                <text><text class="mr-1">📋</text>7项决议</text>
                                <text><text class="mr-1 text-green-500">✓</text>5/7完成</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="border-b border-gray-100 pb-4 last:border-0 last:pb-0" @click="navigateToDetail">
                        <view class="flex items-center justify-between mb-2">
                            <view class="flex items-center gap-2">
                                <text class="tag tag-warning">零花钱</text>
                                <text class="text-xs text-gray-400">第10次</text>
                            </view>
                            <text class="text-xs text-gray-400">1月4日 周六</text>
                        </view>
                        <text class="font-medium text-gray-800 block mb-2">讨论月度零花钱分配方案</text>
                        <view class="flex items-center justify-between">
                            <view class="flex -space-x-2">
                                <view class="w-7 h-7 bg-purple-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">爸</view>
                                <view class="w-7 h-7 bg-green-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">妈</view>
                                <view class="w-7 h-7 bg-blue-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">明</view>
                            </view>
                            <view class="flex items-center gap-3 text-xs text-gray-400">
                                <text><text class="mr-1">📋</text>4项决议</text>
                                <text><text class="mr-1 text-green-500">✓</text>4/4完成</text>
                            </view>
                        </view>
                    </view>
                    
                    <view class="border-b border-gray-100 pb-4 last:border-0 last:pb-0" @click="navigateToDetail">
                        <view class="flex items-center justify-between mb-2">
                            <view class="flex items-center gap-2">
                                <text class="tag tag-info">节日计划</text>
                                <text class="text-xs text-gray-400">第9次</text>
                            </view>
                            <text class="text-xs text-gray-400">12月28日 周六</text>
                        </view>
                        <text class="font-medium text-gray-800 block mb-2">春节活动安排与红包预算</text>
                        <view class="flex items-center justify-between">
                            <view class="flex -space-x-2">
                                <view class="w-7 h-7 bg-purple-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">爸</view>
                                <view class="w-7 h-7 bg-green-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">妈</view>
                                <view class="w-7 h-7 bg-blue-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">明</view>
                                <view class="w-7 h-7 bg-yellow-500 rounded-full border-2 border-white flex items-center justify-center text-white text-xs">宝</view>
                            </view>
                            <view class="flex items-center gap-3 text-xs text-gray-400">
                                <text><text class="mr-1">📋</text>6项决议</text>
                                <text><text class="mr-1 text-green-500">✓</text>6/6完成</text>
                            </view>
                        </view>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
const navigateToDetail = () => {
    uni.navigateTo({
        url: '/pages/meeting-detail/meeting-detail'
    })
}
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 120rpx;
}

.time-filter-scroll {
    white-space: nowrap;
}

.filter-chip {
    padding: 16rpx 32rpx;
    background: #f3f4f6;
    color: #666;
    font-size: 26rpx;
    border-radius: 40rpx;
    display: inline-block;
    margin-right: 16rpx;
    
    &.active {
        background: #667eea;
        color: #fff;
    }
}
</style>
