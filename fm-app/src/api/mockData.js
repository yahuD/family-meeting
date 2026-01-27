// 模拟数据存储
export const mockData = {
    greetingCard: {
        greeting: '晚上好',
        familyName: '张明一家 👨‍👩‍👧',
        nextMeeting: '本周六 20:00',
        meetingCount: '第12次'
    },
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
            name: '张爸爸',
            role: '爸爸',
            avatar: null,
            color: '#8b5cf6',
            avatarText: '爸',
            birthday: '1985-05',
            zodiac: '狮子座',
            age: null,
            isChild: false,
            interests: [
                { id: 1, name: '户外运动', icon: '🏃', color: 'bg-purple-100 text-purple-600' },
                { id: 2, name: '阅读', icon: '📖', color: 'bg-blue-100 text-blue-600' }
            ],
            meetingsHosted: 8,
            decisionsCreated: 23,
            joinCount: 45
        },
        {
            id: 2,
            name: '李妈妈',
            role: '妈妈',
            avatar: null,
            color: '#10b981',
            avatarText: '妈',
            birthday: '1987-08',
            zodiac: '处女座',
            age: null,
            isChild: false,
            interests: [
                { id: 1, name: '烘焙', icon: '🎂', color: 'bg-pink-100 text-pink-600' },
                { id: 2, name: '旅行', icon: '✈️', color: 'bg-yellow-100 text-yellow-600' }
            ],
            meetingsHosted: 4,
            decisionsCreated: 18,
            joinCount: 52
        },
        {
            id: 3,
            name: '张小明',
            role: '儿子',
            avatar: null,
            color: '#3b82f6',
            avatarText: '明',
            birthday: '2015-03',
            zodiac: '双鱼座',
            age: 10,
            isChild: true,
            grade: '小学四年级',
            interests: [
                { id: 1, name: '篮球', icon: '🏀', color: 'bg-red-100 text-red-600' },
                { id: 2, name: '科学实验', icon: '🔬', color: 'bg-green-100 text-green-600' }
            ],
            meetingsHosted: 0,
            decisionsCreated: 4,
            joinCount: 38
        },
        {
            id: 4,
            name: '张小宝',
            role: '女儿',
            avatar: null,
            color: '#f59e0b',
            avatarText: '宝',
            birthday: '2020-07',
            zodiac: '巨蟹座',
            age: 5,
            isChild: true,
            grade: '幼儿园大班',
            interests: [
                { id: 1, name: '绘画', icon: '🎨', color: 'bg-blue-100 text-blue-600' },
                { id: 2, name: '积木', icon: '🧱', color: 'bg-orange-100 text-orange-600' }
            ],
            meetingsHosted: 0,
            decisionsCreated: 0,
            joinCount: 28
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
    ],
    meetingTopics: [
        {
            id: 1,
            title: '电子产品使用时间',
            icon: '📱',
            category: '儿童教育',
            description: '讨论每天使用手机、平板电脑的时长限制',
            isHot: true,
            likeCount: 128,
            usageCount: 89,
            tags: ['热门', '屏幕时间', '规则']
        },
        {
            id: 2,
            title: '零花钱管理',
            icon: '💰',
            category: '理财规划',
            description: '制定每月的零花钱金额和使用规则',
            isHot: false,
            likeCount: 95,
            usageCount: 67,
            tags: ['零花钱', '财务管理']
        },
        {
            id: 3,
            title: '周末户外活动',
            icon: '🎉',
            category: '健康管理',
            description: '规划本周末的家庭户外活动和运动计划',
            isHot: true,
            likeCount: 156,
            usageCount: 112,
            tags: ['户外', '运动', '周末']
        },
        {
            id: 4,
            title: '学习习惯养成',
            icon: '📚',
            category: '儿童教育',
            description: '讨论如何培养良好的学习习惯和时间管理',
            isHot: true,
            likeCount: 203,
            usageCount: 145,
            tags: ['学习', '习惯', '时间管理']
        },
        {
            id: 5,
            title: '家务分工合作',
            icon: '🧹',
            category: '家居改善',
            description: '分配日常家务，培养孩子的责任意识',
            isHot: false,
            likeCount: 87,
            usageCount: 54,
            tags: ['家务', '分工', '责任']
        },
        {
            id: 6,
            title: '家庭旅行计划',
            icon: '✈️',
            category: '旅行计划',
            description: '策划寒暑假家庭旅行目的地和行程安排',
            isHot: true,
            likeCount: 234,
            usageCount: 178,
            tags: ['旅行', '假期', '计划']
        },
        {
            id: 7,
            title: '饮食健康规划',
            icon: '🥗',
            category: '饮食营养',
            description: '讨论家庭饮食结构，减少零食摄入',
            isHot: false,
            likeCount: 67,
            usageCount: 43,
            tags: ['饮食', '健康', '营养']
        },
        {
            id: 8,
            title: '睡前阅读习惯',
            icon: '📖',
            category: '儿童教育',
            description: '建立每晚睡前亲子阅读的时间和习惯',
            isHot: false,
            likeCount: 112,
            usageCount: 78,
            tags: ['阅读', '睡前', '亲子']
        },
        {
            id: 9,
            title: '电子产品使用时间',
            icon: '📱',
            category: '儿童教育',
            description: '讨论每天使用手机、平板电脑的时长限制',
            isHot: true,
            likeCount: 189,
            usageCount: 134,
            tags: ['屏幕时间', '规则']
        },
        {
            id: 10,
            title: ' bedtime 规则调整',
            icon: '🌙',
            category: '健康管理',
            description: '调整就寝时间，保证充足睡眠',
            isHot: false,
            likeCount: 76,
            usageCount: 52,
            tags: ['睡眠', '作息', '健康']
        },
        {
            id: 11,
            title: '节日活动安排',
            icon: '🎄',
            category: '节日庆祝',
            description: '策划即将到来的节日家庭活动和礼物准备',
            isHot: true,
            likeCount: 167,
            usageCount: 123,
            tags: ['节日', '活动', '礼物']
        },
        {
            id: 12,
            title: '压岁钱规划',
            icon: '🧧',
            category: '理财规划',
            description: '讨论孩子压岁钱的存储和使用计划',
            isHot: true,
            likeCount: 245,
            usageCount: 189,
            tags: ['压岁钱', '储蓄', '理财']
        }
    ],
    topicLikes: {}
}