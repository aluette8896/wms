package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.WarehouseZone;
import java.util.List;

@Mapper
public interface WarehouseZoneMapper {
  int insert(WarehouseZone record);

  int insertSelective(WarehouseZone record);

  WarehouseZone selectByPrimaryKey(Long id);

  WarehouseZone selectByName(String zoneName);

  int updateByPrimaryKeySelective(WarehouseZone record);

  int updateByPrimaryKey(WarehouseZone record);

  int deleteByPrimaryKey(Long id);

  List<WarehouseZone> selectAll();

  List<WarehouseZone> selectByCondition(WarehouseZone condition);

  List<WarehouseZone> selectByWarehouseId(Long warehouseId);
}
