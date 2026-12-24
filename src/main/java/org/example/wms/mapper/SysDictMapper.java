package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysDict;
import java.util.List;

@Mapper
public interface SysDictMapper {
    int insert(SysDict record);

    int insertSelective(SysDict record);

    SysDict selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(SysDict record);

    int updateByPrimaryKey(SysDict record);

    int deleteByPrimaryKey(Long id);

    List<SysDict> selectAll();

    List<SysDict> selectByCondition(SysDict condition);
}
