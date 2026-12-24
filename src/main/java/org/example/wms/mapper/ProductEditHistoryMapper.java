package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ProductEditHistory;
import java.util.List;

@Mapper
public interface ProductEditHistoryMapper {
    int insert(ProductEditHistory record);

    int insertSelective(ProductEditHistory record);

    ProductEditHistory selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ProductEditHistory record);

    int updateByPrimaryKey(ProductEditHistory record);

    int deleteByPrimaryKey(Long id);

    List<ProductEditHistory> selectAll();

    List<ProductEditHistory> selectBySkuId(Long skuId);

    List<ProductEditHistory> selectByCondition(ProductEditHistory condition);
}
