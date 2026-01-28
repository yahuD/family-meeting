package com.ruoyi.app.service;

import java.util.List;
import com.ruoyi.app.domain.FmTodo;

/**
 * 待办事项Service接口
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
public interface IFmTodoService
{
    /**
     * 查询待办事项
     * 
     * @param id 待办事项主键
     * @return 待办事项
     */
    public FmTodo selectFmTodoById(Long id);

    /**
     * 查询待办事项列表
     * 
     * @param fmTodo 待办事项
     * @return 待办事项集合
     */
    public List<FmTodo> selectFmTodoList(FmTodo fmTodo);

    /**
     * 新增待办事项
     * 
     * @param fmTodo 待办事项
     * @return 结果
     */
    public int insertFmTodo(FmTodo fmTodo);

    /**
     * 修改待办事项
     * 
     * @param fmTodo 待办事项
     * @return 结果
     */
    public int updateFmTodo(FmTodo fmTodo);

    /**
     * 删除待办事项
     * 
     * @param id 待办事项主键
     * @return 结果
     */
    public int deleteFmTodoById(Long id);

    /**
     * 批量删除待办事项
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteFmTodoByIds(Long[] ids);

    /**
     * 根据家庭ID查询待办事项
     * 
     * @param familyId 家庭ID
     * @return 待办事项列表
     */
    public List<FmTodo> selectFmTodoByFamilyId(Long familyId);

    /**
     * 根据会议ID查询待办事项
     * 
     * @param meetingId 会议ID
     * @return 待办事项列表
     */
    public List<FmTodo> selectFmTodoByMeetingId(Long meetingId);

    /**
     * 创建待办事项（从会议决议）
     * 
     * @param familyId 家庭ID
     * @param title 标题
     * @param assignee 负责人
     * @param deadline 截止时间
     * @param priority 优先级
     * @param meetingId 关联会议ID
     * @return 待办事项
     */
    public FmTodo createTodo(Long familyId, String title, String assignee, String deadline, String priority, Long meetingId);
}