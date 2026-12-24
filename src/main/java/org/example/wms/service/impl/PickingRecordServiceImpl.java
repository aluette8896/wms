package org.example.wms.service.impl;

import org.example.wms.entity.PickingRecord;
import org.example.wms.mapper.PickingRecordMapper;
import org.example.wms.service.PickingRecordService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PickingRecordServiceImpl implements PickingRecordService {

    @Autowired
    private PickingRecordMapper pickingRecordMapper;

    @Override
    public PickingRecord getById(Long id) {
        return pickingRecordMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<PickingRecord> getAll() {
        return pickingRecordMapper.selectAll();
    }

    @Override
    public List<PickingRecord> getByPickingTaskId(Long pickingTaskId) {
        return pickingRecordMapper.selectByPickingTaskId(pickingTaskId);
    }

    @Override
    public List<PickingRecord> getByOutboundId(Long outboundId) {
        return pickingRecordMapper.selectByOutboundId(outboundId);
    }

    @Override
    public PageResult<PickingRecord> getPage(PickingRecord condition, PageRequest pageRequest) {
        List<PickingRecord> list = pickingRecordMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(PickingRecord record) {
        return pickingRecordMapper.insert(record);
    }

    @Override
    public int update(PickingRecord record) {
        return pickingRecordMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return pickingRecordMapper.deleteByPrimaryKey(id);
    }
}
