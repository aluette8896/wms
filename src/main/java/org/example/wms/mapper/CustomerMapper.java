package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Customer;
import java.util.List;

@Mapper
public interface CustomerMapper {
    int insert(Customer record);

    int insertSelective(Customer record);

    Customer selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Customer record);

    int updateByPrimaryKey(Customer record);

    int deleteByPrimaryKey(Long id);

    List<Customer> selectAll();

    List<Customer> selectByCondition(Customer condition);

    Customer selectByCode(String code);
}
