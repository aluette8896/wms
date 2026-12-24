package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ProdStorageType;
import java.util.List;

@Mapper
public interface ProdStorageTypeMapper {
    int insert(ProdStorageType record);
    int insertSelective(ProdStorageType record);
    ProdStorageType selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(ProdStorageType record);
    int updateByPrimaryKey(ProdStorageType record);
    int deleteByPrimaryKey(Long id);
    List<ProdStorageType> selectAll();
    
    /**
     * 按条件查询
     */
    List<ProdStorageType> selectByCondition(ProdStorageType condition);
}
