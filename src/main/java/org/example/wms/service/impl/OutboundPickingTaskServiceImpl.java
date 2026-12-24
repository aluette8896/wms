package org.example.wms.service.impl;

import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.mapper.OutboundPickingTaskMapper;
import org.example.wms.service.OutboundPickingTaskService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OutboundPickingTaskServiceImpl implements OutboundPickingTaskService {

    @Autowired
    private OutboundPickingTaskMapper outboundPickingTaskMapper;

    @Override
    public int insert(OutboundPickingTask record) {
        return outboundPickingTaskMapper.insert(record);
    }

    @Override
    public int insertSelective(OutboundPickingTask record) {
        return outboundPickingTaskMapper.insertSelective(record);
    }

    @Override
    public OutboundPickingTask selectByPrimaryKey(Long id) {
        return outboundPickingTaskMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(OutboundPickingTask record) {
        return outboundPickingTaskMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(OutboundPickingTask record) {
        return outboundPickingTaskMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return outboundPickingTaskMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<OutboundPickingTask> selectAll() {
        return outboundPickingTaskMapper.selectAll();
    }

    @Override
    public List<OutboundPickingTask> selectByOutboundId(Long outboundId) {
        return outboundPickingTaskMapper.selectByOutboundId(outboundId);
    }

    @Override
    public List<OutboundPickingTask> selectByCondition(OutboundPickingTask condition) {
        return outboundPickingTaskMapper.selectByCondition(condition);
    }

    @Override
    public PageResult<OutboundPickingTask> selectPage(OutboundPickingTask condition, PageRequest pageRequest) {
        List<OutboundPickingTask> list = outboundPickingTaskMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public List<OutboundPickingTask> selectByTaskStatus(Boolean taskStatus) {
        OutboundPickingTask condition = new OutboundPickingTask();
        condition.setTaskStatus(taskStatus);
        return outboundPickingTaskMapper.selectByCondition(condition);
    }

    @Override
    @Transactional
    public int cancelPickingTask(Long taskId) {
        OutboundPickingTask task = outboundPickingTaskMapper.selectByPrimaryKey(taskId);
        if (task == null || task.getTaskStatus()) {
            return 0;
        }

        // 更新任务状态为已取消
        task.setTaskStatus(true);
        return outboundPickingTaskMapper.updateByPrimaryKeySelective(task);
    }
}
