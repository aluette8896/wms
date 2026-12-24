package org.example.wms.service;

import org.example.wms.dto.OutboundDTO;
import org.example.wms.entity.Outbound;
import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.vo.OutboundVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface OutboundService {
    Outbound getById(Long id);

    Outbound getByNo(String outboundNo);

    List<Outbound> getAll();

    PageResult<Outbound> getPage(Outbound condition, PageRequest pageRequest);

    int insert(OutboundDTO outboundDTO);

    int update(Outbound record);

    int delete(Long id);

    int confirmOutbound(Long outboundId);

    int cancelOutbound(Long outboundId);

    List<OutboundPickingTask> generatePickingTask(Long outboundId);

    int completePickingTask(Long taskId);

    List<OutboundVO> selectAllWithDetails();
}
