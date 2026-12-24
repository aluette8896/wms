package org.example.wms.service;

import org.example.wms.entity.ProdTag;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface ProdTagService {
    int insert(ProdTag record);
    int insertSelective(ProdTag record);
    ProdTag selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(ProdTag record);
    int updateByPrimaryKey(ProdTag record);
    int deleteByPrimaryKey(Long id);
    List<ProdTag> selectAll();
    List<ProdTag> selectByCondition(ProdTag condition);
    
    /**
     * 分页查询产品标签
     */
    PageResult<ProdTag> selectPage(ProdTag condition, PageRequest pageRequest);
    
    /**
     * 为产品添加标签
     */
    int addTagToProduct(Long tagId, Long skuId);
    
    /**
     * 从产品移除标签
     */
    int removeTagFromProduct(Long tagId, Long skuId);
    
    /**
     * 获取产品的所有标签
     */
    List<ProdTag> getTagsByProductId(Long skuId);
}