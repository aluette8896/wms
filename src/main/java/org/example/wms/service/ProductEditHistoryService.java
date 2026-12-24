package org.example.wms.service;

import org.example.wms.entity.ProductEditHistory;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface ProductEditHistoryService {
    ProductEditHistory getById(Long id);
    
    List<ProductEditHistory> getAll();
    
    List<ProductEditHistory> getBySkuId(Long skuId);
    
    PageResult<ProductEditHistory> getPage(ProductEditHistory condition, PageRequest pageRequest);
    
    int insert(ProductEditHistory record);
    
    int update(ProductEditHistory record);
    
    int delete(Long id);
}
