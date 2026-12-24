package org.example.wms.service;

import org.example.wms.entity.Unit;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface UnitService {
    Unit getById(Long id);
    
    Unit getByCode(String code);
    
    List<Unit> getAll();

    List<Unit> getByCondition(Unit condition);
    
    PageResult<Unit> getPage(Unit condition, PageRequest pageRequest);
    
    int insert(Unit record);
    
    int update(Unit record);
    
    int delete(Long id);
}
