<template>
    <view class="container">
        <view class="content-area">
            <view class="greeting-card" @click="navigateTo('profile')">
                <view class="flex justify-between items-start">
                    <view>
                        <text class="text-sm opacity-80">{{ greetingCard.greeting }}</text>
                        <text class="text-xl font-bold block mt-1">{{ greetingCard.familyName }}</text>
                    </view>
                    <view class="w-24 h-24 bg-white/20 rounded-full flex items-center justify-center">
                        <text class="text-2xl">🏠</text>
                    </view>
                </view>
                <view class="flex items-center gap-4 mt-3 text-sm">
                    <text class="opacity-80"><text class="mr-1">📅</text>{{ greetingCard.nextMeeting }}</text>
                    <text class="opacity-80"><text class="mr-1">⏰</text>{{ greetingCard.meetingCount }}</text>
                </view>
            </view>
            
            <view class="grid grid-cols-4 gap-3 mx-4 mt-4">
                <view class="flex flex-col items-center" @click="navigateTo('record-meeting')">
                    <view class="w-28 h-28 bg-purple-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-purple-600 text-xl">➕</text>
                    </view>
                    <text class="text-xs text-gray-600">新建会议</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('theme')">
                    <view class="w-28 h-28 bg-yellow-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-yellow-600 text-xl">💡</text>
                    </view>
                    <text class="text-xs text-gray-600">主题推荐</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('meeting')">
                    <view class="w-28 h-28 bg-green-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-green-600 text-xl">📋</text>
                    </view>
                    <text class="text-xs text-gray-600">历史记录</text>
                </view>
                <view class="flex flex-col items-center" @click="navigateTo('compare')">
                    <view class="w-28 h-28 bg-blue-100 rounded-xl flex items-center justify-center mb-2">
                        <text class="text-blue-600 text-xl">📊</text>
                    </view>
                    <text class="text-xs text-gray-600">同龄对比</text>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📋</text>待办事项
                    </text>
                    <text class="text-xs text-purple-600">查看全部</text>
                </view>
                <view class="space-y-3">
                    <view 
                        v-for="todo in todoList" 
                        :key="todo.id" 
                        class="flex items-center gap-3 p-3 bg-gray-50 rounded-xl"
                    >
                        <view :class="['w-16 h-16 rounded-lg flex items-center justify-center', todo.emojiBg]">
                            <text :class="['text-sm', todo.emojiColor]">{{ todo.emoji }}</text>
                        </view>
                        <view class="flex-1">
                            <text class="text-sm font-medium text-gray-800 block">{{ todo.title }}</text>
                            <text class="text-xs text-gray-400">{{ todo.assignee }}负责 · {{ todo.deadline }}</text>
                        </view>
                        <view :class="getTodoStatusIcon(todo.status).class">
                            <text :class="getTodoStatusIcon(todo.status).textClass">{{ getTodoStatusIcon(todo.status).icon }}</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📅</text>近期会议
                    </text>
                    <text class="text-xs text-purple-600" @click="navigateTo('meeting')">更多</text>
                </view>
                <view class="space-y-3">
                    <view 
                        v-for="meeting in recentMeetings" 
                        :key="meeting.id" 
                        class="p-3 border border-gray-100 rounded-xl" 
                        @click="navigateTo('meeting-detail')"
                    >
                        <view class="flex items-center justify-between mb-2">
                            <text class="tag tag-primary">{{ meeting.title }}</text>
                            <text class="text-xs text-gray-400">{{ meeting.date }}</text>
                        </view>
                        <text class="text-sm text-gray-700 block mb-2">{{ meeting.summary || '暂无会议描述' }}</text>
                        <view class="flex items-center gap-4 text-xs text-gray-400">
                            <text><text class="mr-1">👥</text>4人参与</text>
                            <text><text class="mr-1 text-green-500">✓</text>3项待办</text>
                        </view>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4 mb-4">
                <view class="flex items-center justify-between mb-3">
                    <text class="font-semibold text-gray-800">
                        <text class="mr-2 text-purple-500">📈</text>本月数据
                    </text>
                    <text class="text-xs text-purple-600" @click="navigateTo('statistics')">详情</text>
                </view>
                <view class="grid grid-cols-3 gap-3">
                    <view class="text-center p-3 bg-purple-50 rounded-xl">
                        <text class="text-2xl font-bold text-purple-600">{{ statistics.meetingCount }}</text>
                        <text class="text-xs text-gray-500 block mt-1">会议次数</text>
                    </view>
                    <view class="text-center p-3 bg-green-50 rounded-xl">
                        <text class="text-2xl font-bold text-green-600">{{ statistics.completedTasks }}</text>
                        <text class="text-xs text-gray-500 block mt-1">待办完成</text>
                    </view>
                    <view class="text-center p-3 bg-blue-50 rounded-xl">
                        <text class="text-2xl font-bold text-blue-600">{{ statistics.participationRate }}</text>
                        <text class="text-xs text-gray-500 block mt-1">参与率</text>
                    </view>
                </view>
            </view>
        </view>
    </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '@/api/index.js'

const navigateTo = (page) => {
    const pageMap = {
        'profile': '/pages/profile/profile',
        'record-meeting': '/pages/record-meeting/record-meeting',
        'theme': '/pages/theme/theme',
        'meeting': '/pages/meeting/meeting',
        'compare': '/pages/compare/compare',
        'meeting-detail': '/pages/meeting-detail/meeting-detail',
        'statistics': '/pages/statistics/statistics'
    }
    
    if (pageMap[page]) {
        uni.navigateTo({ url: pageMap[page] })
    }
}

const todoList = ref([])
const recentMeetings = ref([])
const statistics = ref({
    meetingCount: 0,
    completedTasks: 0,
    participationRate: 0
})
const greetingCard = ref({
    greeting: '您好',
    familyName: uni.getStorageSync('userInfo').nickName || '新用户',
    nextMeeting: '',
    meetingCount: '还未举行家庭会议哦，期待您的家庭小议'
})
const loading = ref(true)

const getTodoStatusIcon = (status) => {
    if (status === 'completed') {
        return {
            class: 'w-10 h-10 bg-green-500 rounded-full flex items-center justify-center',
            textClass: 'text-white text-xs',
            icon: '✓'
        }
    }
    return {
        class: 'w-12 h-12 border-4 border-gray-300 rounded-full',
        textClass: '',
        icon: ''
    }
}

onMounted(async () => {
    try {
        // 先执行登录，确保获取到token
        await onHandeleLogin()
        
        // 登录完成后再执行其他API调用
        const [todosRes, meetingsRes, statsRes, greetingRes, familyRes] = await Promise.all([
            api.getTodos(),
            api.getMeetings(),
            api.getStatistics(),
            api.getGreetingCard(),
            api.getCurrentFamily()
        ])
        
        if (todosRes.code === 200) {
            todoList.value = todosRes.data
        }
        
        if (meetingsRes.code === 200) {
            recentMeetings.value = meetingsRes.data.slice(0, 2)
        }
        
        if (statsRes.code === 200) {
            const stats = statsRes.data
            statistics.value = {
                meetingCount: stats.thisMonthMeetings || stats.totalMeetings || 0,
                completedTasks: stats.completedTasks || 0,
                participationRate: '89%'
            }
        }
        if (greetingRes.code === 200) {
            uni.setStorageSync('hasFamily', familyRes.code === 200 && familyRes.family)
            
            // 检查是否有家庭信息
            const hasFamilyInfo = familyRes.code === 200 && familyRes.family
            
            if (!hasFamilyInfo) {
                // 无家庭信息时跳转到创建家庭页面
                uni.showModal({
                    title: '提示',
                    content: '请先创建家庭',
                    showCancel: false,
                    success: function(res) {
                        if (res.confirm) {
                            uni.navigateTo({ url: '/pages/create-family/create-family' })
                        }
                    }
                })
            } else if (greetingRes.hasData === false) {
                // 有家庭信息但无会议记录时跳转到创建会议页面
                uni.showModal({
                    title: '提示',
                    content: greetingRes.message,
                    showCancel: false,
                    success: function(res) {
                        if (res.confirm) {
                            uni.navigateTo({ url: '/pages/record-meeting/record-meeting' })
                        }
                    }
                })
            } else {
                greetingCard.value = greetingRes.data
            }
        }
    } catch (error) {
        console.error('获取数据失败:', error)
    } finally {
        loading.value = false
    }
})


const onHandeleLogin = () => {
    return new Promise((resolve) => {
        const token = uni.getStorageSync("token")
        if(token){
            resolve(token)
        } else {
            uni.login({
                success: (res) => {
                    if (res.errMsg === "login:ok") {
                        baseUserToken(res.code).then(() => {
                            resolve(uni.getStorageSync("token"))
                        })
                    } else {
                        resolve(null)
                    }
                },
                fail: () => {
                    resolve(null)
                }
            });
        }
    })
};

const baseUserToken = (code) => {
    return new Promise((resolve, reject) => {
        api.login(code).then((res) => {
            if (res.code === 200) {
                uni.setStorageSync("token", res.token);
                uni.setStorageSync("userInfo", res.userInfo);
                resolve(res);
            } else {
                reject(res);
            }
        }).catch((error) => {
            reject(error);
        });
    })
};
</script>

<style lang="scss" scoped>
.container {
    min-height: 100vh;
    background: #f5f7fa;
}

.content-area {
    padding-bottom: 120rpx;
}

.greeting-card {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    margin: 24rpx;
    padding: 32rpx;
    border-radius: 32rpx;
    color: #fff;
}
</style>
