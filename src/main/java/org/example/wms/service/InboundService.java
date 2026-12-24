package org.example.wms.service;

import org.example.wms.dto.InboundDTO;
import org.example.wms.entity.Inbound;
import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.vo.InboundVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface InboundService {
    Inbound getById(Long id);

    List<Inbound> getAll();

    PageResult<Inbound> getPage(Inbound condition, PageRequest pageRequest);

    int insert(InboundDTO inboundDTO);

    int update(Inbound record);

    int delete(Long id);

    int confirmInbound(Long inboundId);

    int cancelInbound(Long inboundId);

    List<InboundReceivingTask> generateReceivingTask(Long inboundId);

    int completeReceivingTask(org.example.wms.dto.CompleteTaskDTO completeTaskDTO);

    int cancelReceivingTask(Long taskId);

    List<InboundVO> selectAllWithDetails();
}
