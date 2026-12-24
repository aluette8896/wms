package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.ProdCategory;
import java.util.List;

@Mapper
public interface ProdCategoryMapper {
    int insert(ProdCategory record);

    int insertSelective(ProdCategory record);

    ProdCategory selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ProdCategory record);

    int updateByPrimaryKey(ProdCategory record);

    int deleteByPrimaryKey(Long id);

    List<ProdCategory> selectAll();

    List<ProdCategory> selectByCondition(ProdCategory condition);

    List<ProdCategory> selectByParentId(Long parentId);

    List<ProdCategory> selectTree();

    /**
     * 递归删除子分类
     */
    int deleteChildren(Long parentId);

    /**
     * 获取所有子分类ID（包括自身）
     */
    List<Long> selectAllChildrenIds(Long parentId);
}