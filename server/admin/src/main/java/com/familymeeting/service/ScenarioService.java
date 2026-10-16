package com.familymeeting.service;

import com.familymeeting.web.config.AiConfig;
import com.familymeeting.web.domain.FmScenarioRecord;
import com.familymeeting.web.domain.FmStrategyCollection;
import com.familymeeting.web.mapper.FmScenarioRecordMapper;
import com.familymeeting.web.domain.FmStyleDiary;
import com.familymeeting.web.mapper.FmStyleDiaryMapper;
import com.familymeeting.web.mapper.FmStrategyCollectionMapper;
import com.familymeeting.system.service.ISysConfigService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import com.familymeeting.common.constant.CacheConstants;
import com.familymeeting.common.core.redis.RedisCache;

/**
 * 场景训练服务 — 父母型格核心服务
 *
 * 职责：
 * 1. 每日场景选取（基于用户风格盲区 + 年龄段）
 * 2. 用户选择提交与 AI 反馈生成
 * 3. 策略收藏管理
 * 4. 风格日记周报
 *
 * @author familymeeting
 */
@Service
@Transactional
public class ScenarioService {

    private static final Logger log = LoggerFactory.getLogger(ScenarioService.class);

    // === 预设场景库：24 条（3-6岁 × 6类别 × 2条 + 7-9岁 × 6类别 × 2条） ===

    private static final List<Map<String, Object>> SCENARIOS = List.of(
        // ── 3-6岁 emotion ──
        Map.of("id", "emotion_3_6_01", "title", "孩子生气摔玩具", "category", "emotion", "ageBucket", "3-6",
            "description", "晚饭前，3岁的宝宝因为积木倒了而大发雷霆，抓起积木往地上摔，大声尖叫。你刚下班回来，正准备做饭。",
            "options", List.of(
                Map.of("label", "A", "text", "蹲下来抱住他，轻声说\"我知道你很生气，积木倒了让你很难过对吗？\""),
                Map.of("label", "B", "text", "严肃地说\"不许摔东西！\"然后把积木收到高处不让他玩了"),
                Map.of("label", "C", "text", "不理他，让他自己冷静下来，你继续去做饭")
            )),
        Map.of("id", "emotion_3_6_02", "title", "睡前哭闹大战", "category", "emotion", "ageBucket", "3-6",
            "description", "每天晚上关灯后，4岁的孩子就开始哭闹\"我不要睡觉！我要看动画片！\"，已经持续了一周，你身心俱疲。",
            "options", List.of(
                Map.of("label", "A", "text", "提前半小时开始睡前仪式：洗澡→读绘本→关灯，温和而坚定地执行"),
                Map.of("label", "B", "text", "妥协让他再看10分钟动画片，希望他看完就乖乖睡觉"),
                Map.of("label", "C", "text", "关上门让他哭，觉得哭累了自然就睡着了")
            )),

        // ── 3-6岁 rule ──
        Map.of("id", "rule_3_6_01", "title", "超市糖果争夺战", "category", "rule", "ageBucket", "3-6",
            "description", "带5岁孩子逛超市，他在糖果区赖着不走，非要买那个超大彩虹棒棒糖。你说了\"不\"，他便躺在地上打滚。",
            "options", List.of(
                Map.of("label", "A", "text", "蹲下来平静地说\"我知道你很想要，但我们今天不买糖。你可以帮我选一个水果，然后去看金鱼。\""),
                Map.of("label", "B", "text", "觉得太难堪，直接抱起孩子离开超市，回家再说"),
                Map.of("label", "C", "text", "妥协买一个小一点的糖，条件是\"下不为例\"")
            )),
        Map.of("id", "rule_3_6_02", "title", "饭前零食大战", "category", "rule", "ageBucket", "3-6",
            "description", "奶奶偷偷给3岁孙子吃了饼干，你定的规矩是\"饭前不吃零食\"。孩子尝到甜头后每顿饭前都闹着要饼干。",
            "options", List.of(
                Map.of("label", "A", "text", "先和奶奶沟通统一规矩，同时给孩子准备一份健康的\"饭前小盘\"（几片水果），既有关怀又有边界"),
                Map.of("label", "B", "text", "严厉批评奶奶，并告诉孩子\"再要饼干就没有动画片看了\""),
                Map.of("label", "C", "text", "觉得老人带孩子不容易，规矩就随它去吧")
            )),

        // ── 3-6岁 study ──
        Map.of("id", "study_3_6_01", "title", "画画的挫败", "category", "study", "ageBucket", "3-6",
            "description", "4岁孩子在画画，画了一只歪歪扭扭的小猫后突然把画笔摔了：\"我画得不好！我不要画了！\"",
            "options", List.of(
                Map.of("label", "A", "text", "\"我看到这只小猫有尖尖的耳朵和长长的尾巴，能给我讲讲你画的是什么吗？\"（关注努力和表达）"),
                Map.of("label", "B", "text", "拿起笔示范画一只更像的猫，告诉他\"应该这样画\""),
                Map.of("label", "C", "text", "\"画不好就别画了，去玩别的吧\"")
            )),
        Map.of("id", "study_3_6_02", "title", "认字的小挫折", "category", "study", "ageBucket", "3-6",
            "description", "你在教5岁孩子认字，教了三遍他还是记不住\"大\"字。你有点着急，孩子也眼含泪水。",
            "options", List.of(
                Map.of("label", "A", "text", "换个方式：用身体摆出\"大\"字造型，或者在大字上画一个人张开双臂，让学习变好玩"),
                Map.of("label", "B", "text", "\"这个字这么简单，你再仔细看看，妈妈相信你能记住\"（坚持反复识记）"),
                Map.of("label", "C", "text", "\"算了，你现在还小，以后上学就自然会了\"")
            )),

        // ── 3-6岁 habit ──
        Map.of("id", "habit_3_6_01", "title", "刷牙拖延症", "category", "habit", "ageBucket", "3-6",
            "description", "每天早上和晚上，叫3岁孩子刷牙都是一场拉锯战。他总是说\"等一下\"然后跑开，你已经快失去耐心了。",
            "options", List.of(
                Map.of("label", "A", "text", "把刷牙变成游戏：\"小牙刷是火车，牙齿是山洞，呜~呜~进山洞啦！\"同时自己一起刷做示范"),
                Map.of("label", "B", "text", "\"不刷牙牙齿会被小虫子吃掉的！你看看这张烂牙的照片\"（恐吓式教育）"),
                Map.of("label", "C", "text", "\"不刷就不刷吧，反正乳牙迟早要换\"")
            )),
        Map.of("id", "habit_3_6_02", "title", "玩具摊满屋", "category", "habit", "ageBucket", "3-6",
            "description", "4岁孩子玩完积木、拼图、小汽车后，客厅像被轰炸过一样。你说\"把玩具收起来\"，他充耳不闻。",
            "options", List.of(
                Map.of("label", "A", "text", "\"我们来玩收玩具比赛！我收红色的，你收蓝色的，看谁快！\"配合收纳筐分类标签"),
                Map.of("label", "B", "text", "发出最后通牒：\"5分钟内不收好，我就把这些玩具都扔了！\""),
                Map.of("label", "C", "text", "默默自己收掉，觉得教孩子太累了")
            )),

        // ── 3-6岁 social ──
        Map.of("id", "social_3_6_01", "title", "玩具被抢之后", "category", "social", "ageBucket", "3-6",
            "description", "在游乐场，一个陌生小朋友抢走了你3岁孩子手里的铲子。你的孩子愣住了，眼看就要哭。",
            "options", List.of(
                Map.of("label", "A", "text", "蹲下来对孩子说：\"那个小朋友拿了你的铲子，你还没玩完是不是？妈妈陪你一起去说'我还没玩完，请还给我'。\""),
                Map.of("label", "B", "text", "直接走过去对那个小朋友说：\"这是我们的玩具，快还回来！\""),
                Map.of("label", "C", "text", "对孩子说：\"没关系，我们玩别的吧，要学会分享\"")
            )),
        Map.of("id", "social_3_6_02", "title", "不肯叫人", "category", "social", "ageBucket", "3-6",
            "description", "亲戚来家里做客，你让4岁孩子叫\"阿姨好\"，他却躲在你的腿后面，死活不肯开口。你觉得很尴尬。",
            "options", List.of(
                Map.of("label", "A", "text", "轻轻拍拍他肩膀说\"没关系，等你准备好了再打招呼\"，然后自然地继续聊天，给孩子适应的时间"),
                Map.of("label", "B", "text", "\"你这孩子怎么这么没礼貌？快叫阿姨！\"（当众施压）"),
                Map.of("label", "C", "text", "替他解释道\"这孩子就是害羞\"，然后不再管他")
            )),

        // ── 3-6岁 independence ──
        Map.of("id", "independence_3_6_01", "title", "穿衣拉锯战", "category", "independence", "ageBucket", "3-6",
            "description", "早上赶时间出门，3岁孩子坚持要自己穿鞋子，但他穿了5分钟还没穿好，而且左右脚还是反的。",
            "options", List.of(
                Map.of("label", "A", "text", "\"哇，你今天自己穿鞋子了！左脚和右脚交换一下会更舒服哦。\"给一点提示但不代劳"),
                Map.of("label", "B", "text", "\"来不及了，妈妈帮你穿！\"一把拿过鞋子快速穿好"),
                Map.of("label", "C", "text", "\"反了就反着穿吧，走走就知道了\"（完全不管）")
            )),
        Map.of("id", "independence_3_6_02", "title", "第一次分床", "category", "independence", "ageBucket", "3-6",
            "description", "你决定让5岁孩子开始独立睡自己的小床。第一天晚上，他抱着小枕头站在你房间门口：\"妈妈我怕……\"",
            "options", List.of(
                Map.of("label", "A", "text", "陪他回到他的房间，读一本关于勇气的小绘本，留下一个小夜灯，约定\"妈妈每10分钟来看你一次\""),
                Map.of("label", "B", "text", "\"你都5岁了，是大孩子了，必须自己睡！\"关上门离开"),
                Map.of("label", "C", "text", "\"算了，今天就再跟妈妈睡一晚吧\"然后无限期推迟分床计划")
            )),

        // ── 7-9岁 emotion ──
        Map.of("id", "emotion_7_9_01", "title", "比赛输了大哭", "category", "emotion", "ageBucket", "7-9",
            "description", "8岁孩子参加学校跑步比赛得了最后一名，回到家把奖牌扔在地上大哭：\"我再也不跑步了！我是最差的！\"",
            "options", List.of(
                Map.of("label", "A", "text", "\"我看到你很失望。跑了最后一名一定很难受。\"先接纳情绪，再分享自己失败的经历，最后引导他看到进步"),
                Map.of("label", "B", "text", "\"输了就输了，有什么好哭的，下次努力不就完了\""),
                Map.of("label", "C", "text", "\"没关系，我给你买双新跑鞋，下次就能跑快了\"")
            )),
        Map.of("id", "emotion_7_9_02", "title", "二胎嫉妒爆发", "category", "emotion", "ageBucket", "7-9",
            "description", "7岁的大宝看到你在逗刚出生的弟弟，突然大叫\"你只爱弟弟不爱我了！\"然后冲进自己房间摔上了门。",
            "options", List.of(
                Map.of("label", "A", "text", "让家人先照看二宝，你去敲大宝的门：\"我需要抱抱你，可以进来吗？\"然后单独陪伴15分钟的专属时光"),
                Map.of("label", "B", "text", "\"你怎么这么不懂事！弟弟还小需要照顾，你都这么大了还吃醋？\""),
                Map.of("label", "C", "text", "觉得孩子只是一时情绪，不管他自己就会好")
            )),

        // ── 7-9岁 rule ──
        Map.of("id", "rule_7_9_01", "title", "iPad时间超限", "category", "rule", "ageBucket", "7-9",
            "description", "你和孩子约定每天iPad只能玩30分钟。今天他偷偷多玩了1小时，你发现了。",
            "options", List.of(
                Map.of("label", "A", "text", "\"我们的约定是30分钟，今天你超时了。明天需要从这个时间中扣除。来，我们重新设一个你能遵守的提醒方式吧。\""),
                Map.of("label", "B", "text", "直接把iPad没收一周：\"让你长长记性！\""),
                Map.of("label", "C", "text", "觉得孩子自己会控制，只是提醒一句\"下次注意啊\"")
            )),
        Map.of("id", "rule_7_9_02", "title", "零花钱争议", "category", "rule", "ageBucket", "7-9",
            "description", "你给了9岁孩子每周10元零花钱，约定好买零食要报备。他这周偷偷买了20元的辣条，被同学告发了。",
            "options", List.of(
                Map.of("label", "A", "text", "坐下来开个\"家庭财务会议\"：\"我们来讨论一下零花钱怎么用。你有想买的东西，我也有担心的东西，我们一起想想办法。\""),
                Map.of("label", "B", "text", "\"既然你不遵守约定，以后零花钱取消！\""),
                Map.of("label", "C", "text", "觉得\"孩子吃点零食很正常\"，不干涉")
            )),

        // ── 7-9岁 study ──
        Map.of("id", "study_7_9_01", "title", "作业拖延到崩溃", "category", "study", "ageBucket", "7-9",
            "description", "8岁孩子的作业从下午4点拖到晚上8点还没写完，一会儿要喝水，一会儿要上厕所，一会儿说头疼。明天就要交了。",
            "options", List.of(
                Map.of("label", "A", "text", "\"我们玩一个'作业番茄钟'：写15分钟然后休息5分钟。15分钟内集中精力，看你能完成多少！\"配一个小沙漏视觉化时间"),
                Map.of("label", "B", "text", "坐在旁边盯着他写，每做一个小动作就批评：\"你又磨蹭！快写！\""),
                Map.of("label", "C", "text", "最后替他写了，觉得\"孩子太累了明天交不上会被老师批评\"")
            )),
        Map.of("id", "study_7_9_02", "title", "考砸了的卷子", "category", "study", "ageBucket", "7-9",
            "description", "7岁孩子拿着数学68分的卷子回家，低着头不敢看你。你看到卷子上很多粗心错误。",
            "options", List.of(
                Map.of("label", "A", "text", "\"我们先看看哪些题你做对了——这道应用题思路很棒！\"先找亮点，再分析错误原因，一起制定改进计划"),
                Map.of("label", "B", "text", "\"68分？你上课都在干什么！这个周末哪儿也别去，在家做题！\""),
                Map.of("label", "C", "text", "\"没关系，分数不重要，我们去吃顿好的\"")
            )),

        // ── 7-9岁 habit ──
        Map.of("id", "habit_7_9_01", "title", "起床困难户", "category", "habit", "ageBucket", "7-9",
            "description", "每天早上叫9岁孩子起床都像打仗：叫了三次不起，起来后慢吞吞地洗漱，经常踩着铃声到学校。",
            "options", List.of(
                Map.of("label", "A", "text", "\"我们来设计一个'早起挑战表'：连续5天7点前自己起床，周末选一个你想去的地方。\"把责任还给他，你只做闹钟的备用"),
                Map.of("label", "B", "text", "每天推门大喊\"迟到了！快起来！\"不停地催促和唠叨"),
                Map.of("label", "C", "text", "\"孩子正在长身体，多睡一会儿没关系\"帮他写好请假条")
            )),
        Map.of("id", "habit_7_9_02", "title", "书包永远乱糟糟", "category", "habit", "ageBucket", "7-9",
            "description", "7岁孩子的书包像个黑洞，各种纸片、零食包装、失踪的袜子混在一起。老师已经三次发消息说孩子忘带作业了。",
            "options", List.of(
                Map.of("label", "A", "text", "周末和孩子一起整理书包，设计一个\"书包分区法\"：课本区/作业区/杂物袋。然后每晚睡前花5分钟自己收拾，你做\"书包督查官\""),
                Map.of("label", "B", "text", "每天晚上替他收拾书包，一边收拾一边唠叨"),
                Map.of("label", "C", "text", "觉得\"男孩子都这样\"，不管他，让老师找他")
            )),

        // ── 7-9岁 social ──
        Map.of("id", "social_7_9_01", "title", "被同学排挤", "category", "social", "ageBucket", "7-9",
            "description", "8岁孩子放学回家后一直闷闷不乐，追问下才说\"同学们玩都不带我，他们说我是'告状精'\"。",
            "options", List.of(
                Map.of("label", "A", "text", "先共情：\"被排挤一定很难受。\"然后通过角色扮演帮他练习社交技巧，同时思考是否需要和老师沟通改善班级氛围"),
                Map.of("label", "B", "text", "\"我去找他们班主任和那些孩子的家长！谁欺负我家孩子我跟谁没完！\""),
                Map.of("label", "C", "text", "\"同学之间都这样，过几天就好了，你别太敏感\"")
            )),
        Map.of("id", "social_7_9_02", "title", "要不要举报作弊", "category", "social", "ageBucket", "7-9",
            "description", "9岁孩子告诉你他最好的朋友考试作弊得了高分，他看到了但不知道该不该告诉老师。",
            "options", List.of(
                Map.of("label", "A", "text", "\"这确实是个难题。\"先肯定他的正直感，然后一起分析几个选择及后果：私下提醒朋友/告诉老师/不干涉，让他自己做决定并支持他"),
                Map.of("label", "B", "text", "\"当然要举报！作弊就不对，没得商量！\""),
                Map.of("label", "C", "text", "\"别人的事我们不管，管好自己就行了\"")
            )),

        // ── 7-9岁 independence ──
        Map.of("id", "independence_7_9_01", "title", "要不要自己上下学", "category", "independence", "ageBucket", "7-9",
            "description", "9岁孩子说同学的妈妈已经让他自己走路上下学了（10分钟路程，过两个小路口），他也想自己走。你心里很纠结。",
            "options", List.of(
                Map.of("label", "A", "text", "\"你的独立意识让我很骄傲。\"先带他走几遍熟悉路线，约定安全规则和到家必打电话，然后从陪走到目送，渐进式放手"),
                Map.of("label", "B", "text", "\"不行！现在路上车多人杂太危险了，等你上初中再说！\""),
                Map.of("label", "C", "text", "\"你想走就走吧\"不做什么准备就直接放手")
            )),
        Map.of("id", "independence_7_9_02", "title", "兴趣班的权利", "category", "independence", "ageBucket", "7-9",
            "description", "你给7岁孩子报了钢琴班，学了半年后他说\"我不喜欢钢琴，我想学跆拳道\"。你已经花了不少钱买钢琴了。",
            "options", List.of(
                Map.of("label", "A", "text", "\"你喜欢跆拳道的什么？\"认真了解孩子的兴趣动机，约定\"试学1个月跆拳道后，我们来做个对比，再决定钢琴要不要停\""),
                Map.of("label", "B", "text", "\"钢琴都买了你说不学？不行！做事情不能半途而废，必须坚持下去！\""),
                Map.of("label", "C", "text", "\"好吧，你想学什么就学什么\"马上退掉钢琴课报跆拳道")
            ))
    );

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String AI_FEEDBACK_SYSTEM_PROMPT =
            "你是一位从业20年的儿童教育心理学家和分析师，也是一个温暖有共情力的育儿伙伴。\n\n" +
            "用户刚完成了一个育儿场景选择练习。这个练习展示了一个日常育儿困境，给出了A/B/C三个选项，用户选择了其中一个。\n\n" +
            "你的任务（按顺序输出）：\n" +
            "1. 【情绪拥抱】先用1-2句话共情用户当下的处境，承认育儿的不容易。语气像朋友一样温暖。\n" +
            "2. 【模式识别】用1句话描述用户的反应模式。不评判\"你错了\"，只用描述性的语言：\"你倾向于……\"\n" +
            "3. 【今晚微行动】给一句今晚就能用的具体话术或动作（30字内），用引号括起来。这是用户看反馈后立刻能用的一句话。\n\n" +
            "输出格式（严格遵守）：\n" +
            "第一行：💖 情绪拥抱 + 🪞 模式识别（两段合成一句话，用\"——\"连接）\n" +
            "第二行：空行\n" +
            "之后输出一个严格的 JSON 对象，包含以下字段：\n" +
            "{\n" +
            "  \"microAction\": \"今晚就能用的一句具体话术（30字内，带引号）\",\n" +
            "  \"analysis\": \"对用户选择的心理分析（100字内）\",\n" +
            "  \"styleInsight\": \"这个选择反映的教养风格特征（80字内）\",\n" +
            "  \"weeklyChallenge\": \"一个本周可以尝试的小挑战（60字内）\"\n" +
            "}\n\n" +
            "重要：JSON 之后不要再有任何其他文字。JSON 必须是可解析的合法 JSON。\n" +
            "注意：不再需要 alternative 和 bookRef 字段。microAction 是最重要的新字段——它应该是用户看完反馈后能立刻使用的具体话术。";

    private static final String DIARY_SYSTEM_PROMPT =
            "你是一位温暖的观察者，每周为一位在育儿路上努力成长的家长写一页「风格日记」。\n\n" +
            "你的日记不是数据报表，而是一段有人情味的文字——像朋友写给朋友，像一面镜子让家长看到自己的成长轨迹。\n\n" +
            "写作要求：\n" +
            "1. 使用第二人称「你」，语气温暖、非评判\n" +
            "2. 先肯定本周的参与和努力，再给出轻量的观察\n" +
            "3. 如果数据不足以得出某个结论，诚实地说「这周的数据还不足以……」而不强行编造\n" +
            "4. 避免使用「你应该」「你做错了」等评判性语言\n" +
            "5. 全文 200-300 字\n\n" +
            "输出格式：\n" +
            "第一行：2-3 个本周关键词（如 #情绪引导 #规则建立）\n" +
            "第二行：空行\n" +
            "之后是日记正文，自然段落，不编号不列表。";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(10))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private ISysConfigService sysConfigService;

    @Autowired
    private FmScenarioRecordMapper scenarioRecordMapper;

    private static final String CONFIG_KEY_AI_MODEL = "familymeeting.chat.model";
    private static final String CONFIG_KEY_AI_API_KEY = "familymeeting.chat.apiKey";
    private static final String CONFIG_KEY_AI_API_URL = "familymeeting.chat.apiUrl";

    /** 从 sys_config 读取 AI 模型配置，不存在则回退到 application.yml */
    private String getEffectiveModel() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_MODEL);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取AI模型配置失败", e); }
        return aiConfig.getModel();
    }

    private String getEffectiveApiKey() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_KEY);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API Key配置失败", e); }
        return aiConfig.getApiKey();
    }

    private String getEffectiveApiUrl() {
        try {
            String v = sysConfigService.selectConfigByKey(CONFIG_KEY_AI_API_URL);
            if (v != null && !v.isEmpty()) return v;
        } catch (Exception e) { log.warn("读取API URL配置失败", e); }
        return aiConfig.getApiUrl();
    }

    @Autowired
    private FmStrategyCollectionMapper strategyCollectionMapper;

    @Autowired
    private MicroActionService microActionService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private FmStyleDiaryMapper styleDiaryMapper;

    @Lazy
    @Autowired
    private ScenarioService self;

    // ── 风格日记缓存辅助 ──

    private String checkDiaryCache(Long userId, LocalDate weekStart) {
        // 1. Redis 热数据
        try {
            String key = CacheConstants.STYLE_DIARY_KEY + userId + ":" + weekStart;
            String cached = redisCache.getCacheObject(key);
            if (cached != null && !cached.isEmpty()) return cached;
        } catch (Exception e) {
            log.warn("风格日记缓存读取失败: userId={}", userId, e);
        }
        // 2. MySQL 冷数据回退（Redis 过期但历史数据仍可查）
        try {
            FmStyleDiary diary = styleDiaryMapper.findByUserAndWeek(userId, weekStart);
            if (diary != null && diary.getDiaryText() != null && !diary.getDiaryText().isEmpty()) {
                return diary.getDiaryText();
            }
        } catch (Exception e) {
            log.warn("风格日记 MySQL 回退查询失败: userId={}", userId, e);
        }
        return null;
    }

    private boolean isDiaryGenerating(Long userId, LocalDate weekStart) {
        try {
            String key = CacheConstants.STYLE_DIARY_PENDING_KEY + userId + ":" + weekStart;
            return redisCache.hasKey(key);
        } catch (Exception e) {
            return false;
        }
    }

    private void markDiaryPending(Long userId, LocalDate weekStart) {
        try {
            String key = CacheConstants.STYLE_DIARY_PENDING_KEY + userId + ":" + weekStart;
            redisCache.setCacheObject(key, "1", 60, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("风格日记 pending 标记写入失败: userId={}", userId, e);
        }
    }

    // ── 公开方法 ──

    /**
     * 获取用户今日场景。
     * 选取策略：根据用户风格盲区 + 年龄段，从场景库中随机选取一个用户未做过的场景。
     */
    public Map<String, Object> getTodaysScene(Long userId, Integer childAge, List<String> excludeIds) {
        String ageBucket = getAgeBucket(childAge);

        // 筛选匹配年龄段、且不在排除列表中的场景
        List<Map<String, Object>> matched = SCENARIOS.stream()
                .filter(s -> ageBucket.equals(s.get("ageBucket")))
                .filter(s -> excludeIds == null || !excludeIds.contains(s.get("id")))
                .toList();

        if (matched.isEmpty()) {
            // 排除后无场景，回退到全量
            matched = SCENARIOS.stream()
                    .filter(s -> ageBucket.equals(s.get("ageBucket")))
                    .toList();
        }

        if (matched.isEmpty()) {
            throw new RuntimeException("暂无适合当前年龄段的场景");
        }

        // 使用当天日期 + userId + 排除列表哈希作为随机种子
        long seed = LocalDate.now().toEpochDay() * 10000 + userId;
        if (excludeIds != null && !excludeIds.isEmpty()) {
            seed += excludeIds.hashCode();
        }
        List<Map<String, Object>> shuffled = new ArrayList<>(matched);
        Collections.shuffle(shuffled, new Random(seed));
        Map<String, Object> scene = shuffled.get(0);

        // 检查用户今天是否已经做过该场景，如果做过则尝试下一个
        String scenarioId = (String) scene.get("id");
        FmScenarioRecord existing = scenarioRecordMapper.findLatestByUserAndScenario(userId, scenarioId);
        if (existing != null && shuffled.size() > 1) {
            scene = shuffled.get(1);
        }

        // 构造返回
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("scenarioId", scene.get("id"));
        result.put("title", scene.get("title"));
        result.put("description", scene.get("description"));
        result.put("category", scene.get("category"));
        result.put("ageBucket", scene.get("ageBucket"));
        result.put("options", scene.get("options"));
        result.put("todayCompleted", existing != null);

        return result;
    }

    /**
     * 用户提交场景选择，调用 AI 生成反馈。
     */
    public Map<String, Object> submitChoice(Long userId, String scenarioId, Integer choiceIndex,
                                             Integer childAge) {
        if (choiceIndex < 0 || choiceIndex > 2) {
            throw new RuntimeException("选项索引无效，请选择 A(0)、B(1) 或 C(2)");
        }

        // 按年龄桶查找场景
        String ageBucket = getAgeBucket(childAge);
        Map<String, Object> scene = SCENARIOS.stream()
                .filter(s -> scenarioId.equals(s.get("id")))
                .findFirst()
                .orElse(null);

        if (scene == null) {
            throw new RuntimeException("场景不存在: " + scenarioId);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, String>> options = (List<Map<String, String>>) scene.get("options");
        String chosenLabel = choiceIndex < options.size() ? options.get(choiceIndex).get("label") : "?";
        String chosenText = choiceIndex < options.size() ? options.get(choiceIndex).get("text") : "";

        // 断点 2：近 7 天真实行为注入主反馈 prompt（仅实时路径；what-if/perspective 跨用户缓存禁止注入）
        String behaviorSection = microActionService.buildRecentBehaviorSection(userId);

        // 调用 AI 生成反馈
        String aiResponse;
        try {
            aiResponse = callAiForFeedback(scene, choiceIndex, chosenLabel, chosenText, behaviorSection);
        } catch (Exception e) {
            log.error("AI 反馈生成失败，使用默认反馈", e);
            aiResponse = generateDefaultFeedback(scene, choiceIndex, chosenLabel);
        }

        // 解析 AI 回复
        Map<String, Object> parsed = parseAiFeedback(aiResponse);
        String summary = (String) parsed.get("summary");
        String detailJson = (String) parsed.get("detail");

        // 落库
        FmScenarioRecord record = new FmScenarioRecord();
        record.setUserId(userId);
        record.setScenarioId(scenarioId);
        record.setScenarioTitle((String) scene.get("title"));
        record.setScenarioCategory((String) scene.get("category"));
        record.setSelectedOption(choiceIndex);
        record.setFeedbackSummary(summary);
        record.setFeedbackDetail(detailJson);
        record.setAgeBucket(ageBucket);
        scenarioRecordMapper.insert(record);

        // 构造返回
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recordId", record.getId());
        result.put("scenarioId", scenarioId);
        result.put("chosenOption", Map.of("label", chosenLabel, "text", chosenText));
        result.put("feedbackSummary", summary);
        result.put("feedbackDetail", detailJson);
        result.put("createdAt", LocalDateTime.now().format(DATETIME_FORMAT));

        // 「今晚行动」：microAction 非空则落行动记录（PRD Story 1；失败不影响主流程）
        String microActionText = extractMicroAction(detailJson);
        Map<String, Object> action = microActionService.createFromFeedback(userId, record, microActionText);
        if (action != null) {
            result.put("action", action);
        }

        return result;
    }

    /** 从 feedback_detail JSON 中提取 microAction 字段（提不到返回 null，前端零影响） */
    private String extractMicroAction(String detailJson) {
        if (detailJson == null || detailJson.isEmpty()) {
            return null;
        }
        try {
            Map<String, Object> detail = objectMapper.readValue(detailJson, Map.class);
            Object v = detail.get("microAction");
            return v != null ? v.toString() : null;
        } catch (Exception e) {
            log.warn("microAction 提取失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取场景反馈（轮询用）。如果反馈是异步生成的可以轮询此接口。
     */
    public Map<String, Object> getFeedback(Long recordId) {
        FmScenarioRecord record = scenarioRecordMapper.findById(recordId);
        if (record == null) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recordId", record.getId());
        result.put("feedbackSummary", record.getFeedbackSummary());
        result.put("feedbackDetail", record.getFeedbackDetail());
        result.put("completed", record.getFeedbackSummary() != null && !record.getFeedbackSummary().isEmpty());
        return result;
    }

    /**
     * 收藏策略。
     */
    public Map<String, Object> collectStrategy(Long userId, Long scenarioRecordId,
                                                String strategyTitle, String strategyContent,
                                                String category) {
        FmStrategyCollection collection = new FmStrategyCollection();
        collection.setUserId(userId);
        collection.setScenarioRecordId(scenarioRecordId);
        collection.setStrategyTitle(strategyTitle);
        collection.setStrategyContent(strategyContent);
        collection.setCategory(category);
        collection.setTried(0);
        strategyCollectionMapper.insert(collection);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", collection.getId());
        result.put("strategyTitle", strategyTitle);
        result.put("createdAt", LocalDateTime.now().format(DATETIME_FORMAT));
        return result;
    }

    /**
     * 获取收藏列表。
     */
    public List<Map<String, Object>> getCollections(Long userId, String category) {
        List<FmStrategyCollection> collections = strategyCollectionMapper.findByUser(userId, category);
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (FmStrategyCollection c : collections) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("strategyTitle", c.getStrategyTitle());
            item.put("strategyContent", c.getStrategyContent());
            item.put("category", c.getCategory());
            item.put("tried", c.getTried() != null && c.getTried() == 1);
            item.put("createdAt", c.getCreatedAt() != null ? c.getCreatedAt().format(fmt) : "");
            result.add(item);
        }
        return result;
    }

    /**
     * 标记/取消标记策略已尝试（tried 口径被雷达"行动转化"维度消费，取消必须真实落库）。
     */
    public void markTried(Long userId, Long collectionId, boolean tried) {
        int rows = strategyCollectionMapper.markTried(collectionId, userId, tried);
        if (rows == 0) {
            throw new RuntimeException("收藏记录不存在或无权操作");
        }
    }

    // ── 管理端方法 ──

    public List<Map<String, Object>> getScenarioRecordsForAdmin(String category, Long userId) {
        List<Map<String, Object>> rows = scenarioRecordMapper.findAllForAdmin(category, userId);
        for (Map<String, Object> row : rows) {
            String detail = (String) row.get("feedback_detail");
            if (detail != null && !detail.isEmpty()) {
                try {
                    Map<String, Object> parsed = objectMapper.readValue(detail, Map.class);
                    row.put("micro_action", parsed.get("microAction"));
                } catch (Exception e) {
                    log.warn("场景反馈 JSON 解析失败: id={}", row.get("id"), e);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getCollectionsForAdmin() {
        return strategyCollectionMapper.findAllForAdmin();
    }

    public List<FmStyleDiary> getDiariesForAdmin(Long userId) {
        if (userId != null) {
            return Collections.singletonList(styleDiaryMapper.findByUserAndWeek(userId, LocalDate.now().with(java.time.DayOfWeek.MONDAY)));
        }
        // 全量查询：按 userId 汇总
        return Collections.emptyList(); // 在 Controller 层处理
    }

    public List<FmStyleDiary> getAllDiariesForAdmin() {
        // 直接查所有（Mapper 只支持单用户查询，这里用 countAll + 循环不现实）
        // 改为在 Controller 组合数据
        return Collections.emptyList();
    }

    public Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalScenarioRecords", scenarioRecordMapper.countAll());
        stats.put("totalCollections", strategyCollectionMapper.countAll());
        stats.put("totalDiaries", styleDiaryMapper.countAll());
        stats.put("totalScenarioUsers", scenarioRecordMapper.countDistinctUsers());
        stats.put("scenarioByCategory", scenarioRecordMapper.countByCategory());
        stats.put("collectionsByCategory", strategyCollectionMapper.countByCategory());
        return stats;
    }

    /**
     * 风格日记周报：汇总本周场景训练 + 收藏尝试情况 + AI 叙事日记。
     */
    public Map<String, Object> getWeeklySummary(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        String since = monday.atStartOfDay().format(DATETIME_FORMAT);

        List<FmScenarioRecord> records = scenarioRecordMapper.findByUserSince(userId, since);
        List<FmStrategyCollection> collections = strategyCollectionMapper.findByUser(userId, null);

        // 按类别统计
        Map<String, Integer> categoryCount = new LinkedHashMap<>();
        for (FmScenarioRecord r : records) {
            categoryCount.merge(r.getScenarioCategory(), 1, Integer::sum);
        }

        // 尝试的收藏数
        long triedCount = collections.stream()
                .filter(c -> c.getTried() != null && c.getTried() == 1)
                .count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("weekStart", monday.toString());
        result.put("weekEnd", today.toString());
        result.put("totalScenes", records.size());
        result.put("categoryBreakdown", categoryCount);
        result.put("totalCollections", collections.size());
        result.put("triedStrategies", triedCount);

        // 最近一次训练反馈
        if (!records.isEmpty()) {
            FmScenarioRecord latest = records.get(0);
            Map<String, Object> latestFeedback = new LinkedHashMap<>();
            latestFeedback.put("scenarioTitle", latest.getScenarioTitle());
            latestFeedback.put("summary", latest.getFeedbackSummary());
            latestFeedback.put("completedAt", latest.getCreatedAt() != null
                    ? latest.getCreatedAt().format(DATETIME_FORMAT) : "");
            result.put("latestFeedback", latestFeedback);
        }

        // AI 叙事日记 — 异步生成，不阻塞响应
        if (records.size() > 0) {
            String cached = checkDiaryCache(userId, monday);
            if (cached != null && !cached.isEmpty()) {
                result.put("diaryText", cached);
                result.put("diaryStatus", "ready");
            } else if (isDiaryGenerating(userId, monday)) {
                result.put("diaryText", null);
                result.put("diaryStatus", "generating");
            } else {
                markDiaryPending(userId, monday);
                result.put("diaryText", null);
                result.put("diaryStatus", "generating");
                // 异步触发 AI 生成，不阻塞当前请求
                self.triggerAsyncDiaryGeneration(userId, monday, result);
            }
        } else {
            result.put("diaryText", null);
            result.put("diaryStatus", "empty");
        }

        return result;
    }

    /**
     * 生成或获取缓存的风格日记叙事文本。
     */
    private String generateDiaryEntry(Long userId, LocalDate weekStart, Map<String, Object> stats) {
        String cacheKey = CacheConstants.STYLE_DIARY_KEY + userId + ":" + weekStart;

        // 1. 优先读缓存
        try {
            String cached = redisCache.getCacheObject(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
        } catch (Exception e) {
            log.warn("风格日记缓存读取失败，跳过缓存: userId={}", userId, e);
        }

        // 2. 调用 AI 生成
        try {
            String diaryText = callAiForDiary(stats);
            if (diaryText != null && !diaryText.isEmpty()) {
                // 缓存到本周日 23:59:59
                LocalDate sunday = weekStart.plusDays(6);
                LocalDateTime sundayEnd = sunday.atTime(23, 59, 59);
                long ttlSeconds = Duration.between(LocalDateTime.now(), sundayEnd).getSeconds();
                if (ttlSeconds > 0) {
                    redisCache.setCacheObject(cacheKey, diaryText, (int) ttlSeconds, TimeUnit.SECONDS);
                }
                return diaryText;
            }
        } catch (Exception e) {
            log.warn("风格日记 AI 生成失败: userId={}", userId, e);
        }

        return null;
    }

    /**
     * 异步触发风格日记 AI 生成，不阻塞用户请求。
     * 生成完成后写入 Redis 缓存 + MySQL 持久化，并清除 pending 标记。
     */
    @Async
    public void triggerAsyncDiaryGeneration(Long userId, LocalDate weekStart, Map<String, Object> stats) {
        try {
            log.info("异步风格日记生成开始: userId={}, weekStart={}", userId, weekStart);
            String diaryText = callAiForDiary(stats);
            if (diaryText != null && !diaryText.isEmpty()) {
                // 1. Redis 缓存（热数据秒开）
                String cacheKey = CacheConstants.STYLE_DIARY_KEY + userId + ":" + weekStart;
                LocalDate sunday = weekStart.plusDays(6);
                LocalDateTime sundayEnd = sunday.atTime(23, 59, 59);
                long ttlSeconds = Duration.between(LocalDateTime.now(), sundayEnd).getSeconds();
                if (ttlSeconds > 0) {
                    redisCache.setCacheObject(cacheKey, diaryText, (int) ttlSeconds, TimeUnit.SECONDS);
                }
                // 2. MySQL 持久化（历史回顾）
                FmStyleDiary diary = new FmStyleDiary();
                diary.setUserId(userId);
                diary.setWeekStart(weekStart);
                diary.setDiaryText(diaryText);
                diary.setTotalScenes(toInt(stats.get("totalScenes")));
                diary.setTotalCollections(toInt(stats.get("totalCollections")));
                diary.setTriedStrategies(toInt(stats.get("triedStrategies")));
                styleDiaryMapper.upsert(diary);
                log.info("异步风格日记生成完成: userId={}, weekStart={}", userId, weekStart);
            }
        } catch (Exception e) {
            log.warn("异步风格日记生成失败: userId={}", userId, e);
        } finally {
            // 清除 pending 标记
            try {
                String pendingKey = CacheConstants.STYLE_DIARY_PENDING_KEY + userId + ":" + weekStart;
                redisCache.deleteObject(pendingKey);
            } catch (Exception ex) {
                log.warn("风格日记 pending 标记清除失败: userId={}", userId, ex);
            }
        }
    }

    private int toInt(Object val) {
        if (val instanceof Number) return ((Number) val).intValue();
        if (val instanceof String) return Integer.parseInt((String) val);
        return 0;
    }

    /**
     * 带重试的 HTTP 请求发送（应对 Connection reset 等瞬时网络故障）。
     * 最多重试 2 次，指数退避 1s → 2s。
     */
    private HttpResponse<String> sendWithRetry(HttpRequest request) throws IOException, InterruptedException {
        int maxRetries = 2;
        IOException lastException = null;
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException e) {
                lastException = e;
                if (attempt < maxRetries) {
                    long backoffMs = 1000L * (1L << attempt); // 1s, 2s
                    log.warn("AI API 请求失败 (attempt {}/{}): {} — {}ms 后重试",
                            attempt + 1, maxRetries + 1, e.getMessage(), backoffMs);
                    try {
                        Thread.sleep(backoffMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IOException("AI API 重试被中断", ie);
                    }
                }
            }
        }
        throw lastException;
    }

    /**
     * 调用 AI 生成风格日记叙事文本。
     */
    private String callAiForDiary(Map<String, Object> stats) throws IOException {
        // 构造统计数据摘要
        StringBuilder statsSummary = new StringBuilder();
        statsSummary.append("本周训练统计：\n");
        statsSummary.append("- 训练场景数：").append(stats.get("totalScenes")).append("\n");
        statsSummary.append("- 收藏策略数：").append(stats.get("totalCollections")).append("\n");
        statsSummary.append("- 已尝试策略数：").append(stats.get("triedStrategies")).append("\n");

        @SuppressWarnings("unchecked")
        Map<String, Integer> categoryBreakdown = (Map<String, Integer>) stats.get("categoryBreakdown");
        if (categoryBreakdown != null && !categoryBreakdown.isEmpty()) {
            statsSummary.append("- 类别分布：");
            for (Map.Entry<String, Integer> entry : categoryBreakdown.entrySet()) {
                String label = CATEGORY_LABELS.getOrDefault(entry.getKey(), entry.getKey());
                statsSummary.append(label).append("×").append(entry.getValue()).append("  ");
            }
            statsSummary.append("\n");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> latestFeedback = (Map<String, Object>) stats.get("latestFeedback");
        if (latestFeedback != null) {
            statsSummary.append("- 最近一次训练：").append(latestFeedback.get("scenarioTitle")).append("\n");
            if (latestFeedback.get("summary") != null) {
                statsSummary.append("  反馈摘要：").append(latestFeedback.get("summary")).append("\n");
            }
        }

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", DIARY_SYSTEM_PROMPT));
        messages.add(Map.of("role", "user", "content", statsSummary.toString()));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        log.info("风格日记 AI request: userId={}, weekStart={}", stats.get("weekStart"));

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(getEffectiveApiUrl()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(java.time.Duration.ofSeconds(60))
                .build();

        HttpResponse<String> httpResponse;
        try {
            httpResponse = sendWithRetry(httpRequest);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("AI API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            throw new IOException("AI API 返回错误 " + statusCode + ": " + httpResponse.body());
        }

        JsonNode root = objectMapper.readTree(httpResponse.body());
        JsonNode choices = root.get("choices");
        if (choices != null && choices.size() > 0) {
            JsonNode message = choices.get(0).get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null && !content.isNull()) {
                    return content.asText();
                }
            }
        }
        throw new IOException("AI API 返回格式异常: " + httpResponse.body());
    }

    // ── 私有方法 ──

    /**
     * 调用 AI API 生成场景反馈。
     */
    private String callAiForFeedback(Map<String, Object> scene, int choiceIndex,
                                      String chosenLabel, String chosenText,
                                      String behaviorSection) throws IOException {
        String description = (String) scene.get("description");
        String title = (String) scene.get("title");

        @SuppressWarnings("unchecked")
        List<Map<String, String>> options = (List<Map<String, String>>) scene.get("options");

        StringBuilder optionText = new StringBuilder();
        for (Map<String, String> opt : options) {
            optionText.append(opt.get("label")).append(". ").append(opt.get("text")).append("\n");
        }

        String userMessage = String.format(
                "场景：%s\n\n%s\n\n选项：\n%s\n用户选择了：%s. %s",
                title, description, optionText.toString(), chosenLabel, chosenText);
        if (behaviorSection != null && !behaviorSection.isEmpty()) {
            userMessage += behaviorSection;
        }

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", getEffectiveModel());
        requestBody.put("stream", false);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", AI_FEEDBACK_SYSTEM_PROMPT));
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);

        String jsonBody = objectMapper.writeValueAsString(requestBody);
        log.info("场景反馈 AI request: scenarioId={}, choice={}", scene.get("id"), chosenLabel);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(getEffectiveApiUrl()))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getEffectiveApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .timeout(java.time.Duration.ofSeconds(60))
                .build();

        HttpResponse<String> httpResponse;
        try {
            httpResponse = sendWithRetry(httpRequest);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("AI API 请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        if (statusCode != 200) {
            throw new IOException("AI API 返回错误 " + statusCode + ": " + httpResponse.body());
        }

        JsonNode root = objectMapper.readTree(httpResponse.body());
        JsonNode choices = root.get("choices");
        if (choices != null && choices.size() > 0) {
            JsonNode message = choices.get(0).get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null && !content.isNull()) {
                    return content.asText();
                }
            }
        }
        throw new IOException("AI API 返回格式异常: " + httpResponse.body());
    }

    /**
     * 解析 AI 反馈：第一行为 summary，之后为 JSON 详情。
     */
    private Map<String, Object> parseAiFeedback(String aiResponse) {
        Map<String, Object> result = new LinkedHashMap<>();
        String summary = "";
        String detailJson = "{}";

        if (aiResponse == null || aiResponse.isEmpty()) {
            result.put("summary", summary);
            result.put("detail", detailJson);
            return result;
        }

        // 提取第一行作为一句话总结
        String[] lines = aiResponse.split("\n", 2);
        summary = lines[0].trim();

        // 尝试从剩余内容中提取 JSON
        if (lines.length > 1) {
            String remaining = lines[1].trim();
            // 找到第一个 { 和最后一个 }
            int jsonStart = remaining.indexOf('{');
            int jsonEnd = remaining.lastIndexOf('}');
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                String jsonStr = remaining.substring(jsonStart, jsonEnd + 1);
                // 验证 JSON 合法性
                try {
                    objectMapper.readTree(jsonStr);
                    detailJson = jsonStr;
                } catch (Exception e) {
                    log.warn("AI 反馈 JSON 解析失败，使用原始文本", e);
                    Map<String, Object> fallback = new LinkedHashMap<>();
                    fallback.put("raw", remaining);
                    try {
                        detailJson = objectMapper.writeValueAsString(fallback);
                    } catch (Exception ex) {
                        detailJson = "{}";
                    }
                }
            } else {
                // 没有 JSON，将剩余内容作为 analysis
                Map<String, Object> fallback = new LinkedHashMap<>();
                fallback.put("analysis", remaining);
                fallback.put("alternative", "");
                fallback.put("styleInsight", "");
                fallback.put("weeklyChallenge", "");
                try {
                    detailJson = objectMapper.writeValueAsString(fallback);
                } catch (Exception ex) {
                    detailJson = "{}";
                }
            }
        }

        result.put("summary", summary);
        result.put("detail", detailJson);
        return result;
    }

    /**
     * AI 调用失败时的默认反馈。
     */
    private String generateDefaultFeedback(Map<String, Object> scene, int choiceIndex, String chosenLabel) {
        String title = (String) scene.get("title");
        String[] summaries = {
                "你倾向于快速介入并直接引导——试试先给情绪命名，再一起找解决方案。",
                "你倾向于设定明确边界并果断执行——试试在边界内给孩子留出选择空间。",
                "你倾向于给予自由和等待孩子自己发现——试试在放手前先明确预期和后果。"
        };
        String summary = choiceIndex < summaries.length ? summaries[choiceIndex] : summaries[0];

        String detail = String.format(
                "{\"analysis\":\"在「%s」场景中你选择了选项%s。这个选择反映了一种本能的教养反应。\",\"alternative\":\"尝试换一个视角：先关注孩子的感受和需求，再引导行为改变。\",\"styleInsight\":\"你的风格倾向体现了对孩子的关心，同时也在寻找更有效的互动方式。\",\"weeklyChallenge\":\"本周每天记录一次你使用新方法回应孩子的时刻。\",\"bookRef\":\"推荐阅读《正面管教》或《PET父母效能训练》\"}",
                title, chosenLabel);
        return summary + "\n\n" + detail;
    }

    /**
     * 根据年龄返回年龄桶标签。
     */
    private String getAgeBucket(Integer childAge) {
        if (childAge == null || childAge <= 0) return "3-6";
        if (childAge <= 6) return "3-6";
        if (childAge <= 9) return "7-9";
        return "7-9";
    }

    /**
     * 获取场景库中的所有类别（供管理端或调试使用）。
     */
    public static Set<String> getCategories() {
        return Set.of("emotion", "rule", "study", "habit", "social", "independence");
    }

    public static final Map<String, String> CATEGORY_LABELS = Map.of(
            "emotion", "情绪管理",
            "rule", "规则边界",
            "study", "学习探索",
            "habit", "习惯养成",
            "social", "社交能力",
            "independence", "自主独立"
    );

    // ── 管理端方法 ──

    /** 用户场景训练总次数 */
    public int countByUser(Long userId) {
        return scenarioRecordMapper.findByUserSince(userId, "2020-01-01 00:00:00").size();
    }

    /** 用户策略收藏总数 */
    public int countCollectionsByUser(Long userId) {
        List<FmStrategyCollection> list = strategyCollectionMapper.findByUser(userId, null);
        return list != null ? list.size() : 0;
    }

    /** 用户最近 N 条场景训练记录 */
    public List<Map<String, Object>> getRecentByUser(Long userId, int limit) {
        String since = "2020-01-01 00:00:00";
        List<FmScenarioRecord> records = scenarioRecordMapper.findByUserSince(userId, since);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        int count = 0;
        for (FmScenarioRecord r : records) {
            if (count >= limit) break;
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", r.getId());
            item.put("scenarioId", r.getScenarioId());
            item.put("scenarioTitle", r.getScenarioTitle());
            item.put("category", r.getScenarioCategory());
            item.put("categoryLabel", CATEGORY_LABELS.getOrDefault(r.getScenarioCategory(), r.getScenarioCategory()));
            item.put("selectedOption", r.getSelectedOption());
            // 附场景真实选项：前端「风格穿越」需按原始下标展示/回传，否则换选择会错位
            Map<String, Object> scene = SCENARIOS.stream()
                    .filter(s -> r.getScenarioId() != null && r.getScenarioId().equals(s.get("id")))
                    .findFirst()
                    .orElse(null);
            if (scene != null) {
                item.put("options", scene.get("options"));
            }
            item.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().toString() : null);
            result.add(item);
            count++;
        }
        return result;
    }

    // ── 风格穿越 ──

    private static final String WHAT_IF_SYSTEM_PROMPT =
            "你是一位温暖的育儿风格观察者。你的任务是帮用户想象：如果面对同一个育儿场景时，换了一种风格去回应，会发生什么。\n\n" +
            "不要评判用户原先的选择「对」或「错」，只展示「另一种可能性」。\n\n" +
            "输出格式（严格遵守）：\n" +
            "返回一个严格的 JSON 对象：\n" +
            "{\n" +
            "  \"alternativeOutcome\": \"如果选择了另一种方式，孩子可能会如何反应、你可能会感受到什么——以第一人称温暖的叙事（150字内）\",\n" +
            "  \"keyInsight\": \"两种选择之间的核心差异——一句话点出（80字内）\",\n" +
            "  \"styleComparison\": \"两种选择分别体现了什么样的风格特质——用对比的方式描述（100字内）\"\n" +
            "}\n\n" +
            "重要：JSON 之后不要再有任何其他文字。JSON 必须是可解析的合法 JSON。";

    private static final String DEVELOPMENTAL_PERSPECTIVE_PROMPT =
            "你是一位儿童发展心理学专家，擅长皮亚杰认知发展理论。\n\n" +
            "用户刚做了一个育儿场景选择，现在想从「发展视角」理解这件事：孩子的大脑在这个年龄段能理解什么、不能理解什么，以及用户的选择为什么有效、或者为什么会遇到阻力。\n\n" +
            "要求：\n" +
            "1. 聚焦「孩子的认知发展阶段」，不要说教、不评判父母\n" +
            "2. 3-6 岁是前运算阶段（自我中心、象征思维、尚不能理解守恒和他人视角）；7-9 岁是具体运算阶段（逻辑萌芽、开始去自我中心、能理解规则的可逆性）\n" +
            "3. 用具体的认知特点解释孩子的行为，让家长有「恍然大悟」的感觉\n\n" +
            "输出格式（严格遵守）：\n" +
            "返回一个严格的 JSON 对象：\n" +
            "{\n" +
            "  \"insight\": \"从孩子认知发展阶段出发的 2-3 句洞察（120字内）\",\n" +
            "  \"microAction\": \"一句基于该视角的具体行动建议（30字内，可为空字符串）\"\n" +
            "}\n\n" +
            "重要：JSON 之后不要再有任何其他文字。JSON 必须是可解析的合法 JSON。";

    private static final String COMMUNICATIVE_PERSPECTIVE_PROMPT =
            "你是一位亲子沟通教练，精通 PET 父母效能训练（我信息）与非暴力沟通 NVC（观察-感受-需要-请求）。\n\n" +
            "用户刚做了一个育儿场景选择，现在想从「沟通视角」理解这件事：这句话怎么说才能说到孩子心里。\n\n" +
            "要求：\n" +
            "1. 聚焦「具体话术」，把用户选择的回应方式翻译成更有效的沟通句式\n" +
            "2. 运用「我信息」（描述行为 + 我的感受 + 影响）或 NVC 四步（观察-感受-需要-请求）\n" +
            "3. 不评判用户原来的说法，只展示「怎么表达更容易被孩子接收」\n\n" +
            "输出格式（严格遵守）：\n" +
            "返回一个严格的 JSON 对象：\n" +
            "{\n" +
            "  \"insight\": \"从沟通方法出发的 2-3 句洞察（120字内）\",\n" +
            "  \"microAction\": \"一句可以直接照搬的话术模板（40字内）\"\n" +
            "}\n\n" +
            "重要：JSON 之后不要再有任何其他文字。JSON 必须是可解析的合法 JSON。";

    /**
     * 风格穿越：用户选择一个历史场景，看看换一种选项会怎样。
     */
    public Map<String, Object> getWhatIf(Long userId, String scenarioId, int alternativeOption) {
        // 查找原始场景记录
        FmScenarioRecord record = scenarioRecordMapper.findByUserSince(userId, "2020-01-01 00:00:00")
                .stream()
                .filter(r -> r.getScenarioId().equals(scenarioId))
                .findFirst()
                .orElse(null);

        if (record == null) {
            throw new RuntimeException("未找到该场景的训练记录");
        }

        // 获取原始场景数据（从场景库）
        Map<String, Object> scene = SCENARIOS.stream()
                .filter(s -> scenarioId.equals(s.get("id")))
                .findFirst()
                .orElse(null);

        if (scene == null) {
            throw new RuntimeException("场景不存在: " + scenarioId);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, String>> options = (List<Map<String, String>>) scene.get("options");
        String chosenLabel = record.getSelectedOption() < options.size()
                ? options.get(record.getSelectedOption()).get("label") : "?";
        String chosenText = record.getSelectedOption() < options.size()
                ? options.get(record.getSelectedOption()).get("text") : "";
        String altLabel = alternativeOption < options.size()
                ? options.get(alternativeOption).get("label") : "?";
        String altText = alternativeOption < options.size()
                ? options.get(alternativeOption).get("text") : "";

        // 构建 AI prompt
        String title = (String) scene.get("title");
        String description = (String) scene.getOrDefault("description", "");
        String userMessage = String.format(
                "场景：%s\n描述：%s\n\n用户原来选了：%s. %s\n现在想看看如果选了：%s. %s 会怎样。",
                title, description, chosenLabel, chosenText, altLabel, altText);

        // 缓存键（跨用户共享——内容仅依赖场景+原选择+替代选择）
        String cacheKey = CacheConstants.SCENARIO_WHATIF_KEY + scenarioId + ":" + record.getSelectedOption() + ":" + alternativeOption;

        // 调用 AI（优先缓存）
        String aiResponse = null;
        try {
            String cached = redisCache.getCacheObject(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                aiResponse = cached;
            }
        } catch (Exception e) {
            log.warn("风格穿越缓存读取失败: {}", cacheKey, e);
        }

        if (aiResponse == null) {
            try {
                Map<String, Object> requestBody = new LinkedHashMap<>();
                requestBody.put("model", getEffectiveModel());
                requestBody.put("stream", false);
                List<Map<String, String>> messages = new ArrayList<>();
                messages.add(Map.of("role", "system", "content", WHAT_IF_SYSTEM_PROMPT));
                messages.add(Map.of("role", "user", "content", userMessage));
                requestBody.put("messages", messages);

                String jsonBody = objectMapper.writeValueAsString(requestBody);
                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(getEffectiveApiUrl()))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + getEffectiveApiKey())
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .timeout(java.time.Duration.ofSeconds(60))
                        .build();
                HttpResponse<String> httpResponse = sendWithRetry(httpRequest);
                JsonNode root = objectMapper.readTree(httpResponse.body());
                JsonNode choices = root.get("choices");
                aiResponse = choices != null && choices.size() > 0
                        ? choices.get(0).get("message").get("content").asText()
                        : "{}";

                // 仅 AI 成功时写缓存（兜底回退不缓存）
                try {
                    redisCache.setCacheObject(cacheKey, aiResponse, 7, TimeUnit.DAYS);
                } catch (Exception e) {
                    log.warn("风格穿越缓存写入失败: {}", cacheKey, e);
                }
            } catch (Exception e) {
                log.error("风格穿越 AI 调用失败", e);
                aiResponse = generateDefaultWhatIf(chosenLabel, chosenText, altLabel, altText);
            }
        }

        // 解析 JSON
        try {
            String jsonStr = aiResponse;
            int jsonStart = jsonStr.indexOf('{');
            int jsonEnd = jsonStr.lastIndexOf('}');
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonStr = jsonStr.substring(jsonStart, jsonEnd + 1);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> result = objectMapper.readValue(jsonStr, Map.class);
            return result;
        } catch (Exception e) {
            log.warn("风格穿越 JSON 解析失败", e);
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("alternativeOutcome", "如果选了" + altLabel + "——" + altText + "——故事可能会不一样。");
            fallback.put("keyInsight", "两种选择的差异在于" + chosenLabel + "和" + altLabel + "背后的育儿风格不同。");
            fallback.put("styleComparison", chosenLabel + "偏向于一种风格，而" + altLabel + "偏向于另一种。两种风格各有优势。");
            return fallback;
        }
    }

    /**
     * 换个视角：同一场景同一选择，用不同理论视角重新解读。
     */
    public Map<String, Object> getPerspective(Long userId, String scenarioId, String perspective) {
        // 校验视角 → 选择对应 prompt
        String prompt;
        if ("developmental".equals(perspective)) {
            prompt = DEVELOPMENTAL_PERSPECTIVE_PROMPT;
        } else if ("communicative".equals(perspective)) {
            prompt = COMMUNICATIVE_PERSPECTIVE_PROMPT;
        } else {
            throw new RuntimeException("不支持的视角: " + perspective);
        }

        // 查找用户最近一次该场景记录
        FmScenarioRecord record = scenarioRecordMapper.findByUserSince(userId, "2020-01-01 00:00:00")
                .stream()
                .filter(r -> scenarioId.equals(r.getScenarioId()))
                .findFirst()
                .orElse(null);

        if (record == null) {
            throw new RuntimeException("未找到该场景的训练记录");
        }

        // 获取原始场景数据（从场景库）
        Map<String, Object> scene = SCENARIOS.stream()
                .filter(s -> scenarioId.equals(s.get("id")))
                .findFirst()
                .orElse(null);

        if (scene == null) {
            throw new RuntimeException("场景不存在: " + scenarioId);
        }

        @SuppressWarnings("unchecked")
        List<Map<String, String>> options = (List<Map<String, String>>) scene.get("options");
        int selected = record.getSelectedOption();
        String chosenLabel = selected < options.size() ? options.get(selected).get("label") : "?";
        String chosenText = selected < options.size() ? options.get(selected).get("text") : "";

        // 构建 AI prompt（年龄阶段取自场景库本身，而非落库值——落库值可能因未传 childAge 而失真）
        String title = (String) scene.get("title");
        String description = (String) scene.getOrDefault("description", "");
        String ageStage = "7-9".equals(scene.get("ageBucket")) ? "7-9岁（具体运算阶段）" : "3-6岁（前运算阶段）";
        String userMessage = String.format(
                "孩子年龄阶段：%s\n场景：%s\n描述：%s\n\n用户选择了：%s. %s",
                ageStage, title, description, chosenLabel, chosenText);

        // 缓存键（跨用户共享——内容仅依赖场景+选择+视角）
        String cacheKey = CacheConstants.SCENARIO_PERSPECTIVE_KEY + scenarioId + ":" + selected + ":" + perspective;

        // 调用 AI（优先缓存）
        String aiResponse = null;
        try {
            String cached = redisCache.getCacheObject(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                aiResponse = cached;
            }
        } catch (Exception e) {
            log.warn("多视角缓存读取失败: {}", cacheKey, e);
        }

        if (aiResponse == null) {
            try {
                Map<String, Object> requestBody = new LinkedHashMap<>();
                requestBody.put("model", getEffectiveModel());
                requestBody.put("stream", false);
                List<Map<String, String>> messages = new ArrayList<>();
                messages.add(Map.of("role", "system", "content", prompt));
                messages.add(Map.of("role", "user", "content", userMessage));
                requestBody.put("messages", messages);

                String jsonBody = objectMapper.writeValueAsString(requestBody);
                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(getEffectiveApiUrl()))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + getEffectiveApiKey())
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .timeout(java.time.Duration.ofSeconds(60))
                        .build();
                HttpResponse<String> httpResponse = sendWithRetry(httpRequest);
                JsonNode root = objectMapper.readTree(httpResponse.body());
                JsonNode choices = root.get("choices");
                aiResponse = choices != null && choices.size() > 0
                        ? choices.get(0).get("message").get("content").asText()
                        : "{}";

                // 仅 AI 成功时写缓存（兜底回退不缓存）
                try {
                    redisCache.setCacheObject(cacheKey, aiResponse, 7, TimeUnit.DAYS);
                } catch (Exception e) {
                    log.warn("多视角缓存写入失败: {}", cacheKey, e);
                }
            } catch (Exception e) {
                log.error("多视角 AI 调用失败: perspective={}", perspective, e);
                aiResponse = generateDefaultPerspective(perspective);
            }
        }

        // 解析 JSON
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("perspective", perspective);
        try {
            String jsonStr = aiResponse;
            int jsonStart = jsonStr.indexOf('{');
            int jsonEnd = jsonStr.lastIndexOf('}');
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                jsonStr = jsonStr.substring(jsonStart, jsonEnd + 1);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(jsonStr, Map.class);
            result.put("insight", parsed.getOrDefault("insight", ""));
            result.put("microAction", parsed.getOrDefault("microAction", ""));
        } catch (Exception e) {
            log.warn("多视角 JSON 解析失败: perspective={}", perspective, e);
            result.put("insight", "换个角度看，也许会有新的发现。");
            result.put("microAction", "");
        }
        return result;
    }

    private String generateDefaultPerspective(String perspective) {
        if ("developmental".equals(perspective)) {
            return "{\"insight\":\"孩子当下的反应，可能更多来自这个年龄段的认知特点，而不是故意对抗。试着从他的发展阶段理解这次互动。\",\"microAction\":\"下次遇到类似情况，先蹲下来，用他听得懂的方式解释一遍。\"}";
        }
        return "{\"insight\":\"同样一句话，换个说法会让孩子更容易接收。试着先说出你看到的，再说出你的感受。\",\"microAction\":\"把指责换成「我」开头：我看到……我有点担心……\"}";
    }

    private String generateDefaultWhatIf(String chosenLabel, String chosenText,
                                          String altLabel, String altText) {
        return String.format(
                "{\"alternativeOutcome\":\"如果选了%s——%s——你可能会发现孩子先感受到被理解之后再和你一起想办法。\",\"keyInsight\":\"%s和%s的核心差异在于先建立连接还是先给出边界。\",\"styleComparison\":\"%s偏向高控制风格，%s更接近高回应的温暖风格。\"}",
                altLabel, altText, chosenLabel, altLabel, chosenLabel, altLabel);
    }
}
