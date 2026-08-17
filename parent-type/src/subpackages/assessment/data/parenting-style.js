/**
 * 育儿风格探索 — 题库与结果卡片数据
 *
 * 理论基础：Baumrind 教养方式框架（要求度 x 回应度），四型自研生活场景题。
 * 合规约束：对外措辞使用"探索/测一测"，不出现量表/测评/诊断/心理等临床词汇；
 *          结果不呈现分数刻度、不做病理化判断。
 * 改题必须升 ASSESSMENT_VERSION（随提交落库，历史数据可追溯）。
 */

export const ASSESSMENT_VERSION = 1

export const ASSESSMENT_TYPE = 'parenting_style'

// 风格代码：authoritative=权威 authoritarian=专制 permissive=放任 uninvolved=忽视 mixed=灵活切换
export const STYLE_LABELS = {
  authoritative: '温暖引路型',
  authoritarian: '规则掌舵型',
  permissive: '自由暖阳型',
  uninvolved: '从容放手型',
  mixed: '灵活切换型'
}

export const questions = [
  {
    id: 1,
    text: '孩子写作业磨蹭，一小时只写了几行，你通常会——',
    options: [
      { key: 'A', text: '定好时间必须完成，写不完就取消今晚的动画片', style: 'authoritarian' },
      { key: 'B', text: '问问他卡在哪儿了，一起定个小目标和休息节奏', style: 'authoritative' },
      { key: 'C', text: '作业是他自己的事，写不完老师自然会提醒他', style: 'uninvolved' },
      { key: 'D', text: '不忍心催，陪在旁边等他慢慢写，写多少算多少', style: 'permissive' }
    ]
  },
  {
    id: 2,
    text: '超市里孩子躺地哭闹，非要买货架上的零食——',
    options: [
      { key: 'A', text: '看他哭得伤心，这次先买，下不为例', style: 'permissive' },
      { key: 'B', text: '继续挑自己的东西，他哭一会儿自然就停了', style: 'uninvolved' },
      { key: 'C', text: '蹲下来说"我知道你特别想要"，但坚持出门前的约定不买', style: 'authoritative' },
      { key: 'D', text: '严肃告诉他：再这样，以后都不带你出来了', style: 'authoritarian' }
    ]
  },
  {
    id: 3,
    text: '家里已有类似玩具，孩子又吵着要买新的——',
    options: [
      { key: 'A', text: '认可他的喜欢，约定用零花钱攒，或列入生日愿望', style: 'authoritative' },
      { key: 'B', text: '价格不夸张的话就买了，孩子开心最重要', style: 'permissive' },
      { key: 'C', text: '明确拒绝：家里那么多玩具，不许再买', style: 'authoritarian' },
      { key: 'D', text: '随口说"下次再说"，然后转移话题', style: 'uninvolved' }
    ]
  },
  {
    id: 4,
    text: '孩子冲你喊"你凭什么管我"——',
    options: [
      { key: 'A', text: '懒得争，随他说去，过一会儿就好了', style: 'uninvolved' },
      { key: 'B', text: '立刻制止：跟大人说话不许用这种态度', style: 'authoritarian' },
      { key: 'C', text: '觉得孩子有点小脾气挺正常，笑笑就过去了', style: 'permissive' },
      { key: 'D', text: '先让自己平静下来，等俩人都冷静了再聊聊他为什么生气', style: 'authoritative' }
    ]
  },
  {
    id: 5,
    text: '约定平板看 30 分钟，到点了他不肯停——',
    options: [
      { key: 'A', text: '看他正投入，多看一会儿也没关系', style: 'permissive' },
      { key: 'B', text: '提前 5 分钟预告，到点温和但坚定地收走，接住他的失落', style: 'authoritative' },
      { key: 'C', text: '平时没太留意他看多久，想起来才说一句', style: 'uninvolved' },
      { key: 'D', text: '直接没收，宣布这一周都不许再碰', style: 'authoritarian' }
    ]
  },
  {
    id: 6,
    text: '孩子考试成绩不理想拿回卷子——',
    options: [
      { key: 'A', text: '加练习、减少玩的时间，下次必须提上来', style: 'authoritarian' },
      { key: 'B', text: '分数而已，没细看，签个字就过了', style: 'uninvolved' },
      { key: 'C', text: '安慰他"没关系，开心最重要"，之后不再提', style: 'permissive' },
      { key: 'D', text: '一起看看错在哪儿，聊聊他的难处，商量改进办法', style: 'authoritative' }
    ]
  },
  {
    id: 7,
    text: '兴趣班学了半年，孩子说不想学了——',
    options: [
      { key: 'A', text: '不想去就不去吧，正好省得接送', style: 'uninvolved' },
      { key: 'B', text: '尊重孩子的感受，不喜欢就马上停掉', style: 'permissive' },
      { key: 'C', text: '先听听原因，约定再坚持一个阶段或调整方式后再决定', style: 'authoritative' },
      { key: 'D', text: '交了钱就必须学完，做事不能半途而废', style: 'authoritarian' }
    ]
  },
  {
    id: 8,
    text: '孩子被小朋友抢了玩具，动手推了对方——',
    options: [
      { key: 'A', text: '先听他讲经过、共情委屈，再一起想"除了动手还能怎么办"', style: 'authoritative' },
      { key: 'B', text: '不管谁先错，动手就是不对，先道歉再回家反省', style: 'authoritarian' },
      { key: 'C', text: '小孩子打打闹闹，让他们自己解决', style: 'uninvolved' },
      { key: 'D', text: '先护着自家孩子：肯定是别人先惹你的吧', style: 'permissive' }
    ]
  },
  {
    id: 9,
    text: '孩子挑食，好几样菜碰都不碰——',
    options: [
      { key: 'A', text: '不爱吃就换他爱吃的做，别饿着就行', style: 'permissive' },
      { key: 'B', text: '碗里的必须吃完，不吃完不许下桌', style: 'authoritarian' },
      { key: 'C', text: '约定"每样尝一口"，平时带他一起买菜做饭', style: 'authoritative' },
      { key: 'D', text: '大人吃大人的，他爱吃啥吃啥吧', style: 'uninvolved' }
    ]
  },
  {
    id: 10,
    text: '到了睡觉时间，孩子还精神十足不肯睡——',
    options: [
      { key: 'A', text: '忙自己的去，他困了自然会睡', style: 'uninvolved' },
      { key: 'B', text: '走固定的睡前流程：洗漱、讲故事、关灯，提前预告', style: 'authoritative' },
      { key: 'C', text: '陪他玩到他自己愿意睡为止', style: 'permissive' },
      { key: 'D', text: '到点就关灯，再吵就批评', style: 'authoritarian' }
    ]
  },
  {
    id: 11,
    text: '发现孩子说"作业写完了"，其实没写——',
    options: [
      { key: 'A', text: '严肃批评并处罚，让他记住撒谎的教训', style: 'authoritarian' },
      { key: 'B', text: '小孩子都会撒点小谎，提一句就算了', style: 'permissive' },
      { key: 'C', text: '没太在意，反正最后有老师管', style: 'uninvolved' },
      { key: 'D', text: '先想想他为什么不敢说真话，告诉他"说实话不会被骂得更重"', style: 'authoritative' }
    ]
  },
  {
    id: 12,
    text: '孩子想独自尝试新事物（自己上学 / 用刀切水果）——',
    options: [
      { key: 'A', text: '一起评估风险，先陪练几次，再逐步放手', style: 'authoritative' },
      { key: 'B', text: '没怎么想过这问题，他想做就做吧', style: 'uninvolved' },
      { key: 'C', text: '太危险了，等你再大一点儿再说', style: 'authoritarian' },
      { key: 'D', text: '想试就让他试，磕碰点没关系', style: 'permissive' }
    ]
  }
]

export const styleCards = {
  authoritative: {
    emoji: '🤝',
    label: '温暖引路型',
    tagline: '有规则也有拥抱，孩子心里特有底气',
    description: '你既在乎孩子的感受，也在乎他的成长方向。定规矩前会解释原因，孩子闹情绪时你先接住再引导。这种"温和而坚定"的方式，往往能养出既独立又愿意跟你说心里话的孩子。',
    tips: [
      '偶尔把决定权交给孩子："这件事你想怎么安排？"',
      '用"我看到你……"描述式肯定，代替笼统的"真棒"',
      '留意别让"引导"变成"每件事都要谈"，允许留白'
    ],
    figure: {
      name: '苏轼',
      title: '东坡型 · 豁达引路人',
      image: 'https://fm.demo-dev.cn/static/parent-type/figure-1.jpg',
      traits: ['超强共情力', '情绪稳定', '温和而坚定'],
      reminder: '苏轼也有疲惫时，别忘了给自己留一壶清茶',
      tagline: '豁达与智慧的引路人'
    }
  },
  authoritarian: {
    emoji: '⚓',
    label: '规则掌舵型',
    tagline: '爱得深、盼得切，希望孩子少走弯路',
    description: '你是那种把责任扛在肩上的家长——规矩清晰、执行到位，孩子的习惯和边界感常常让别人羡慕。只是有时候，孩子心里的"为什么"还没来得及被听见。',
    tips: [
      '下指令前先共情一句："我知道你还想玩，同时……"',
      '用"我信息"表达："你没写作业，我有点着急"，代替指责',
      '每天给孩子一次有限选择："先洗澡还是先读绘本？"'
    ],
    figure: {
      name: '诸葛亮',
      title: '诸葛型 · 秩序守护者',
      image: 'https://fm.demo-dev.cn/static/parent-type/figure-2.jpg',
      traits: ['框架建立者', '远见卓识', '极度靠谱'],
      reminder: '羽扇纶巾的你，偶尔也可以允许生活有一点小乱套',
      tagline: '规矩与秩序的守护者'
    }
  },
  permissive: {
    emoji: '☀️',
    label: '自由暖阳型',
    tagline: '满满的爱与自由，孩子如沐春风',
    description: '你家的氛围松弛又温暖，孩子敢表达、敢尝试，亲子之间几乎无话不谈。这份珍贵的安全感，如果再配上几条稳稳的边界，孩子会飞得更稳。',
    tips: [
      '挑 2-3 条最重要的底线（如作息、屏幕），温和而坚定地守住',
      '心软想让步时，改成提前约定："出门前说好，今天只买一样"',
      '用启发式提问代替代劳："你觉得可以怎么解决？"'
    ],
    figure: {
      name: '李白',
      title: '太白型 · 自由陪伴者',
      image: 'https://fm.demo-dev.cn/static/parent-type/figure-3.jpg',
      traits: ['灵感激发者', '无条件接纳', '保护想象力'],
      reminder: '诗仙也需要脚踏实地，边界不是束缚而是安全绳',
      tagline: '自由与灵动的天生玩伴'
    }
  },
  uninvolved: {
    emoji: '🍃',
    label: '从容放手型',
    tagline: '给孩子空间，相信成长自有节奏',
    description: '你不焦虑、不包办，孩子有大把自主空间，动手能力常常超出同龄人。忙碌的生活里，孩子其实很期待多一点"只属于我们俩"的时刻——一点小投入就有大回响。',
    tips: [
      '每天 10 分钟"专属时间"：放下手机，孩子说了算',
      '睡前聊一个问题："今天有什么好玩的事？"',
      '孩子分享时先回应感受："听起来你当时挺开心的"'
    ],
    figure: {
      name: '王阳明',
      title: '阳明型 · 觉察放手者',
      image: 'https://fm.demo-dev.cn/static/parent-type/figure-4.jpg',
      traits: ['边界清晰', '允许试错', '情绪不内耗'],
      reminder: '静观其变固然高级，但孩子有时也需要你更热烈的拥抱',
      tagline: '觉察与放手的智慧家'
    }
  },
  mixed: {
    emoji: '🎨',
    label: '灵活切换型',
    tagline: '看情况出招，你的育儿工具箱很丰富',
    description: '你不迷信任何一种方式，会根据孩子状态灵活调整——严肃时能立规矩，柔软时能给拥抱。可以和 AI 聊聊具体场景，找到最适合你家的那个"配比"。',
    tips: [
      '记录下最见效的几次沟通，找到你家的"高光配方"',
      '和 AI 聊聊具体场景，让建议更贴合你的切换节奏'
    ],
    figure: {
      name: '鲁班',
      title: '鲁班型 · 巧手应变者',
      image: 'https://fm.demo-dev.cn/static/parent-type/figure-5.jpg',
      traits: ['因材施教', '灵活适应', '工具丰富'],
      reminder: '巧匠也需记得，有时候放下工具，只是陪在身边',
      tagline: '灵活应变的育儿巧匠'
    }
  }
}

/** 获取风格对应的人物称号（用于分享卡片等高光场景） */
export function getFigureTitle(style) {
  const card = styleCards[style]
  return card && card.figure ? card.figure.title : '灵活切换型'
}

/** 获取风格对应的人物名 */
export function getFigureName(style) {
  const card = styleCards[style]
  return card && card.figure ? card.figure.name : ''
}

export const DISCLAIMER = '以上内容基于你对日常场景的自我观察，仅供参考和交流，不构成任何专业评估或建议。'

export const CTA_TEXT = '想知道这种风格用在你家孩子身上是什么样？和 AI 育儿伙伴聊聊你最近遇到的具体场景吧'
