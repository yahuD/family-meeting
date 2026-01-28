/**
 * @file API 服务层
 * @description 提供模拟数据接口，支持后续替换为真实后端 API
 */

import { mockData } from '@/api/mockData.js'
import request from '@/until/request.js'

/**
 * 模拟网络延迟
 * @param {number} ms - 延迟毫秒数
 * @returns {Promise} Promise 对象
 */
const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

/**
 * API 服务对象
 * @description 所有接口返回格式: { code: number, message: string, data: any }
 */
export const api = {
    async login(code) {
        return request({
            url:'/app/login?code='+code,
            method: 'get',
        })
    },
    // ============ 待办事项接口 ============

    /**
     * 获取待办事项列表
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getTodos() {
        return request({
            url: '/app/getTodos',
            method: 'post',
        })
    },

    /**
     * 创建待办事项
     * @param {Object} todoData - 待办事项数据
     * @param {string} todoData.title - 标题
     * @param {string} todoData.assignee - 负责人
     * @param {string} todoData.deadline - 截止时间
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async createTodo(todoData) {
        return request({
            url: '/app/createTodo',
            method: 'post',
            data: todoData
        })
    },

    /**
     * 删除待办事项
     * @param {number} id - 待办事项 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async deleteTodo(id) {
        return request({
            url: '/app/deleteTodo',
            method: 'post',
            data: { id }
        })
    },

    // ============ 会议接口 ============

    /**
     * 获取会议列表
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getMeetings() {
        await delay(300)
        return {
            code: 200,
            message: 'success',
            data: mockData.meetings
        }
    },

    /**
     * 创建会议
     * @param {Object} meetingData - 会议数据
     * @param {string} meetingData.title - 会议标题
     * @param {string} meetingData.date - 会议日期
     * @param {string} meetingData.time - 会议时间
     * @param {string} meetingData.location - 会议地点
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async createMeeting(meetingData) {
        return request({
            url: '/app/createMeeting',
            method: 'post',
            data: meetingData
        })
    },

    // ============ 统计数据接口 ============

    /**
     * 获取统计数据
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async getStatistics() {
        await delay(300)
        return {
            code: 200,
            message: 'success',
            data: mockData.statistics
        }
    },

    /**
     * 获取问候卡片数据
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async getGreetingCard() {
        return request({
            url: '/app/getGreetingCard',
            method: 'post',
        })
    },

    // ============ 会议议程接口 ============

    /**
     * 获取智能推荐议程（基于家庭成员信息）
     * @param {Object} familyInfo - 家庭信息
     * @param {number} familyInfo.childAge - 孩子年龄（可选）
     * @param {Array<string>} familyInfo.interests - 兴趣标签（可选）
     * @param {number} limit - 返回数量限制，默认 3
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getRecommendedTopics(familyInfo = {}, limit = 3) {
        return request({
            url: '/app/getRecommendedTopics',
            method: 'post',
            data: {
                childAge: familyInfo.childAge,
                limit
            }
        })
    },

    // ============ 家庭相关接口 ============

    /**
     * 创建家庭
     * @param {Object} familyData - 家庭数据
     * @param {string} familyData.familyName - 家庭名称
     * @param {string} familyData.sign - 家庭价值观
     * @param {Array} familyData.members - 家庭成员列表
     * @param {number} familyData.selectedMemberIndex - 选中的成员索引
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async createFamily(familyData) {
        return request({
            url: '/app/createFamily',
            method: 'post',
            data: familyData
        })
    },

    /**
     * 获取当前家庭信息
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async getCurrentFamily() {
        return request({
            url: '/app/getCurrentFamily',
            method: 'get'
        })
    },

    /**
     * 更新家庭价值观
     * @param {Object} valuesData - 价值观数据
     * @param {string} valuesData.sign - 新的家庭价值观
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async updateFamilyValues(valuesData) {
        return request({
            url: '/app/updateFamilyValues',
            method: 'post',
            data: valuesData
        })
    }
}