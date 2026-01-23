<template>
    <view class="container">
        <view class="content-area">
            <view class="family-card mx-4 mt-4 p-5 rounded-2xl">
                <view class="flex items-center gap-4">
                    <view class="w-32 h-32 bg-white/20 rounded-full flex items-center justify-center">
                        <text class="text-3xl">🏠</text>
                    </view>
                    <view class="flex-1">
                        <text class="text-xl font-bold block">张明一家</text>
                        <text class="text-sm opacity-80 mt-2 block">成立于 2019年6月</text>
                        <text class="text-xs opacity-70 mt-1 block">已举办 12 次家庭会议</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">👨‍👩‍👧‍👦</text>家庭成员
                    </text>
                    <view @click="goToAddMember">
                        <text class="text-xs text-purple-600">+ 添加成员</text>
                    </view>
                </view>
                <view class="space-y-3">
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-24 h-24 bg-purple-500 rounded-full flex items-center justify-center text-white font-bold">爸</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">张爸爸</text>
                            <text class="text-xs text-gray-400">1985年5月 · 狮子座</text>
                            <view class="flex gap-1 mt-2">
                                <text class="text-xs bg-purple-100 text-purple-600 px-2 py-1 rounded">🏃</text>
                                <text class="text-xs bg-blue-100 text-blue-600 px-2 py-1 rounded">📖</text>
                            </view>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-24 h-24 bg-green-500 rounded-full flex items-center justify-center text-white font-bold">妈</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">李妈妈</text>
                            <text class="text-xs text-gray-400">1987年8月 · 处女座</text>
                            <view class="flex gap-1 mt-2">
                                <text class="text-xs bg-pink-100 text-pink-600 px-2 py-1 rounded">🎂</text>
                                <text class="text-xs bg-yellow-100 text-yellow-600 px-2 py-1 rounded">✈️</text>
                            </view>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-24 h-24 bg-blue-500 rounded-full flex items-center justify-center text-white font-bold">明</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">张小明 <text class="text-xs bg-purple-100 text-purple-600 px-2 py-1 rounded ml-2">10岁</text></text>
                            <text class="text-xs text-gray-400">2015年3月 · 双鱼座</text>
                            <view class="flex gap-1 mt-2">
                                <text class="text-xs bg-red-100 text-red-600 px-2 py-1 rounded">🏀</text>
                                <text class="text-xs bg-green-100 text-green-600 px-2 py-1 rounded">🔬</text>
                            </view>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                    
                    <view class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl">
                        <view class="w-24 h-24 bg-yellow-500 rounded-full flex items-center justify-center text-white font-bold">宝</view>
                        <view class="flex-1">
                            <text class="font-medium text-gray-800 block">张小宝 <text class="text-xs bg-green-100 text-green-600 px-2 py-1 rounded ml-2">5岁</text></text>
                            <text class="text-xs text-gray-400">2020年7月 · 巨蟹座</text>
                            <view class="flex gap-1 mt-2">
                                <text class="text-xs bg-blue-100 text-blue-600 px-2 py-1 rounded">🎨</text>
                                <text class="text-xs bg-orange-100 text-orange-600 px-2 py-1 rounded">🧱</text>
                            </view>
                        </view>
                        <text class="text-gray-300">›</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-pink-500">💝</text>家庭价值观
                    </text>
                    <text class="text-gray-400 text-sm">✏️</text>
                </view>
                <view class="bg-gradient-to-r from-pink-50 to-purple-50 p-4 rounded-xl">
                    <view class="flex items-center gap-2 mb-2">
                        <text class="text-pink-300">❝</text>
                        <text class="font-medium text-gray-800">相互尊重、坦诚沟通、共同成长</text>
                    </view>
                    <text class="text-xs text-gray-500">这是我们家庭的核心理念，每位成员都应该遵循</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-yellow-500">⭐</text>成长里程碑
                    </text>
                    <text class="text-xs text-purple-600">+ 添加记录</text>
                </view>
                <view class="relative pl-4 border-l-4 border-purple-200 space-y-4">
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-yellow-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年12月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小明通过钢琴三级考试</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-purple-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年10月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小宝开始上幼儿园</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-green-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年8月</text>
                        <text class="text-sm text-gray-700 mt-1 block">全家完成西藏旅行</text>
                    </view>
                    <view class="relative">
                        <view class="absolute -left-[36rpx] w-4 h-4 bg-blue-400 rounded-full border-4 border-white"></view>
                        <text class="text-xs text-gray-400">2024年6月</text>
                        <text class="text-sm text-gray-700 mt-1 block">小明获得三好学生称号</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
function goToAddMember() {
    uni.navigateTo({
        url: '/pages/add-member/add-member'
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

.family-card {
    background: linear-gradient(135deg, #667eea 0%, #ec4899 100%);
    color: #fff;
}
</style>
