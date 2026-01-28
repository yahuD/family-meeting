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
        await delay(300)
        return {
            code: 200,
            message: 'success',
            data: mockData.todos
        }
    },

    /**
     * 获取待办事项详情
     * @param {number} id - 待办事项 ID
     * @returns {Promise<{code: number, message: string, data: Object|null}>}
     */
    async getTodoDetail(id) {
        await delay(200)
        const todo = mockData.todos.find(t => t.id === id)
        return {
            code: 200,
            message: 'success',
            data: todo || null
        }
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
        await delay(300)
        const newTodo = {
            id: Date.now(),
            ...todoData,
            status: 'pending'
        }
        mockData.todos.push(newTodo)
        return {
            code: 200,
            message: 'success',
            data: newTodo
        }
    },

    /**
     * 更新待办事项
     * @param {number} id - 待办事项 ID
     * @param {Object} updates - 更新数据
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async updateTodo(id, updates) {
        await delay(300)
        const index = mockData.todos.findIndex(t => t.id === id)
        if (index !== -1) {
            mockData.todos[index] = { ...mockData.todos[index], ...updates }
            return {
                code: 200,
                message: 'success',
                data: mockData.todos[index]
            }
        }
        return {
            code: 404,
            message: 'todo not found',
            data: null
        }
    },

    /**
     * 删除待办事项
     * @param {number} id - 待办事项 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async deleteTodo(id) {
        await delay(300)
        const index = mockData.todos.findIndex(t => t.id === id)
        if (index !== -1) {
            mockData.todos.splice(index, 1)
            return {
                code: 200,
                message: 'success',
                data: { id }
            }
        }
        return {
            code: 404,
            message: 'todo not found',
            data: null
        }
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
     * 获取会议详情
     * @param {number} id - 会议 ID
     * @returns {Promise<{code: number, message: string, data: Object|null}>}
     */
    async getMeetingDetail(id) {
        await delay(200)
        const meeting = mockData.meetings.find(m => m.id === id)
        return {
            code: 200,
            message: 'success',
            data: meeting || null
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
        await delay(300)
        const newMeeting = {
            id: Date.now(),
            ...meetingData,
            status: 'upcoming',
            summary: null
        }
        mockData.meetings.push(newMeeting)
        return {
            code: 200,
            message: 'success',
            data: newMeeting
        }
    },

    /**
     * 更新会议
     * @param {number} id - 会议 ID
     * @param {Object} updates - 更新数据
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async updateMeeting(id, updates) {
        await delay(300)
        const index = mockData.meetings.findIndex(m => m.id === id)
        if (index !== -1) {
            mockData.meetings[index] = { ...mockData.meetings[index], ...updates }
            return {
                code: 200,
                message: 'success',
                data: mockData.meetings[index]
            }
        }
        return {
            code: 404,
            message: 'meeting not found',
            data: null
        }
    },

    // ============ 家庭成员接口 ============

    /**
     * 获取家庭成员列表
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getFamilyMembers() {
        await delay(300)
        return {
            code: 200,
            message: 'success',
            data: mockData.familyMembers
        }
    },

    /**
     * 添加家庭成员
     * @param {Object} memberData - 成员数据
     * @param {string} memberData.name - 姓名
     * @param {string} memberData.role - 角色
     * @param {string} memberData.color - 头像背景色
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async addFamilyMember(memberData) {
        await delay(300)
        const newMember = {
            id: Date.now(),
            ...memberData,
            avatar: null
        }
        mockData.familyMembers.push(newMember)
        return {
            code: 200,
            message: 'success',
            data: newMember
        }
    },

    /**
     * 删除家庭成员
     * @param {number} id - 成员 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async deleteFamilyMember(id) {
        await delay(300)
        const index = mockData.familyMembers.findIndex(m => m.id === id)
        if (index !== -1) {
            mockData.familyMembers.splice(index, 1)
            return {
                code: 200,
                message: 'success',
                data: { id }
            }
        }
        return {
            code: 404,
            message: 'member not found',
            data: null
        }
    },

    /**
     * 获取家庭成员详情
     * @param {number} id - 成员 ID
     * @returns {Promise<{code: number, message: string, data: Object|null}>}
     */
    async getFamilyMemberDetail(id) {
        await delay(200)
        const member = mockData.familyMembers.find(m => m.id === id)
        return {
            code: 200,
            message: 'success',
            data: member || null
        }
    },

    /**
     * 更新家庭成员信息
     * @param {number} id - 成员 ID
     * @param {Object} updates - 更新数据
     * @param {string} updates.name - 姓名（可选）
     * @param {string} updates.role - 角色（可选）
     * @param {string} updates.birthday - 生日（可选）
     * @param {Array} updates.interests - 兴趣爱好列表（可选）
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async updateFamilyMember(id, updates) {
        await delay(300)
        const index = mockData.familyMembers.findIndex(m => m.id === id)
        if (index !== -1) {
            mockData.familyMembers[index] = { ...mockData.familyMembers[index], ...updates }
            return {
                code: 200,
                message: 'success',
                data: mockData.familyMembers[index]
            }
        }
        return {
            code: 404,
            message: 'member not found',
            data: null
        }
    },

    /**
     * 添加成员兴趣爱好
     * @param {number} memberId - 成员 ID
     * @param {Object} interest - 兴趣爱好数据
     * @param {string} interest.name - 兴趣名称
     * @param {string} interest.icon - 兴趣图标
     * @param {string} interest.color - 样式颜色
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async addMemberInterest(memberId, interest) {
        await delay(200)
        const member = mockData.familyMembers.find(m => m.id === memberId)
        if (member) {
            if (!member.interests) {
                member.interests = []
            }
            const newInterest = {
                id: Date.now(),
                ...interest
            }
            member.interests.push(newInterest)
            return {
                code: 200,
                message: 'success',
                data: newInterest
            }
        }
        return {
            code: 404,
            message: 'member not found',
            data: null
        }
    },

    /**
     * 删除成员兴趣爱好
     * @param {number} memberId - 成员 ID
     * @param {number} interestId - 兴趣爱好 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async removeMemberInterest(memberId, interestId) {
        await delay(200)
        const member = mockData.familyMembers.find(m => m.id === memberId)
        if (member && member.interests) {
            const index = member.interests.findIndex(i => i.id === interestId)
            if (index !== -1) {
                member.interests.splice(index, 1)
                return {
                    code: 200,
                    message: 'success',
                    data: { interestId }
                }
            }
        }
        return {
            code: 404,
            message: 'interest not found',
            data: null
        }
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

    // ============ 主题接口 ============

    /**
     * 获取会议主题列表
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getThemes() {
        await delay(200)
        return {
            code: 200,
            message: 'success',
            data: mockData.themes
        }
    },

    // ============ 会议议程接口 ============

    /**
     * 获取会议议程推荐列表
     * @param {Object} options - 查询选项
     * @param {string} options.category - 按分类筛选（可选）
     * @param {boolean} options.hotOnly - 仅获取热门议题（可选）
     * @param {number} options.limit - 返回数量限制（可选）
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getMeetingTopics(options = {}) {
        await delay(300)
        let topics = [...mockData.meetingTopics]
        
        if (options.category) {
            topics = topics.filter(t => t.category === options.category)
        }
        
        if (options.hotOnly) {
            topics = topics.filter(t => t.isHot)
        }
        
        if (options.limit && options.limit > 0) {
            topics = topics.slice(0, options.limit)
        }
        
        return {
            code: 200,
            message: 'success',
            data: topics
        }
    },

    /**
     * 获取议程详情
     * @param {number} id - 议程 ID
     * @returns {Promise<{code: number, message: string, data: Object|null}>}
     */
    async getTopicDetail(id) {
        await delay(200)
        const topic = mockData.meetingTopics.find(t => t.id === id)
        return {
            code: 200,
            message: 'success',
            data: topic || null
        }
    },

    /**
     * 获取热门议程列表
     * @param {number} limit - 返回数量限制，默认 5
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getHotTopics(limit = 5) {
        await delay(250)
        const hotTopics = mockData.meetingTopics
            .filter(t => t.isHot)
            .sort((a, b) => b.likeCount - a.likeCount)
            .slice(0, limit)
        
        return {
            code: 200,
            message: 'success',
            data: hotTopics
        }
    },

    /**
     * 获取智能推荐议程（基于家庭成员信息）
     * @param {Object} familyInfo - 家庭信息
     * @param {number} familyInfo.childAge - 孩子年龄（可选）
     * @param {Array<string>} familyInfo.interests - 兴趣标签（可选）
     * @param {number} limit - 返回数量限制，默认 3
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async getRecommendedTopics(familyInfo = {}, limit = 3) {
        await delay(350)
        let recommended = [...mockData.meetingTopics]
        
        if (familyInfo.childAge) {
            const age = familyInfo.childAge
            if (age <= 6) {
                recommended = recommended.filter(t => 
                    ['儿童教育', '健康管理', '家居改善'].includes(t.category)
                )
            } else if (age <= 12) {
                recommended = recommended.filter(t => 
                    ['儿童教育', '理财规划', '健康管理'].includes(t.category)
                )
            } else {
                recommended = recommended.filter(t => 
                    ['理财规划', '健康管理', '旅行计划'].includes(t.category)
                )
            }
        }
        
        recommended = recommended
            .sort((a, b) => b.likeCount - a.likeCount)
            .slice(0, limit)
        
        return {
            code: 200,
            message: 'success',
            data: recommended
        }
    },

    /**
     * 点赞议程
     * @param {number} id - 议程 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async likeTopic(id) {
        await delay(200)
        const topic = mockData.meetingTopics.find(t => t.id === id)
        if (topic) {
            topic.likeCount += 1
            return {
                code: 200,
                message: 'success',
                data: { id, likeCount: topic.likeCount }
            }
        }
        return {
            code: 404,
            message: 'Topic not found',
            data: null
        }
    },

    /**
     * 使用议程（记录使用次数）
     * @param {number} id - 议程 ID
     * @returns {Promise<{code: number, message: string, data: Object}>}
     */
    async useTopic(id) {
        await delay(200)
        const topic = mockData.meetingTopics.find(t => t.id === id)
        if (topic) {
            topic.usageCount += 1
            return {
                code: 200,
                message: 'success',
                data: { id, usageCount: topic.usageCount }
            }
        }
        return {
            code: 404,
            message: 'Topic not found',
            data: null
        }
    },

    /**
     * 搜索议程
     * @param {string} keyword - 搜索关键词
     * @returns {Promise<{code: number, message: string, data: Array}>}
     */
    async searchTopics(keyword) {
        await delay(300)
        if (!keyword || keyword.trim() === '') {
            return {
                code: 200,
                message: 'success',
                data: []
            }
        }
        
        const lowerKeyword = keyword.toLowerCase()
        const results = mockData.meetingTopics.filter(t => 
            t.title.toLowerCase().includes(lowerKeyword) ||
            t.description.toLowerCase().includes(lowerKeyword) ||
            t.tags.some(tag => tag.toLowerCase().includes(lowerKeyword)) ||
            t.category.toLowerCase().includes(lowerKeyword)
        )
        
        return {
            code: 200,
            message: 'success',
            data: results
        }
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

export default api
