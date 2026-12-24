package org.example.wms.service;

import org.example.wms.entity.ProdSku;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface ProdSkuService {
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
    
    /**
     * 分页查询产品SKU
     */
    PageResult<ProdSku> selectPage(ProdSku condition, PageRequest pageRequest);
}