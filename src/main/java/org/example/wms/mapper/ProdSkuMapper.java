package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ProdSku;
import java.util.List;

@Mapper
public interface ProdSkuMapper {
    int insert(ProdSku record);
    int insertSelective(ProdSku record);
    ProdSku selectByPrimaryKey(Long id);
    ProdSku selectBySkuCode(String skuCode);
    int updateByPrimaryKeySelective(ProdSku record);
    int updateByPrimaryKey(ProdSku record);
    int deleteByPrimaryKey(Long id);
    List<ProdSku> selectAll();
    List<ProdSku> selectByCondition(ProdSku condition);
    List<ProdSku> selectByCategoryId(Long categoryId);
    List<ProdSku> selectByStorageTypeId(Long storageTypeId);
    List<ProdSku> selectByTagId(Long tagId);
}