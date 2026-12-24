package org.example.wms.service.impl;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.Customer;
import org.example.wms.mapper.CustomerMapper;
import org.example.wms.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public Customer getById(Long id) {
        return customerMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<Customer> getAll() {
        return customerMapper.selectAll();
    }

    @Override
    public PageResult<Customer> getPage(Customer condition, PageRequest pageRequest) {
        List<Customer> list = customerMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(Customer record) {
        if (record.getId() == null) {
            record.setId(System.currentTimeMillis() + (long) (Math.random() * 10000));
        }
        // 如果未设置 isEnabled，默认为 true
        if (record.getIsEnabled() == null) {
            record.setIsEnabled(true);
        }
        return customerMapper.insert(record);
    }

    @Override
    public int update(Customer record) {
        return customerMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return customerMapper.deleteByPrimaryKey(id);
    }

    @Override
    public Customer getByCode(String code) {
        return customerMapper.selectByCode(code);
    }
}
