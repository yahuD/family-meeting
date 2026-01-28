package com.ruoyi.app.service.impl;

import java.util.List;
import com.ruoyi.app.domain.FmTodo;
import com.ruoyi.app.mapper.FmTodoMapper;
import com.ruoyi.app.service.IFmTodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 待办事项Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-01-28
 */
@Service
public class FmTodoServiceImpl implements IFmTodoService
{
    @Autowired
    private FmTodoMapper fmTodoMapper;

    /**
     * 查询待办事项
     * 
     * @param id 待办事项主键
     * @return 待办事项
     */
    @Override
    public FmTodo selectFmTodoById(Long id)
    {
        return fmTodoMapper.selectFmTodoById(id);
    }

    /**
     * 查询待办事项列表
     * 
     * @param fmTodo 待办事项
     * @return 待办事项集合
     */
    @Override
    public List<FmTodo> selectFmTodoList(FmTodo fmTodo)
    {
        return fmTodoMapper.selectFmTodoList(fmTodo);
    }

    /**
     * 新增待办事项
     * 
     * @param fmTodo 待办事项
     * @return 结果
     */
    @Override
    public int insertFmTodo(FmTodo fmTodo)
    {
        return fmTodoMapper.insertFmTodo(fmTodo);
    }

    /**
     * 修改待办事项
     * 
     * @param fmTodo 待办事项
     * @return 结果
     */
    @Override
    public int updateFmTodo(FmTodo fmTodo)
    {
        return fmTodoMapper.updateFmTodo(fmTodo);
    }

    /**
     * 删除待办事项
     * 
     * @param id 待办事项主键
     * @return 结果
     */
    @Override
    public int deleteFmTodoById(Long id)
    {
        return fmTodoMapper.deleteFmTodoById(id);
    }

    /**
     * 批量删除待办事项
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    @Override
    public int deleteFmTodoByIds(Long[] ids)
    {
        return fmTodoMapper.deleteFmTodoByIds(ids);
    }

    /**
     * 根据家庭ID查询待办事项
     * 
     * @param familyId 家庭ID
     * @return 待办事项列表
     */
    @Override
    public List<FmTodo> selectFmTodoByFamilyId(Long familyId)
    {
        return fmTodoMapper.selectFmTodoByFamilyId(familyId);
    }

    /**
     * 根据会议ID查询待办事项
     * 
     * @param meetingId 会议ID
     * @return 待办事项列表
     */
    @Override
    public List<FmTodo> selectFmTodoByMeetingId(Long meetingId)
    {
        return fmTodoMapper.selectFmTodoByMeetingId(meetingId);
    }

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
    @Override
    public FmTodo createTodo(Long familyId, String title, String assignee, String deadline, String priority, Long meetingId)
    {
        FmTodo todo = new FmTodo();
        todo.setFamilyId(familyId);
        todo.setTitle(title);
        todo.setAssignee(assignee);
        todo.setDeadline(deadline);
        todo.setPriority(priority != null ? priority : "medium");
        todo.setStatus("pending");
        todo.setMeetingId(meetingId);
        
        int result = insertFmTodo(todo);
        if (result > 0) {
            return todo;
        }
        
        return null;
    }
}