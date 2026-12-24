package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Supplier;

import java.util.List;

@Mapper
public interface SupplierMapper {
    int insert(Supplier record);

    int insertSelective(Supplier record);

    Supplier selectByPrimaryKey(Long id);

    Supplier selectByCode(String code);

    int updateByPrimaryKeySelective(Supplier record);

    int updateByPrimaryKey(Supplier record);

    int deleteByPrimaryKey(Long id);

    List<Supplier> selectAll();

    List<Supplier> selectByCondition(Supplier condition);
}
