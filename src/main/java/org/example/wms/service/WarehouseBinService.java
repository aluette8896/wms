package org.example.wms.service;

import org.example.wms.entity.WarehouseBin;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface WarehouseBinService {
    WarehouseBin getById(Long id);

    WarehouseBin getByCode(String code);

    List<WarehouseBin> getByWarehouseId(Long warehouseId);

    List<WarehouseBin> getByZoneId(Long zoneId);

    List<WarehouseBin> getByRackId(Long rackId);

    List<WarehouseBin> getAll();

    PageResult<WarehouseBin> getPage(WarehouseBin condition, PageRequest pageRequest);

    int insert(WarehouseBin record);

    int update(WarehouseBin record);

    int delete(Long id);

    /**
     * 批量生成库位
     * @param rackId 货架ID
     * @param columns 列数
     * @param layers 层数
     * @return 生成的库位数量
     */
    int batchGenerateBins(Long rackId, int columns, int layers);
}