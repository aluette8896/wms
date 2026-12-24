package org.example.wms.service;

import org.example.wms.entity.ProdCategory;

import java.util.List;

public interface ProdCategoryService {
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
     * 递归删除分类及其所有子分类
     */
    int deleteCategoryAndChildren(Long id);

    /**
     * 获取分类层级
     */
    int getCategoryLevel(Long id);

    /**
     * 验证分类编辑权限
     */
    void validateEditPermission(Long categoryId, Long newParentId);
}