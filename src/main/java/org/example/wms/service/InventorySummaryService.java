package org.example.wms.service;

import org.example.wms.entity.InventorySummary;
import org.example.wms.dto.StorageQueryDto;
import org.example.wms.vo.InventoryDetailVO;

import java.util.List;

public interface InventorySummaryService {
    int insert(InventorySummary record);
    int insertSelective(InventorySummary record);
    InventorySummary selectByPrimaryKey(Long id);
    InventorySummary selectBySkuId(Long skuId);
    int updateByPrimaryKeySelective(InventorySummary record);
    int updateByPrimaryKey(InventorySummary record);
    int deleteByPrimaryKey(Long id);
    List<InventorySummary> selectAll();
    List<InventorySummary> selectByCondition(InventorySummary condition);
    
    /**
     * 导出库存数据为Excel文件
     * @param condition 查询条件
     * @return Excel文件的字节数组
     */
    byte[] exportInventoryData(InventorySummary condition);
    
    /**
     * 获取库存详情，支持多级展开
     * @param queryDto 查询条件
     * @return 库存详情列表
     */
    List<InventoryDetailVO> getInventoryDetails(StorageQueryDto queryDto);
    
    /**
     * 导出库存详情为Excel文件
     * @param queryDto 查询条件
     * @return Excel文件的字节数组
     */
    byte[] exportInventoryDetails(StorageQueryDto queryDto);
}
