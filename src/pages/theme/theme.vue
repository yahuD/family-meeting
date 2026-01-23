<template>
    <view class="container">
        <view class="content-area">
            <view class="ai-recommend-card">
                <view class="flex items-center gap-3">
                    <view class="w-20 h-20 bg-white/20 rounded-full flex items-center justify-center">
                        <text class="text-lg">🤖</text>
                    </view>
                    <view class="flex-1">
                        <text class="text-sm opacity-90 block">AI为您精选</text>
                        <text class="font-bold block">本周推荐话题</text>
                    </view>
                </view>
            </view>
            
            <scroll-view scroll-x class="age-filter-scroll">
                <view class="flex gap-2 px-4 mt-4">
                    <view class="filter-chip active">全部年龄</view>
                    <view class="filter-chip">3-6岁</view>
                    <view class="filter-chip">7-12岁</view>
                    <view class="filter-chip">13-18岁</view>
                </view>
            </scroll-view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-orange-500">🔥</text>热门推荐
                    </text>
                    <text class="text-xs text-gray-400">本周热度</text>
                </view>
                <view class="space-y-3">
                    <view class="p-3 bg-gradient-to-r from-purple-50 to-indigo-50 rounded-xl">
                        <view class="flex items-start gap-3">
                            <view class="w-20 h-20 bg-purple-100 rounded-lg flex items-center justify-center flex-shrink-0">
                                <text class="text-purple-600 text-xl">📱</text>
                            </view>
                            <view class="flex-1">
                                <view class="flex items-center gap-2 mb-1">
                                    <text class="font-medium text-gray-800">电子产品使用时间</text>
                                    <text class="text-xs bg-red-100 text-red-600 px-2 py-1 rounded">🔥热门</text>
                                </view>
                                <text class="text-xs text-gray-500 block mb-2">讨论每天使用手机、平板电脑的时长限制</text>
                                <view class="flex items-center gap-3 text-xs text-gray-400">
                                    <text><text class="mr-1">👍</text>128</text>
                                    <text><text class="mr-1">👨‍👩‍👧‍👦</text>89个家庭使用</text>
                                </view>
                            </view>
                            <text class="text-purple-500 text-xl font-bold">+</text>
                        </view>
                    </view>
                    
                    <view class="p-3 bg-gradient-to-r from-yellow-50 to-orange-50 rounded-xl">
                        <view class="flex items-start gap-3">
                            <view class="w-20 h-20 bg-yellow-100 rounded-lg flex items-center justify-center flex-shrink-0">
                                <text class="text-yellow-600 text-xl">⭐</text>
                            </view>
                            <view class="flex-1">
                                <text class="font-medium text-gray-800 block mb-1">设定新年目标</text>
                                <text class="text-xs text-gray-500 block mb-2">一起制定2025年家庭共同目标和个人成长计划</text>
                                <view class="flex items-center gap-3 text-xs text-gray-400">
                                    <text><text class="mr-1">👍</text>96</text>
                                    <text><text class="mr-1">👨‍👩‍👧‍👦</text>67个家庭使用</text>
                                </view>
                            </view>
                            <text class="text-purple-500 text-xl font-bold">+</text>
                        </view>
                    </view>
                    
                    <view class="p-3 bg-gradient-to-r from-green-50 to-teal-50 rounded-xl">
                        <view class="flex items-start gap-3">
                            <view class="w-20 h-20 bg-green-100 rounded-lg flex items-center justify-center flex-shrink-0">
                                <text class="text-green-600 text-xl">💝</text>
                            </view>
                            <view class="flex-1">
                                <text class="font-medium text-gray-800 block mb-1">表达感谢与爱意</text>
                                <text class="text-xs text-gray-500 block mb-2">分享本周想感谢家人的事情，增进感情</text>
                                <view class="flex items-center gap-3 text-xs text-gray-400">
                                    <text><text class="mr-1">👍</text>85</text>
                                    <text><text class="mr-1">👨‍👩‍👧‍👦</text>54个家庭使用</text>
                                </view>
                            </view>
                            <text class="text-purple-500 text-xl font-bold">+</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📁</text>按分类查看
                    </text>
                </view>
                <view class="grid grid-cols-2 gap-3">
                    <view class="p-3 bg-red-50 rounded-xl">
                        <text class="text-red-500 text-xl block mb-2">💑</text>
                        <text class="font-medium text-gray-800 block">亲子关系</text>
                        <text class="text-xs text-gray-400 mt-1 block">23个话题</text>
                    </view>
                    <view class="p-3 bg-blue-50 rounded-xl">
                        <text class="text-blue-500 text-xl block mb-2">📚</text>
                        <text class="font-medium text-gray-800 block">学习成长</text>
                        <text class="text-xs text-gray-400 mt-1 block">31个话题</text>
                    </view>
                    <view class="p-3 bg-green-50 rounded-xl">
                        <text class="text-green-500 text-xl block mb-2">🏃</text>
                        <text class="font-medium text-gray-800 block">生活习惯</text>
                        <text class="text-xs text-gray-400 mt-1 block">18个话题</text>
                    </view>
                    <view class="p-3 bg-yellow-50 rounded-xl">
                        <text class="text-yellow-600 text-xl block mb-2">💰</text>
                        <text class="font-medium text-gray-800 block">金钱观念</text>
                        <text class="text-xs text-gray-400 mt-1 block">12个话题</text>
                    </view>
                    <view class="p-3 bg-purple-50 rounded-xl">
                        <text class="text-purple-500 text-xl block mb-2">👥</text>
                        <text class="font-medium text-gray-800 block">社交技能</text>
                        <text class="text-xs text-gray-400 mt-1 block">15个话题</text>
                    </view>
                    <view class="p-3 bg-pink-50 rounded-xl">
                        <text class="text-pink-500 text-xl block mb-2">🌟</text>
                        <text class="font-medium text-gray-800 block">梦想规划</text>
                        <text class="text-xs text-gray-400 mt-1 block">19个话题</text>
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

.ai-recommend-card {
    background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
    margin: 24rpx;
    padding: 32rpx;
    border-radius: 24rpx;
    color: #fff;
}

.age-filter-scroll {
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
