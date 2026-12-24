package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.WarehouseRack;
import java.util.List;

@Mapper
public interface WarehouseRackMapper {
    int insert(WarehouseRack record);

    int insertSelective(WarehouseRack record);

    WarehouseRack selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(WarehouseRack record);

    int updateByPrimaryKey(WarehouseRack record);

    int deleteByPrimaryKey(Long id);

    List<WarehouseRack> selectAll();

    List<WarehouseRack> selectByCondition(WarehouseRack condition);

    List<WarehouseRack> selectByWarehouseId(Long warehouseId);

    List<WarehouseRack> selectByZoneId(Long zoneId);
}
