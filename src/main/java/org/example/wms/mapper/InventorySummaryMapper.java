package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.InventorySummary;

import java.util.List;

@Mapper
public interface InventorySummaryMapper {
    int insert(InventorySummary record);

    int insertSelective(InventorySummary record);

    InventorySummary selectByPrimaryKey(Long id);

    InventorySummary selectBySkuId(Long skuId);

    int updateByPrimaryKeySelective(InventorySummary record);

    int updateByPrimaryKey(InventorySummary record);

    int deleteByPrimaryKey(Long id);

    List<InventorySummary> selectAll();

    List<InventorySummary> selectByCondition(InventorySummary condition);
}