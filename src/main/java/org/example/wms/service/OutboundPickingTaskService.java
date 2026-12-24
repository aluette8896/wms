package org.example.wms.service;

import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface OutboundPickingTaskService {
    int insert(OutboundPickingTask record);
    int insertSelective(OutboundPickingTask record);
    OutboundPickingTask selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(OutboundPickingTask record);
    int updateByPrimaryKey(OutboundPickingTask record);
    int deleteByPrimaryKey(Long id);
    List<OutboundPickingTask> selectAll();
    List<OutboundPickingTask> selectByOutboundId(Long outboundId);
    List<OutboundPickingTask> selectByCondition(OutboundPickingTask condition);
    
    /**
     * 分页查询拣货任务
     * @param condition 查询条件
     * @param pageRequest 分页请求
     * @return 分页结果
     */
    PageResult<OutboundPickingTask> selectPage(OutboundPickingTask condition, PageRequest pageRequest);
    
    /**
     * 按任务状态查询拣货任务
     * @param taskStatus 任务状态
     * @return 拣货任务列表
     */
    List<OutboundPickingTask> selectByTaskStatus(Boolean taskStatus);
    
    /**
     * 取消拣货任务
     * @param taskId 任务ID
     * @return 影响行数
     */
    int cancelPickingTask(Long taskId);
}
