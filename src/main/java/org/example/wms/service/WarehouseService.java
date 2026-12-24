package org.example.wms.service;

import org.example.wms.entity.Warehouse;
import org.example.wms.vo.WarehouseVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface WarehouseService {
    Warehouse getById(Long id);

    Warehouse getByCode(String code);

    Warehouse getByName(String warehouseName);

    List<Warehouse> getAll();

    PageResult<WarehouseVO> getPage(Warehouse condition, PageRequest pageRequest);

    int insert(Warehouse record);

    int update(Warehouse record);

    int delete(Long id);

    int deleteByCode(String code);

    int deleteByName(String warehouseName);
}
