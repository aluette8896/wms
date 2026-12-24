package org.example.wms.service;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.Supplier;

import java.util.List;

public interface SupplierService {
    int insert(Supplier record);

    int update(Supplier record);

    int delete(Long id);

    Supplier getById(Long id);

    Supplier getByCode(String code);

    List<Supplier> getAll();

    List<Supplier> getByCondition(Supplier condition);

    PageResult getPage(Supplier condition, PageRequest pageRequest);
}
