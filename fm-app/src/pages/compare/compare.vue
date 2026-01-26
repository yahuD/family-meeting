<template>
    <view class="container">
        <view class="content-area">
            <view class="privacy-notice mx-4 mt-4 p-3 bg-blue-50 rounded-xl flex items-start gap-3">
                <text class="text-blue-500 mt-1">🛡️</text>
                <view class="flex-1">
                    <text class="text-xs text-blue-600 font-medium block">隐私保护说明</text>
                    <text class="text-xs text-gray-500 mt-1 block">所有对比数据已匿名化处理，不会显示任何可识别的家庭信息</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">👶</text>选择孩子年龄段
                    </text>
                </view>
                <view class="grid grid-cols-3 gap-2">
                    <view class="p-3 bg-gray-100 rounded-xl text-center">
                        <text class="text-2xl text-gray-400 block mb-1">👶</text>
                        <text class="text-xs text-gray-600">3-6岁</text>
                    </view>
                    <view class="p-3 bg-purple-100 rounded-xl text-center border-4 border-purple-500">
                        <text class="text-2xl text-purple-600 block mb-1">🧒</text>
                        <text class="text-xs text-purple-600 font-medium">7-12岁</text>
                    </view>
                    <view class="p-3 bg-gray-100 rounded-xl text-center">
                        <text class="text-2xl text-gray-400 block mb-1">🎓</text>
                        <text class="text-xs text-gray-600">13-18岁</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-orange-500">🔥</text>7-12岁家庭热门话题
                    </text>
                    <text class="text-xs text-gray-400">基于256个家庭</text>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3 p-3 bg-gradient-to-r from-red-50 to-orange-50 rounded-xl">
                        <text class="text-lg font-bold text-red-500 w-6">1</text>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">电子产品使用</text>
                            <text class="text-xs text-gray-400">讨论频次: 每周1.2次</text>
                        </view>
                        <view class="text-right">
                            <text class="text-lg font-bold text-red-500">78%</text>
                            <text class="text-xs text-gray-400 block">家庭关注</text>
                        </view>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gradient-to-r from-orange-50 to-yellow-50 rounded-xl">
                        <text class="text-lg font-bold text-orange-500 w-6">2</text>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">学习时间管理</text>
                            <text class="text-xs text-gray-400">讨论频次: 每周0.9次</text>
                        </view>
                        <view class="text-right">
                            <text class="text-lg font-bold text-orange-500">65%</text>
                            <text class="text-xs text-gray-400 block">家庭关注</text>
                        </view>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gradient-to-r from-yellow-50 to-green-50 rounded-xl">
                        <text class="text-lg font-bold text-yellow-600 w-6">3</text>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">零花钱与理财</text>
                            <text class="text-xs text-gray-400">讨论频次: 每两周0.8次</text>
                        </view>
                        <view class="text-right">
                            <text class="text-lg font-bold text-yellow-600">58%</text>
                            <text class="text-xs text-gray-400 block">家庭关注</text>
                        </view>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gradient-to-r from-green-50 to-teal-50 rounded-xl">
                        <text class="text-lg font-bold text-green-500 w-6">4</text>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">家务分工</text>
                            <text class="text-xs text-gray-400">讨论频次: 每两周0.6次</text>
                        </view>
                        <view class="text-right">
                            <text class="text-lg font-bold text-green-500">52%</text>
                            <text class="text-xs text-gray-400 block">家庭关注</text>
                        </view>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gradient-to-r from-teal-50 to-blue-50 rounded-xl">
                        <text class="text-lg font-bold text-teal-500 w-6">5</text>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">周末活动安排</text>
                            <text class="text-xs text-gray-400">讨论频次: 每周0.5次</text>
                        </view>
                        <view class="text-right">
                            <text class="text-lg font-bold text-teal-500">45%</text>
                            <text class="text-xs text-gray-400 block">家庭关注</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-yellow-500">🏆</text>家庭参与度排行
                    </text>
                    <text class="text-xs text-gray-400">匿名展示</text>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3">
                        <text class="text-lg font-bold text-yellow-500 w-6">🥇</text>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">幸福之家 💛</text>
                            <text class="text-xs text-gray-400">连续参与12周 · 参与率100%</text>
                        </view>
                        <view class="text-right">
                            <text class="text-sm font-bold text-purple-600">98</text>
                            <text class="text-xs text-gray-400 block">积分</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3">
                        <text class="text-lg font-bold text-gray-400 w-6">🥈</text>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">快乐小窝 🏠</text>
                            <text class="text-xs text-gray-400">连续参与10周 · 参与率95%</text>
                        </view>
                        <view class="text-right">
                            <text class="text-sm font-bold text-purple-600">92</text>
                            <text class="text-xs text-gray-400 block">积分</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3">
                        <text class="text-lg font-bold text-orange-400 w-6">🥉</text>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">温馨港湾 🌟</text>
                            <text class="text-xs text-gray-400">连续参与8周 · 参与率92%</text>
                        </view>
                        <view class="text-right">
                            <text class="text-sm font-bold text-purple-600">87</text>
                            <text class="text-xs text-gray-400 block">积分</text>
                        </view>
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
</style>
