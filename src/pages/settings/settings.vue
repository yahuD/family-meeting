<template>
    <view class="container">
        <view class="content-area">
            <view class="card">
                <view class="section-title">账号设置</view>
                <view class="menu-list">
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">👤</text>
                            <text class="menu-text">个人资料</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🔐</text>
                            <text class="menu-text">账号安全</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">📱</text>
                            <text class="menu-text">绑定手机</text>
                        </view>
                        <text class="menu-text text-gray-400 mr-3">138****8888</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="section-title">通知设置</view>
                <view class="menu-list">
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🔔</text>
                            <text class="menu-text">会议提醒</text>
                        </view>
                        <switch checked color="#667eea" />
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">💬</text>
                            <text class="menu-text">消息通知</text>
                        </view>
                        <switch checked color="#667eea" />
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">📣</text>
                            <text class="menu-text">系统公告</text>
                        </view>
                        <switch checked color="#667eea" />
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="section-title">隐私设置</view>
                <view class="menu-list">
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">👁️</text>
                            <text class="menu-text">数据隐私</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🔒</text>
                            <text class="menu-text">人脸识别</text>
                        </view>
                        <text class="menu-text text-gray-400 mr-3">未开启</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="section-title">通用设置</view>
                <view class="menu-list">
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🌐</text>
                            <text class="menu-text">语言</text>
                        </view>
                        <view class="flex items-center">
                            <text class="menu-text text-gray-400 mr-3">简体中文</text>
                            <text class="menu-arrow">›</text>
                        </view>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🌙</text>
                            <text class="menu-text">深色模式</text>
                        </view>
                        <switch color="#667eea" />
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">💾</text>
                            <text class="menu-text">清除缓存</text>
                        </view>
                        <text class="menu-text text-gray-400 mr-3">12.5MB</text>
                    </view>
                </view>
            </view>
            
            <view class="card mt-4">
                <view class="section-title">关于</view>
                <view class="menu-list">
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">📖</text>
                            <text class="menu-text">使用帮助</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">📋</text>
                            <text class="menu-text">用户协议</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">🔏</text>
                            <text class="menu-text">隐私政策</text>
                        </view>
                        <text class="menu-arrow">›</text>
                    </view>
                    <view class="menu-item">
                        <view class="flex items-center gap-3">
                            <text class="menu-icon">ℹ️</text>
                            <text class="menu-text">版本信息</text>
                        </view>
                        <text class="menu-text text-gray-400 mr-3">v1.0.0</text>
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

.section-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #999;
    margin-bottom: 24rpx;
}

.menu-list {
    border-top: 2rpx solid #f0f0f0;
}

.menu-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 28rpx 0;
    border-bottom: 2rpx solid #f0f0f0;
    
    &:last-child {
        border-bottom: none;
    }
}

.menu-icon {
    font-size: 40rpx;
}

.menu-text {
    font-size: 30rpx;
    color: #333;
}

.menu-arrow {
    font-size: 32rpx;
    color: #ccc;
}
</style>
