package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.wms.entity.ProdTagSku;
import java.util.List;

@Mapper
public interface ProdTagSkuMapper {
    int insert(ProdTagSku record);

    int insertSelective(ProdTagSku record);

    ProdTagSku selectByPrimaryKey(Long id);

    int deleteByPrimaryKey(Long id);

    int deleteByTagId(Long tagId);

    int deleteBySkuId(Long skuId);

    List<ProdTagSku> selectAll();

    List<ProdTagSku> selectByTagId(Long tagId);

    List<ProdTagSku> selectBySkuId(Long skuId);

    List<Long> selectTagIdsBySkuId(Long skuId);

    List<Long> selectSkuIdsByTagId(Long tagId);
    
    int deleteByTagIdAndSkuId(@Param("tagId") Long tagId, @Param("skuId") Long skuId);
}