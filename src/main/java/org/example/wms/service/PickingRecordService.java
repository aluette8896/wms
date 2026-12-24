package org.example.wms.service;

import org.example.wms.entity.PickingRecord;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface PickingRecordService {
    PickingRecord getById(Long id);
    
    List<PickingRecord> getAll();
    
    List<PickingRecord> getByPickingTaskId(Long pickingTaskId);
    
    List<PickingRecord> getByOutboundId(Long outboundId);
    
    PageResult<PickingRecord> getPage(PickingRecord condition, PageRequest pageRequest);
    
    int insert(PickingRecord record);
    
    int update(PickingRecord record);
    
    int delete(Long id);
}
