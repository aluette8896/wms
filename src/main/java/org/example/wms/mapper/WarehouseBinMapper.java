package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.WarehouseBin;
import java.util.List;

@Mapper
public interface WarehouseBinMapper {
    int insert(WarehouseBin record);

    int insertSelective(WarehouseBin record);

    WarehouseBin selectByPrimaryKey(Long id);

    WarehouseBin selectByCode(String code);

    int updateByPrimaryKeySelective(WarehouseBin record);

    int updateByPrimaryKey(WarehouseBin record);

    int deleteByPrimaryKey(Long id);

    List<WarehouseBin> selectAll();

    List<WarehouseBin> selectByCondition(WarehouseBin condition);

    List<WarehouseBin> selectByWarehouseId(Long warehouseId);

    List<WarehouseBin> selectByZoneId(Long zoneId);

    List<WarehouseBin> selectByRackId(Long rackId);
}