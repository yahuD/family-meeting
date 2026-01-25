<template>
    <view class="login-page">
        <view class="logo-container">
            <view class="logo">
                <text class="logo-icon">🏠</text>
            </view>
            <text class="app-name">家庭会议</text>
            <text class="app-slogan">连接每一个温暖的家</text>
        </view>

        <view class="form-container">
            <view class="input-group">
                <text class="input-icon">📱</text>
                <input 
                    class="input-field" 
                    type="text"
                    placeholder="请输入手机号" 
                    :value="phone"
                    @input="onPhoneInput"
                />
            </view>
            
            <view class="input-group">
                <text class="input-icon">🔒</text>
                <input 
                    class="input-field" 
                    type="password" 
                    placeholder="请输入密码" 
                    :value="password"
                    @input="onPasswordInput"
                />
            </view>

            <view class="forgot-password">
                <text>忘记密码?</text>
            </view>

            <button class="btn-login" @click="handleLogin">
                <text class="btn-text">登录</text>
            </button>

            <view class="register-link">
                <text class="register-text">还没有账号?</text>
                <text class="register-btn">立即注册</text>
            </view>
        </view>

        <view class="decoration decoration-1"></view>
        <view class="decoration decoration-2"></view>
    </view>
</template>

<script setup>
import { ref } from 'vue'

const phone = ref('')
const password = ref('')

const onPhoneInput = (e) => {
    phone.value = e.detail.value
}

const onPasswordInput = (e) => {
    password.value = e.detail.value
}

const handleLogin = () => {
    if (!phone.value || !password.value) {
        uni.showToast({ title: '请填写完整信息', icon: 'none' })
        return
    }
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
        uni.switchTab({ url: '/pages/index/index' })
    }, 1000)
}
</script>

<style lang="scss" scoped>
.login-page {
    min-height: 100vh;
    background: linear-gradient(180deg, #667eea 0%, #764ba2 50%, #8B5CF6 100%);
    padding: 0 48rpx;
    display: flex;
    flex-direction: column;
    position: relative;
    overflow: hidden;
}

.logo-container {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-top: 120rpx;
    margin-bottom: 80rpx;
}

.logo {
    width: 160rpx;
    height: 160rpx;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 40rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 32rpx;
    backdrop-filter: blur(10px);
    border: 2rpx solid rgba(255, 255, 255, 0.3);
}

.logo-icon {
    font-size: 80rpx;
}

.app-name {
    font-size: 56rpx;
    font-weight: 700;
    color: #fff;
    margin-bottom: 16rpx;
    text-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.app-slogan {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.8);
}

.form-container {
    background: #fff;
    border-radius: 48rpx 48rpx 0 0;
    padding: 64rpx 48rpx;
    padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
    flex: 1;
    display: flex;
    flex-direction: column;
}

.input-group {
    display: flex;
    align-items: center;
    background: #f5f5f5;
    border-radius: 24rpx;
    padding: 0 32rpx;
    margin-bottom: 24rpx;
    height: 96rpx;
}

.input-icon {
    font-size: 32rpx;
    margin-right: 16rpx;
}

.input-field {
    flex: 1;
    font-size: 30rpx;
    color: #333;
    padding: 0;
    margin: 0;
    height: 100%;
    line-height: 1.5;
    box-sizing: border-box;
}

.placeholder {
    color: #999;
}

.forgot-password {
    align-self: flex-end;
    margin-bottom: 48rpx;
}

.forgot-password text {
    font-size: 26rpx;
    color: #667eea;
}

.btn-login {
    width: 100%;
    height: 96rpx;
    border-radius: 48rpx;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    border: none;
    box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
}

.btn-text {
    color: #fff;
    font-size: 32rpx;
    font-weight: 600;
}

.register-link {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 48rpx;
}

.register-text {
    font-size: 26rpx;
    color: #999;
}

.register-btn {
    font-size: 26rpx;
    color: #667eea;
    font-weight: 600;
    margin-left: 8rpx;
}

.decoration {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
}

.decoration-1 {
    width: 300rpx;
    height: 300rpx;
    top: -100rpx;
    right: -100rpx;
}

.decoration-2 {
    width: 200rpx;
    height: 200rpx;
    bottom: 500rpx;
    left: -80rpx;
}
</style>
