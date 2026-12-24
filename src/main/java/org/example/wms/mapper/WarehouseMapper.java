package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Warehouse;
import java.util.List;

@Mapper
public interface WarehouseMapper {
    int insert(Warehouse record);

    int insertSelective(Warehouse record);

    Warehouse selectByPrimaryKey(Long id);

    Warehouse selectByCode(String code);

    Warehouse selectByName(String warehouseName);

    int updateByPrimaryKeySelective(Warehouse record);

    int updateByPrimaryKey(Warehouse record);

    int deleteByPrimaryKey(Long id);

    int deleteByCode(String code);

    List<Warehouse> selectAll();

    List<Warehouse> selectByCondition(Warehouse condition);
}
