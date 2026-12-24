package org.example.wms.service;

import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.vo.InboundReceivingTaskVO;

import java.util.List;

public interface InboundReceivingTaskService {
    int insert(InboundReceivingTask record);

    int insertSelective(InboundReceivingTask record);

    InboundReceivingTask selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(InboundReceivingTask record);

    int updateByPrimaryKey(InboundReceivingTask record);

    int deleteByPrimaryKey(Long id);

    List<InboundReceivingTask> selectAll();

    List<InboundReceivingTask> selectByInboundId(Long inboundId);

    List<InboundReceivingTask> selectByCondition(InboundReceivingTask condition);

    /**
     * 分页查询收货任务
     * 
     * @param condition   查询条件
     * @param pageRequest 分页请求
     * @return 分页结果
     */
    PageResult<InboundReceivingTask> selectPage(InboundReceivingTask condition, PageRequest pageRequest);

    /**
     * 按状态查询收货任务
     * 
     * @param taskStatus 任务状态
     * @return 收货任务列表
     */
    List<InboundReceivingTask> selectByTaskStatus(Byte taskStatus);

    List<InboundReceivingTaskVO> selectAllWithDetails();
}
