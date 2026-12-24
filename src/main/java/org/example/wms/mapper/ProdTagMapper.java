package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ProdTag;
import java.util.List;

@Mapper
public interface ProdTagMapper {
    int insert(ProdTag record);

    int insertSelective(ProdTag record);

    ProdTag selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ProdTag record);

    int updateByPrimaryKey(ProdTag record);

    int deleteByPrimaryKey(Long id);

    List<ProdTag> selectAll();

    List<ProdTag> selectByCondition(ProdTag condition);
}