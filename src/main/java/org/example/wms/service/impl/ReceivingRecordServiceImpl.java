package org.example.wms.service.impl;

import org.example.wms.entity.ReceivingRecord;
import org.example.wms.mapper.ReceivingRecordMapper;
import org.example.wms.service.ReceivingRecordService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReceivingRecordServiceImpl implements ReceivingRecordService {

    @Autowired
    private ReceivingRecordMapper receivingRecordMapper;

    @Override
    public ReceivingRecord getById(Long id) {
        return receivingRecordMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<ReceivingRecord> getAll() {
        return receivingRecordMapper.selectAll();
    }

    @Override
    public List<ReceivingRecord> getByReceivingTaskId(Long receivingTaskId) {
        return receivingRecordMapper.selectByReceivingTaskId(receivingTaskId);
    }

    @Override
    public List<ReceivingRecord> getByInboundId(Long inboundId) {
        return receivingRecordMapper.selectByInboundId(inboundId);
    }

    @Override
    public PageResult<ReceivingRecord> getPage(ReceivingRecord condition, PageRequest pageRequest) {
        List<ReceivingRecord> list = receivingRecordMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(ReceivingRecord record) {
        return receivingRecordMapper.insert(record);
    }

    @Override
    public int update(ReceivingRecord record) {
        return receivingRecordMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return receivingRecordMapper.deleteByPrimaryKey(id);
    }
}
