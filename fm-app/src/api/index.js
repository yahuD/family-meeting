/**
 * @file API 服务层
 * @description 提供模拟数据接口，支持后续替换为真实后端 API
 */

// 模拟数据存储
const mockData = {
    todos: [
        {
            id: 1,
            title: '购买下周会议零食',
            assignee: '小明',
            deadline: '截止明天',
            status: 'pending',
            emoji: '🛒',
            emojiBg: 'bg-red-100',
            emojiColor: 'text-red-500'
        },
        {
            id: 2,
            title: '准备会议主题资料',
            assignee: '爸爸',
            deadline: '截止周五',
            status: 'pending',
            emoji: '📝',
            emojiBg: 'bg-blue-100',
            emojiColor: 'text-blue-500'
        },
        {
            id: 3,
            title: '确认参会人员',
            assignee: '妈妈',
            deadline: '已完成',
            status: 'completed',
            emoji: '✅',
            emojiBg: 'bg-green-100',
            emojiColor: 'text-green-500'
        }
    ],
    meetings: [
        {
            id: 1,
            title: '周末家庭会议',
            date: '2024-01-20',
            time: '14:00',
            location: '客厅',
            status: 'completed',
            duration: '1小时30分钟',
            summary: '讨论了春节期间的家庭活动安排'
        },
        {
            id: 2,
            title: '春节活动策划',
            date: '2024-01-27',
            time: '15:00',
            location: '客厅',
            status: 'upcoming',
            duration: null,
            summary: null
        },
        {
            id: 3,
            title: '月度总结会议',
            date: '2024-01-15',
            time: '10:00',
            location: '餐厅',
            status: 'completed',
            duration: '2小时',
            summary: '总结了12月份的家庭开支情况'
        }
    ],
    familyMembers: [
        {
            id: 1,
            name: '爸爸',
            role: '户主',
            avatar: null,
            color: 'bg-blue-500'
        },
        {
            id: 2,
            name: '妈妈',
            role: '成员',
            avatar: null,
            color: 'bg-pink-500'
        },
        {
            id: 3,
            name: '小明',
            role: '成员',
            avatar: null,
            color: 'bg-green-500'
        },
        {
            id: 4,
            name: '小红',
            role: '成员',
            avatar: null,
            color: 'bg-yellow-500'
        }
    ],
    statistics: {
        totalMeetings: 12,
        completedTasks: 28,
        pendingTasks: 5,
        familyMembers: 4,
        thisMonthMeetings: 3,
        avgMeetingDuration: '1小时15分钟'
    },
    themes: [
        { id: 1, name: '儿童教育', icon: '📚', color: 'bg-blue-100 text-blue-600' },
        { id: 2, name: '理财规划', icon: '💰', color: 'bg-green-100 text-green-600' },
        { id: 3, name: '健康管理', icon: '💪', color: 'bg-orange-100 text-orange-600' },
        { id: 4, name: '旅行计划', icon: '✈️', color: 'bg-cyan-100 text-cyan-600' },
        { id: 5, name: '节日庆祝', icon: '🎉', color: 'bg-purple-100 text-purple-600' },
        { id: 6, name: '家居改善', icon: '🏠', color: 'bg-yellow-100 text-yellow-600' },
        { id: 7, name: '饮食营养', icon: '🥗', color: 'bg-emerald-100 text-emerald-600' },
        { id: 8, name: '运动计划', icon: '⚽', color: 'bg-rose-100 text-rose-600' }
    ]
}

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
    }
}

export default api
