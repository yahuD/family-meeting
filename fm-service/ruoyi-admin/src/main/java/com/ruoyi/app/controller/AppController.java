package com.ruoyi.app.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.app.domain.FmUser;
import com.ruoyi.app.domain.FmGreetingCard;
import com.ruoyi.app.domain.LoginAppUser;
import com.ruoyi.app.domain.FmFamily;
import com.ruoyi.app.domain.FmFamilyMember;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.app.utils.SecurityUtils;
import com.ruoyi.app.service.AppLoginService;
import com.ruoyi.app.service.IFmGreetingCardService;
import com.ruoyi.app.service.IFmFamilyService;
import com.ruoyi.app.service.IFmFamilyMemberService;
import com.ruoyi.app.service.IFmFamilyValuesHistoryService;
import com.ruoyi.app.service.IFmMeetingService;
import com.ruoyi.app.service.IFmMeetingTopicService;
import com.ruoyi.app.service.IFmTodoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录验证
 *
 * @author ruoyi
 */
@Api("APP登录管理")
@RestController
@RequestMapping("/app")
public class AppController extends BaseController {
    @Autowired
    private AppLoginService appLoginService;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private IFmGreetingCardService fmGreetingCardService;
    @Autowired
    private IFmFamilyService fmFamilyService;
    @Autowired
    private IFmFamilyMemberService fmFamilyMemberService;
    @Autowired
    private IFmFamilyValuesHistoryService fmFamilyValuesHistoryService;
    @Autowired
    private IFmMeetingService fmMeetingService;
    @Autowired
    private IFmMeetingTopicService fmMeetingTopicService;
    @Autowired
    private IFmTodoService fmTodoService;


    @ApiOperation("微信小程序登录")
    @GetMapping("/login")
    public AjaxResult login(@RequestParam(value="code") String code){
        AjaxResult ajax = AjaxResult.success();
        // 生成令牌
        LoginAppUser loginAppUser = appLoginService.login(code);
        ajax.put(Constants.TOKEN, loginAppUser.getToken());
        ajax.put("userInfo", loginAppUser.getAppUser());
        return ajax;
    }



    @ApiOperation("根据token获取用户信息")
    @GetMapping("/userInfo")
    @Anonymous
    public AjaxResult userInfo() {
        FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
        AjaxResult ajax = AjaxResult.success();
        ajax.put("fmUser", fmUser);
        return ajax;
    }

    @ApiOperation("获取问候卡片数据")
    @PostMapping("/getGreetingCard")
    public AjaxResult getGreetingCard() {
        FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
        FmGreetingCard greetingCard = fmGreetingCardService.selectGreetingCardByUserId(fmUser.getUserId());
        
        AjaxResult ajax = AjaxResult.success();
        if (greetingCard != null) {
            // 生成问候语
            String greeting = getGreetingByTime();
            ajax.put("hasData", true);
            ajax.put("greeting", greeting);
            ajax.put("familyName", greetingCard.getFamilyName());
            ajax.put("nextMeeting", greetingCard.getNextMeeting());
            ajax.put("meetingCount", greetingCard.getMeetingCount());
        } else {
            // 无数据时返回提示
            ajax.put("hasData", false);
            ajax.put("message", "快来组织您的第一次家庭会议吧");
        }
        return ajax;
    }

    /**
     * 根据当前时间生成问候语
     * @return 问候语
     */
    private String getGreetingByTime() {
        int hour = java.time.LocalDateTime.now().getHour();
        if (hour >= 6 && hour < 12) {
            return "早上好";
        } else if (hour >= 12 && hour < 18) {
            return "下午好";
        } else {
            return "晚上好";
        }
    }

    @ApiOperation("创建家庭")
    @PostMapping("/createFamily")
    public AjaxResult createFamily(@RequestBody Map<String, Object> request) {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();

            // 解析请求数据
            String familyName = (String) request.get("familyName");
            String sign = (String) request.get("sign");
            List<Map<String, Object>> memberList = (List<Map<String, Object>>) request.get("members");
            int selectedMemberIndex = (int) request.get("selectedMemberIndex");

            // 创建家庭信息
            FmFamily fmFamily = new FmFamily();
            fmFamily.setName(familyName);
            fmFamily.setSign(sign);
            fmFamily.setCreateBy(userId.toString());
            fmFamily.setUpdateBy(userId.toString());

            // 转换家庭成员
            List<FmFamilyMember> members = new java.util.ArrayList<>();
            for (Map<String, Object> memberMap : memberList) {
                FmFamilyMember member = new FmFamilyMember();
                member.setName((String) memberMap.get("name"));
                member.setRole((String) memberMap.get("role"));
                member.setAvatarColor((String) memberMap.get("color"));
                member.setAvatarText((String) memberMap.get("avatarText"));
                members.add(member);
            }

            // 创建家庭并添加成员
            int result = fmFamilyService.createFamilyWithMembers(fmFamily, members, selectedMemberIndex, userId);

            if (result > 0) {
                // 查询创建的家庭信息
                FmFamily createdFamily = fmFamilyService.selectFmFamilyByUserId(userId);
                List<FmFamilyMember> createdMembers = fmFamilyMemberService.selectFmFamilyMemberByFamilyId(createdFamily.getId());

                AjaxResult ajax = AjaxResult.success("家庭创建成功");
                ajax.put("family", createdFamily);
                ajax.put("members", createdMembers);
                return ajax;
            } else {
                return AjaxResult.error("家庭创建失败");
            }
        } catch (Exception e) {
            logger.error("创建家庭失败", e);
            return AjaxResult.error("创建家庭失败: " + e.getMessage());
        }
    }

    @ApiOperation("获取当前家庭信息")
    @GetMapping("/getCurrentFamily")
    public AjaxResult getCurrentFamily() {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();

            // 查询家庭信息
            FmFamily family = fmFamilyService.selectFmFamilyByUserId(userId);

            if (family != null) {
                // 查询家庭成员
                List<FmFamilyMember> members = fmFamilyMemberService.selectFmFamilyMemberByFamilyId(family.getId());

                AjaxResult ajax = AjaxResult.success();
                ajax.put("family", family);
                ajax.put("members", members);
                return ajax;
            } else {
                return AjaxResult.success("未找到家庭信息").put("family", null).put("members", null);
            }
        } catch (Exception e) {
            logger.error("获取家庭信息失败", e);
            return AjaxResult.error("获取家庭信息失败: " + e.getMessage());
        }
    }

    @ApiOperation("更新家庭价值观")
    @PostMapping("/updateFamilyValues")
    public AjaxResult updateFamilyValues(@RequestBody Map<String, Object> request) {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();

            // 解析请求数据
            String sign = (String) request.get("sign");

            // 查询家庭信息
            FmFamily family = fmFamilyService.selectFmFamilyByUserId(userId);

            if (family != null) {
                // 记录旧价值观
                String oldSign = family.getSign();

                // 更新家庭价值观
                family.setSign(sign);
                family.setUpdateBy(userId.toString());
                int result = fmFamilyService.updateFmFamilySign(family);

                if (result > 0) {
                    // 记录价值观变更历史
                    fmFamilyValuesHistoryService.recordValuesChange(family.getId(), oldSign, sign, userId);

                    return AjaxResult.success("家庭价值观更新成功").put("family", family);
                } else {
                    return AjaxResult.error("家庭价值观更新失败");
                }
            } else {
                return AjaxResult.error("未找到家庭信息");
            }
        } catch (Exception e) {
            logger.error("更新家庭价值观失败", e);
            return AjaxResult.error("更新家庭价值观失败: " + e.getMessage());
        }
    }

    @ApiOperation("获取智能推荐议题")
    @PostMapping("/getRecommendedTopics")
    public AjaxResult getRecommendedTopics(@RequestBody Map<String, Object> request) {
        try {
            Integer childAge = request.get("childAge") != null ? (Integer) request.get("childAge") : null;
            Integer limit = request.get("limit") != null ? (Integer) request.get("limit") : 5;
            
            List<Map<String, Object>> topics = new ArrayList<>();
            List<com.ruoyi.app.domain.FmMeetingTopic> recommendedTopics = fmMeetingTopicService.getRecommendedTopics(childAge, limit);
            
            for (com.ruoyi.app.domain.FmMeetingTopic topic : recommendedTopics) {
                Map<String, Object> topicMap = new HashMap<>();
                topicMap.put("id", topic.getId());
                topicMap.put("title", topic.getTitle());
                topicMap.put("icon", topic.getIcon());
                topicMap.put("category", topic.getCategory());
                topicMap.put("isHot", topic.getIsHot() != null && topic.getIsHot() == 1);
                topicMap.put("likeCount", topic.getLikeCount());
                topicMap.put("usageCount", topic.getUsageCount());
                topics.add(topicMap);
            }
            
            return AjaxResult.success().put("data", topics);
        } catch (Exception e) {
            logger.error("获取推荐议题失败", e);
            return AjaxResult.error("获取推荐议题失败: " + e.getMessage());
        }
    }

    @ApiOperation("创建待办事项")
    @PostMapping("/createTodo")
    public AjaxResult createTodo(@RequestBody Map<String, Object> request) {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();
            
            // 查询家庭信息
            com.ruoyi.app.domain.FmFamily family = fmFamilyService.selectFmFamilyByUserId(userId);
            if (family == null) {
                return AjaxResult.error("未找到家庭信息");
            }
            
            String title = (String) request.get("title");
            String assignee = (String) request.get("assignee");
            String deadline = (String) request.get("deadline");
            String priority = (String) request.get("priority");
            Long meetingId = request.get("meetingId") != null ? Long.valueOf(request.get("meetingId").toString()) : null;
            
            if (title == null || title.trim().isEmpty()) {
                return AjaxResult.error("标题不能为空");
            }
            
            com.ruoyi.app.domain.FmTodo todo = fmTodoService.createTodo(family.getId(), title, assignee, deadline, priority, meetingId);
            if (todo != null) {
                Map<String, Object> todoMap = new HashMap<>();
                todoMap.put("id", todo.getId());
                todoMap.put("title", todo.getTitle());
                todoMap.put("assignee", todo.getAssignee());
                todoMap.put("deadline", todo.getDeadline());
                todoMap.put("status", todo.getStatus());
                todoMap.put("priority", todo.getPriority());
                todoMap.put("meetingId", todo.getMeetingId());
                
                return AjaxResult.success().put("data", todoMap);
            } else {
                return AjaxResult.error("创建待办事项失败");
            }
        } catch (Exception e) {
            logger.error("创建待办事项失败", e);
            return AjaxResult.error("创建待办事项失败: " + e.getMessage());
        }
    }

    @ApiOperation("删除待办事项")
    @PostMapping("/deleteTodo")
    public AjaxResult deleteTodo(@RequestBody Map<String, Object> request) {
        try {
            Long id = Long.valueOf(request.get("id").toString());
            
            int result = fmTodoService.deleteFmTodoById(id);
            if (result > 0) {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("id", id);
                return AjaxResult.success().put("data", resultMap);
            } else {
                return AjaxResult.error("删除待办事项失败");
            }
        } catch (Exception e) {
            logger.error("删除待办事项失败", e);
            return AjaxResult.error("删除待办事项失败: " + e.getMessage());
        }
    }

    @ApiOperation("获取待办事项列表")
    @PostMapping("/getTodos")
    public AjaxResult getTodos() {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();
            
            // 查询家庭信息
            com.ruoyi.app.domain.FmFamily family = fmFamilyService.selectFmFamilyByUserId(userId);
            if (family == null) {
                return AjaxResult.success().put("data", new ArrayList<>());
            }
            
            List<com.ruoyi.app.domain.FmTodo> todos = fmTodoService.selectFmTodoByFamilyId(family.getId());
            List<Map<String, Object>> todoList = new ArrayList<>();
            
            for (com.ruoyi.app.domain.FmTodo todo : todos) {
                Map<String, Object> todoMap = new HashMap<>();
                todoMap.put("id", todo.getId());
                todoMap.put("title", todo.getTitle());
                todoMap.put("assignee", todo.getAssignee());
                todoMap.put("deadline", todo.getDeadline());
                todoMap.put("status", todo.getStatus());
                todoMap.put("priority", todo.getPriority());
                todoMap.put("meetingId", todo.getMeetingId());
                todoList.add(todoMap);
            }
            
            return AjaxResult.success().put("data", todoList);
        } catch (Exception e) {
            logger.error("获取待办事项失败", e);
            return AjaxResult.error("获取待办事项失败: " + e.getMessage());
        }
    }

    @ApiOperation("创建会议")
    @PostMapping("/createMeeting")
    public AjaxResult createMeeting(@RequestBody Map<String, Object> request) {
        try {
            FmUser fmUser = SecurityUtils.getLoginAppUser().getAppUser();
            Long userId = fmUser.getUserId();
            
            // 查询家庭信息
            com.ruoyi.app.domain.FmFamily family = fmFamilyService.selectFmFamilyByUserId(userId);
            if (family == null) {
                return AjaxResult.error("未找到家庭信息");
            }
            
            String title = (String) request.get("title");
            String date = (String) request.get("date");
            String time = (String) request.get("time");
            String location = (String) request.get("location");
            String members = request.get("members") != null ? request.get("members").toString() : "[]";
            String topics = request.get("topics") != null ? request.get("topics").toString() : "[]";
            String decisions = request.get("decisions") != null ? request.get("decisions").toString() : "[]";
            String inspirations = request.get("inspirations") != null ? request.get("inspirations").toString() : "[]";
            String duration = (String) request.get("duration");
            
            if (title == null || title.trim().isEmpty()) {
                return AjaxResult.error("会议标题不能为空");
            }
            
            com.ruoyi.app.domain.FmMeeting meeting = fmMeetingService.createMeeting(
                family.getId(),
                title,
                date != null ? date : java.time.LocalDate.now().toString(),
                time != null ? time : java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),
                location != null ? location : "家中",
                members,
                topics,
                decisions,
                inspirations,
                duration
            );
            
            if (meeting != null) {
                Map<String, Object> meetingMap = new HashMap<>();
                meetingMap.put("id", meeting.getId());
                meetingMap.put("title", meeting.getTitle());
                meetingMap.put("date", meeting.getDate());
                meetingMap.put("time", meeting.getTime());
                meetingMap.put("location", meeting.getLocation());
                meetingMap.put("duration", meeting.getDuration());
                meetingMap.put("status", meeting.getStatus());
                meetingMap.put("members", meeting.getMembers());
                meetingMap.put("topics", meeting.getTopics());
                meetingMap.put("decisions", meeting.getDecisions());
                meetingMap.put("inspirations", meeting.getInspirations());
                
                return AjaxResult.success().put("data", meetingMap);
            } else {
                return AjaxResult.error("创建会议失败");
            }
        } catch (Exception e) {
            logger.error("创建会议失败", e);
            return AjaxResult.error("创建会议失败: " + e.getMessage());
        }
    }
}

