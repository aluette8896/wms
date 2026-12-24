package org.example.wms.service;

import org.example.wms.entity.ProdStorageType;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface ProdStorageTypeService {
    ProdStorageType getById(Long id);
    
    List<ProdStorageType> getAll();
    
    int insert(ProdStorageType record);
    
    int update(ProdStorageType record);
    
    int delete(Long id);
    
    /**
     * 分页查询
     */
    PageResult<ProdStorageType> getPage(ProdStorageType condition, PageRequest pageRequest);
    
    /**
     * 按条件查询
     */
    List<ProdStorageType> getByCondition(ProdStorageType condition);
}