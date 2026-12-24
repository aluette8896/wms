package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.PickingStrategy;
import java.util.List;

@Mapper
public interface PickingStrategyMapper {
    int insert(PickingStrategy record);

    int insertSelective(PickingStrategy record);

    PickingStrategy selectByPrimaryKey(Long id);

    PickingStrategy selectByCode(String code);

    int updateByPrimaryKeySelective(PickingStrategy record);

    int updateByPrimaryKey(PickingStrategy record);

    int deleteByPrimaryKey(Long id);

    List<PickingStrategy> selectAll();

    List<PickingStrategy> selectByCondition(PickingStrategy condition);
}
