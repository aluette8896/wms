package org.example.wms.service;

import org.example.wms.entity.WarehouseRack;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface WarehouseRackService {
    WarehouseRack getById(Long id);

    List<WarehouseRack> getByWarehouseId(Long warehouseId);

    List<WarehouseRack> getByZoneId(Long zoneId);

    List<WarehouseRack> getAll();

    PageResult<WarehouseRack> getPage(WarehouseRack condition, PageRequest pageRequest);

    int insert(WarehouseRack record);

    int update(WarehouseRack record);

    int delete(Long id);
}