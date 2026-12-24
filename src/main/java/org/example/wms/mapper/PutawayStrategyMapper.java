package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.PutawayStrategy;
import java.util.List;

@Mapper
public interface PutawayStrategyMapper {
    int insert(PutawayStrategy record);

    int insertSelective(PutawayStrategy record);

    PutawayStrategy selectByPrimaryKey(Long id);

    PutawayStrategy selectByCode(String code);

    int updateByPrimaryKeySelective(PutawayStrategy record);

    int updateByPrimaryKey(PutawayStrategy record);

    int deleteByPrimaryKey(Long id);

    List<PutawayStrategy> selectAll();

    List<PutawayStrategy> selectByCondition(PutawayStrategy condition);
}
