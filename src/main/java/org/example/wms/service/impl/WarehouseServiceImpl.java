package org.example.wms.service.impl;

import org.example.wms.entity.Warehouse;
import org.example.wms.mapper.WarehouseMapper;
import org.example.wms.service.WarehouseService;
import org.example.wms.vo.WarehouseVO;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class WarehouseServiceImpl implements WarehouseService {

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Override
    public Warehouse getById(Long id) {
        return warehouseMapper.selectByPrimaryKey(id);
    }

    @Override
    public Warehouse getByCode(String code) {
        return warehouseMapper.selectByCode(code);
    }

    @Override
    public Warehouse getByName(String warehouseName) {
        return warehouseMapper.selectByName(warehouseName);
    }

    @Override
    public List<Warehouse> getAll() {
        Warehouse condition = new Warehouse();
        return warehouseMapper.selectByCondition(condition);
    }

    @Override
    public PageResult<WarehouseVO> getPage(Warehouse condition, PageRequest pageRequest) {
        // 根据条件查询仓库列表
        List<Warehouse> list = warehouseMapper.selectByCondition(condition);
        List<WarehouseVO> voList = list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return PageResult.of((long) voList.size(), voList);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int insert(Warehouse record) {
        // 检查仓库名称是否唯一
        Warehouse existingWarehouse = warehouseMapper.selectByName(record.getWarehouseName());
        if (existingWarehouse != null) {
            // 仓库名称已存在，返回错误
            throw new RuntimeException("仓库名称已存在");
        }
        return warehouseMapper.insert(record);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int update(Warehouse record) {
        System.out.println("WarehouseServiceImpl.update - ID: " + record.getId());
        if (record.getId() == null) {
            System.out.println("WarehouseServiceImpl.update - ID is null");
            throw new RuntimeException("仓库不存在");
        }
        Warehouse current = warehouseMapper.selectByPrimaryKey(record.getId());
        if (current == null) {
            System.out.println(
                    "WarehouseServiceImpl.update - selectByPrimaryKey returned null for ID: " + record.getId());
            throw new RuntimeException("仓库不存在");
        }
        if (record.getWarehouseName() != null) {
            String newName = record.getWarehouseName();
            String oldName = current.getWarehouseName();
            boolean nameChanged = oldName == null ? newName != null : !oldName.equals(newName);
            if (nameChanged) {
                Warehouse existingWarehouse = warehouseMapper.selectByName(newName);
                if (existingWarehouse != null && !existingWarehouse.getId().equals(record.getId())) {
                    throw new RuntimeException("仓库名称已存在");
                }
            }
        }
        int result = warehouseMapper.updateByPrimaryKeySelective(record);
        System.out.println("更新结果: " + result);
        if (result > 0) {
            return result;
        }
        return isNoopUpdate(record, current) ? 1 : 0;
    }

    private boolean isNoopUpdate(Warehouse record, Warehouse current) {
        if (record.getWarehouseCode() != null
                && !Objects.equals(record.getWarehouseCode(), current.getWarehouseCode())) {
            return false;
        }
        if (record.getWarehouseName() != null
                && !Objects.equals(record.getWarehouseName(), current.getWarehouseName())) {
            return false;
        }
        if (record.getLength() != null && !bigDecimalEquals(record.getLength(), current.getLength())) {
            return false;
        }
        if (record.getWidth() != null && !bigDecimalEquals(record.getWidth(), current.getWidth())) {
            return false;
        }
        if (record.getIsActive() != null && !Objects.equals(record.getIsActive(), current.getIsActive())) {
            return false;
        }
        if (record.getAddress() != null && !Objects.equals(record.getAddress(), current.getAddress())) {
            return false;
        }
        if (record.getCity() != null && !Objects.equals(record.getCity(), current.getCity())) {
            return false;
        }
        if (record.getState() != null && !Objects.equals(record.getState(), current.getState())) {
            return false;
        }
        if (record.getPostalCode() != null && !Objects.equals(record.getPostalCode(), current.getPostalCode())) {
            return false;
        }
        if (record.getStorageRule() != null && !Objects.equals(record.getStorageRule(), current.getStorageRule())) {
            return false;
        }
        if (record.getRemark() != null && !Objects.equals(record.getRemark(), current.getRemark())) {
            return false;
        }
        if (record.getOrderNum() != null && !Objects.equals(record.getOrderNum(), current.getOrderNum())) {
            return false;
        }
        if (record.getCreateBy() != null && !Objects.equals(record.getCreateBy(), current.getCreateBy())) {
            return false;
        }
        if (record.getCreateTime() != null && !Objects.equals(record.getCreateTime(), current.getCreateTime())) {
            return false;
        }
        if (record.getUpdateBy() != null && !Objects.equals(record.getUpdateBy(), current.getUpdateBy())) {
            return false;
        }
        if (record.getUpdateTime() != null && !Objects.equals(record.getUpdateTime(), current.getUpdateTime())) {
            return false;
        }
        return true;
    }

    private boolean bigDecimalEquals(BigDecimal a, BigDecimal b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.compareTo(b) == 0;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int delete(Long id) {
        // 逻辑删除：将仓库状态改为不可用
        Warehouse warehouse = warehouseMapper.selectByPrimaryKey(id);
        if (warehouse == null) {
            return 0;
        }
        if (Objects.equals("0", warehouse.getIsActive())) {
            return 1;
        }
        warehouse.setIsActive("0");
        return warehouseMapper.updateByPrimaryKeySelective(warehouse);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int deleteByCode(String code) {
        // 逻辑删除：将仓库状态改为不可用
        Warehouse warehouse = warehouseMapper.selectByCode(code);
        if (warehouse == null) {
            return 0;
        }
        if (Objects.equals("0", warehouse.getIsActive())) {
            return 1;
        }
        warehouse.setIsActive("0");
        return warehouseMapper.updateByPrimaryKeySelective(warehouse);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public int deleteByName(String warehouseName) {
        Warehouse warehouse = warehouseMapper.selectByName(warehouseName);
        if (warehouse == null) {
            return 0;
        }
        if (Objects.equals("0", warehouse.getIsActive())) {
            return 1;
        }
        warehouse.setIsActive("0");
        return warehouseMapper.updateByPrimaryKeySelective(warehouse);
    }

    private WarehouseVO convertToVO(Warehouse warehouse) {
        WarehouseVO vo = new WarehouseVO();
        BeanUtils.copyProperties(warehouse, vo);
        return vo;
    }
}
