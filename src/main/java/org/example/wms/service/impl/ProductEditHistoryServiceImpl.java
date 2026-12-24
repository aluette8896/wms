package org.example.wms.service.impl;

import org.example.wms.entity.ProductEditHistory;
import org.example.wms.mapper.ProductEditHistoryMapper;
import org.example.wms.service.ProductEditHistoryService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductEditHistoryServiceImpl implements ProductEditHistoryService {

    @Autowired
    private ProductEditHistoryMapper productEditHistoryMapper;

    @Override
    public ProductEditHistory getById(Long id) {
        return productEditHistoryMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<ProductEditHistory> getAll() {
        return productEditHistoryMapper.selectAll();
    }

    @Override
    public List<ProductEditHistory> getBySkuId(Long skuId) {
        return productEditHistoryMapper.selectBySkuId(skuId);
    }

    @Override
    public PageResult<ProductEditHistory> getPage(ProductEditHistory condition, PageRequest pageRequest) {
        List<ProductEditHistory> list = productEditHistoryMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(ProductEditHistory record) {
        return productEditHistoryMapper.insert(record);
    }

    @Override
    public int update(ProductEditHistory record) {
        return productEditHistoryMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return productEditHistoryMapper.deleteByPrimaryKey(id);
    }
}
