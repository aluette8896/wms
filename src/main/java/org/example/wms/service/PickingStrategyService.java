package org.example.wms.service;

import org.example.wms.entity.PickingStrategy;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface PickingStrategyService {
    PickingStrategy getById(Long id);

    PickingStrategy getByCode(String code);

    List<PickingStrategy> getAll();

    PageResult<PickingStrategy> getPage(PickingStrategy condition, PageRequest pageRequest);

    int insert(PickingStrategy record);

    int update(PickingStrategy record);

    int delete(Long id);
}
