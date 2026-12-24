package org.example.wms.service;

import org.example.wms.entity.ReceivingRecord;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface ReceivingRecordService {
    ReceivingRecord getById(Long id);

    List<ReceivingRecord> getAll();

    List<ReceivingRecord> getByReceivingTaskId(Long receivingTaskId);

    List<ReceivingRecord> getByInboundId(Long inboundId);

    PageResult<ReceivingRecord> getPage(ReceivingRecord condition, PageRequest pageRequest);

    int insert(ReceivingRecord record);

    int update(ReceivingRecord record);

    int delete(Long id);
}
