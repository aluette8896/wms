package org.example.wms.service.impl;

import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.mapper.InboundReceivingTaskMapper;
import org.example.wms.service.InboundReceivingTaskService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.vo.InboundReceivingTaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InboundReceivingTaskServiceImpl implements InboundReceivingTaskService {

    @Autowired
    private InboundReceivingTaskMapper inboundReceivingTaskMapper;

    @Override
    public int insert(InboundReceivingTask record) {
        return inboundReceivingTaskMapper.insert(record);
    }

    @Override
    public int insertSelective(InboundReceivingTask record) {
        return inboundReceivingTaskMapper.insertSelective(record);
    }

    @Override
    public InboundReceivingTask selectByPrimaryKey(Long id) {
        return inboundReceivingTaskMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(InboundReceivingTask record) {
        return inboundReceivingTaskMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(InboundReceivingTask record) {
        return inboundReceivingTaskMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return inboundReceivingTaskMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<InboundReceivingTask> selectAll() {
        return inboundReceivingTaskMapper.selectAll();
    }

    @Override
    public List<InboundReceivingTask> selectByInboundId(Long inboundId) {
        return inboundReceivingTaskMapper.selectByInboundId(inboundId);
    }

    @Override
    public List<InboundReceivingTask> selectByCondition(InboundReceivingTask condition) {
        return inboundReceivingTaskMapper.selectByCondition(condition);
    }

    @Override
    public PageResult<InboundReceivingTask> selectPage(InboundReceivingTask condition, PageRequest pageRequest) {
        List<InboundReceivingTask> list = inboundReceivingTaskMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public List<InboundReceivingTask> selectByTaskStatus(Byte taskStatus) {
        InboundReceivingTask condition = new InboundReceivingTask();
        condition.setTaskStatus(taskStatus);
        return inboundReceivingTaskMapper.selectByCondition(condition);
    }

    @Override
    public List<InboundReceivingTaskVO> selectAllWithDetails() {
        return inboundReceivingTaskMapper.selectAllWithDetails();
    }
}
