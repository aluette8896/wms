package org.example.wms.service;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.entity.Customer;

import java.util.List;

public interface CustomerService {
    Customer getById(Long id);
    
    List<Customer> getAll();
    
    PageResult<Customer> getPage(Customer condition, PageRequest pageRequest);
    
    int insert(Customer record);
    
    int update(Customer record);
    
    int delete(Long id);
    
    Customer getByCode(String code);
}
