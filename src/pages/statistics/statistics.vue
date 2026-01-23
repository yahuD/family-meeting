<template>
    <view class="container">
        <view class="content-area">
            <view class="period-selector mx-4 mt-4 flex gap-2">
                <view class="period-chip active">本月</view>
                <view class="period-chip">本季度</view>
                <view class="period-chip">本年</view>
                <view class="period-chip">全部</view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📈</text>会议趋势
                    </text>
                    <view class="flex gap-2">
                        <text class="text-xs text-purple-600 px-2 py-1 bg-purple-50 rounded">次数</text>
                        <text class="text-xs text-gray-400 px-2 py-1">决议</text>
                    </view>
                </view>
                <view class="chart-placeholder h-48 bg-gradient-to-r from-purple-50 to-indigo-50 rounded-xl flex items-center justify-center">
                    <text class="text-4xl">📊</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-green-500">✅</text>决议完成率
                    </text>
                </view>
                <view class="flex items-center gap-4">
                    <view class="circular-chart w-24 h-24">
                        <view class="circular-bg w-24 h-24 rounded-full flex items-center justify-center">
                            <text class="text-xl font-bold text-green-600">89%</text>
                        </view>
                    </view>
                    <view class="flex-1">
                        <view class="flex items-center justify-between mb-2">
                            <text class="text-sm text-gray-600">已完成</text>
                            <text class="text-sm font-medium text-green-600">45项</text>
                        </view>
                        <view class="flex items-center justify-between mb-2">
                            <text class="text-sm text-gray-600">进行中</text>
                            <text class="text-sm font-medium text-yellow-600">5项</text>
                        </view>
                        <view class="flex items-center justify-between">
                            <text class="text-sm text-gray-600">未开始</text>
                            <text class="text-sm font-medium text-gray-400">1项</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-blue-500">👥</text>参与情况
                    </text>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3">
                        <view class="w-16 h-16 bg-purple-500 rounded-full flex items-center justify-center text-white font-bold">爸</view>
                        <view class="flex-1">
                            <view class="flex justify-between mb-1">
                                <text class="text-sm font-medium text-gray-800">张爸爸</text>
                                <text class="text-sm text-purple-600">100%</text>
                            </view>
                            <view class="progress-bar h-2 bg-gray-100 rounded-full">
                                <view class="progress-fill h-full bg-purple-500 rounded-full" style="width: 100%"></view>
                            </view>
                        </view>
                    </view>
                    <view class="flex items-center gap-3">
                        <view class="w-16 h-16 bg-green-500 rounded-full flex items-center justify-center text-white font-bold">妈</view>
                        <view class="flex-1">
                            <view class="flex justify-between mb-1">
                                <text class="text-sm font-medium text-gray-800">李妈妈</text>
                                <text class="text-sm text-purple-600">95%</text>
                            </view>
                            <view class="progress-bar h-2 bg-gray-100 rounded-full">
                                <view class="progress-fill h-full bg-purple-500 rounded-full" style="width: 95%"></view>
                            </view>
                        </view>
                    </view>
                    <view class="flex items-center gap-3">
                        <view class="w-16 h-16 bg-blue-500 rounded-full flex items-center justify-center text-white font-bold">明</view>
                        <view class="flex-1">
                            <view class="flex justify-between mb-1">
                                <text class="text-sm font-medium text-gray-800">张小明</text>
                                <text class="text-sm text-purple-600">92%</text>
                            </view>
                            <view class="progress-bar h-2 bg-gray-100 rounded-full">
                                <view class="progress-fill h-full bg-purple-500 rounded-full" style="width: 92%"></view>
                            </view>
                        </view>
                    </view>
                    <view class="flex items-center gap-3">
                        <view class="w-16 h-16 bg-yellow-500 rounded-full flex items-center justify-center text-white font-bold">宝</view>
                        <view class="flex-1">
                            <view class="flex justify-between mb-1">
                                <text class="text-sm font-medium text-gray-800">张小宝</text>
                                <text class="text-sm text-purple-600">70%</text>
                            </view>
                            <view class="progress-bar h-2 bg-gray-100 rounded-full">
                                <view class="progress-fill h-full bg-purple-500 rounded-full" style="width: 70%"></view>
                            </view>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-orange-500">🔥</text>热门话题
                    </text>
                </view>
                <view class="grid grid-cols-2 gap-3">
                    <view class="p-3 bg-purple-50 rounded-xl">
                        <text class="text-purple-600 block mb-1">📱</text>
                        <text class="text-sm font-medium text-gray-800 block">电子产品使用</text>
                        <text class="text-xs text-gray-400 mt-1 block">讨论了8次</text>
                    </view>
                    <view class="p-3 bg-green-50 rounded-xl">
                        <text class="text-green-600 block mb-1">📚</text>
                        <text class="text-sm font-medium text-gray-800 block">学习习惯</text>
                        <text class="text-xs text-gray-400 mt-1 block">讨论了6次</text>
                    </view>
                    <view class="p-3 bg-yellow-50 rounded-xl">
                        <text class="text-yellow-600 block mb-1">💰</text>
                        <text class="text-sm font-medium text-gray-800 block">零花钱管理</text>
                        <text class="text-xs text-gray-400 mt-1 block">讨论了5次</text>
                    </view>
                    <view class="p-3 bg-blue-50 rounded-xl">
                        <text class="text-blue-600 block mb-1">✈️</text>
                        <text class="text-sm font-medium text-gray-800 block">周末活动</text>
                        <text class="text-xs text-gray-400 mt-1 block">讨论了4次</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4 mb-4">
                <view class="flex items-center justify-between mb-4">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-pink-500">🏆</text>成就徽章
                    </text>
                </view>
                <view class="flex flex-wrap gap-4">
                    <view class="badge-item flex flex-col items-center">
                        <view class="badge-icon w-16 h-16 bg-yellow-100 rounded-full flex items-center justify-center mb-1">
                            <text class="text-2xl">🥇</text>
                        </view>
                        <text class="text-xs text-gray-600">全勤奖</text>
                    </view>
                    <view class="badge-item flex flex-col items-center">
                        <view class="badge-icon w-16 h-16 bg-purple-100 rounded-full flex items-center justify-center mb-1">
                            <text class="text-2xl">💡</text>
                        </view>
                        <text class="text-xs text-gray-600">最佳主持人</text>
                    </view>
                    <view class="badge-item flex flex-col items-center">
                        <view class="badge-icon w-16 h-16 bg-green-100 rounded-full flex items-center justify-center mb-1">
                            <text class="text-2xl">✅</text>
                        </view>
                        <text class="text-xs text-gray-600">决议达人</text>
                    </view>
                    <view class="badge-item flex flex-col items-center">
                        <view class="badge-icon w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center mb-1">
                            <text class="text-2xl">👨‍👩‍👧‍👦</text>
                        </view>
                        <text class="text-xs text-gray-600">模范家庭</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 120rpx;
}

.period-selector {
    white-space: nowrap;
    overflow-x: auto;
}

.period-chip {
    padding: 16rpx 32rpx;
    background: #f3f4f6;
    color: #666;
    font-size: 26rpx;
    border-radius: 40rpx;
    
    &.active {
        background: #667eea;
        color: #fff;
    }
}

.circular-bg {
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
    border: 8rpx solid rgba(102, 126, 234, 0.2);
}

.progress-bar {
    background: #f0f0f0;
}

.progress-fill {
    background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}
</style>
