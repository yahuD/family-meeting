<template>
    <view class="container">
        <view class="content-area">
            <view class="meeting-header mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center justify-between mb-3">
                    <text class="tag tag-primary">学习习惯</text>
                    <text class="text-xs text-white/80">第12次 · 1月18日 周六 20:00</text>
                </view>
                <text class="text-lg font-bold block">关于如何培养良好学习习惯的讨论</text>
                <view class="flex items-center gap-4 mt-3 text-sm text-white/80">
                    <text><text class="mr-1">👥</text>4人参与</text>
                    <text><text class="mr-1">⏱</text>45分钟</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">👥</text>参会人员
                    </text>
                </view>
                <view class="flex -space-x-2">
                    <view class="w-20 h-20 bg-purple-500 rounded-full border-4 border-white flex items-center justify-center text-white text-lg font-bold">爸</view>
                    <view class="w-20 h-20 bg-green-500 rounded-full border-4 border-white flex items-center justify-center text-white text-lg font-bold">妈</view>
                    <view class="w-20 h-20 bg-blue-500 rounded-full border-4 border-white flex items-center justify-center text-white text-lg font-bold">明</view>
                    <view class="w-20 h-20 bg-yellow-500 rounded-full border-4 border-white flex items-center justify-center text-white text-lg font-bold">宝</view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-green-500">📋</text>会议决议
                    </text>
                    <text class="text-xs text-gray-400">5项决议 · 已完成3项</text>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3 p-3 bg-green-50 rounded-xl">
                        <view class="w-10 h-10 bg-green-500 rounded-full flex items-center justify-center text-white">✓</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">每天完成作业后检查一遍</text>
                            <text class="text-xs text-gray-400">负责人: 张小明 · 1月25日前</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-green-50 rounded-xl">
                        <view class="w-10 h-10 bg-green-500 rounded-full flex items-center justify-center text-white">✓</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">周末增加1小时阅读时间</text>
                            <text class="text-xs text-gray-400">负责人: 张小明 · 持续进行</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-green-50 rounded-xl">
                        <view class="w-10 h-10 bg-green-500 rounded-full flex items-center justify-center text-white">✓</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">电子产品使用不超过1小时/天</text>
                            <text class="text-xs text-gray-400">负责人: 全员 · 持续进行</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-10 h-10 border-4 border-gray-300 rounded-full"></view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">书包每天整理好再睡觉</text>
                            <text class="text-xs text-gray-400">负责人: 张小宝 · 1月20日前</text>
                        </view>
                    </view>
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-10 h-10 border-4 border-gray-300 rounded-full"></view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">每周日晚上召开15分钟家庭读书会</text>
                            <text class="text-xs text-gray-400">负责人: 张爸爸 · 1月26日开始</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-blue-500">💬</text>会议纪要
                    </text>
                </view>
                <view class="p-3 bg-gray-50 rounded-xl">
                    <text class="text-sm text-gray-700 leading-relaxed block">
                        本次家庭会议围绕孩子们的学习习惯培养展开讨论。大家都认同良好的学习习惯对未来的重要性。经过讨论，确定了以下几项具体措施：每天放学后先完成作业、作业完成后自我检查、睡前整理书包、周末增加阅读时间等。大人们也承诺以身作则，减少在孩子面前使用手机的频率。
                    </text>
                </view>
            </view>
            
            <view class="card mt-4 mb-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-pink-500">📝</text>会议照片
                    </text>
                </view>
                <view class="grid grid-cols-3 gap-2">
                    <view class="aspect-square bg-gray-100 rounded-xl flex items-center justify-center">
                        <text class="text-2xl">📷</text>
                    </view>
                    <view class="aspect-square bg-gray-100 rounded-xl flex items-center justify-center">
                        <text class="text-2xl">📷</text>
                    </view>
                    <view class="aspect-square bg-gray-100 rounded-xl flex items-center justify-center">
                        <text class="text-2xl">📷</text>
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

.meeting-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
}

.aspect-square {
    aspect-ratio: 1;
}
</style>
