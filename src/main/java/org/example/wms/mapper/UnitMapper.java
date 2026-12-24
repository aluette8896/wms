package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Unit;
import java.util.List;

@Mapper
public interface UnitMapper {
    int insert(Unit record);

    int insertSelective(Unit record);

    Unit selectByPrimaryKey(Long id);

    Unit selectByCode(String code);

    int updateByPrimaryKeySelective(Unit record);

    int updateByPrimaryKey(Unit record);

    int deleteByPrimaryKey(Long id);

    List<Unit> selectAll();

    List<Unit> selectByCondition(Unit condition);
}
