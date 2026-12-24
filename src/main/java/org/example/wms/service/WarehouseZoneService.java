package org.example.wms.service;

import org.example.wms.entity.WarehouseZone;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface WarehouseZoneService {
    WarehouseZone getById(Long id);

    List<WarehouseZone> getByWarehouseId(Long warehouseId);

    WarehouseZone getByName(String zoneName);

    List<WarehouseZone> getAll();

    PageResult<WarehouseZone> getPage(WarehouseZone condition, PageRequest pageRequest);

    int insert(WarehouseZone record);

    int update(WarehouseZone record);

    int delete(Long id);
}