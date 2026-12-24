package org.example.wms.service.impl;

import org.example.wms.entity.ProdCategory;
import org.example.wms.mapper.ProdCategoryMapper;
import org.example.wms.service.ProdCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProdCategoryServiceImpl implements ProdCategoryService {

    @Autowired
    private ProdCategoryMapper prodCategoryMapper;

    @Override
    public int insert(ProdCategory record) {
        return prodCategoryMapper.insert(record);
    }

    @Override
    public int insertSelective(ProdCategory record) {
        return prodCategoryMapper.insertSelective(record);
    }

    @Override
    public ProdCategory selectByPrimaryKey(Long id) {
        return prodCategoryMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateByPrimaryKeySelective(ProdCategory record) {
        return prodCategoryMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int updateByPrimaryKey(ProdCategory record) {
        return prodCategoryMapper.updateByPrimaryKey(record);
    }

    @Override
    public int deleteByPrimaryKey(Long id) {
        return prodCategoryMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<ProdCategory> selectAll() {
        return prodCategoryMapper.selectAll();
    }

    @Override
    public List<ProdCategory> selectByCondition(ProdCategory condition) {
        return prodCategoryMapper.selectByCondition(condition);
    }

    @Override
    public List<ProdCategory> selectByParentId(Long parentId) {
        return prodCategoryMapper.selectByParentId(parentId);
    }

    @Override
    public List<ProdCategory> selectTree() {
        return prodCategoryMapper.selectTree();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public int deleteCategoryAndChildren(Long id) {
        // 先删除所有子分类
        prodCategoryMapper.deleteChildren(id);
        // 再删除自身
        return prodCategoryMapper.deleteByPrimaryKey(id);
    }

    @Override
    public int getCategoryLevel(Long id) {
        int level = 1;
        ProdCategory category = selectByPrimaryKey(id);
        while (category != null && category.getParentId() != null && category.getParentId() != 0) {
            level++;
            category = selectByPrimaryKey(category.getParentId());
        }
        return level;
    }

    @Override
    public void validateEditPermission(Long categoryId, Long newParentId) {
        int currentLevel = getCategoryLevel(categoryId);

        if (currentLevel == 2) {
            // 修改二级分类时，不能修改其一级分类
            ProdCategory currentCategory = selectByPrimaryKey(categoryId);
            ProdCategory parentCategory = selectByPrimaryKey(currentCategory.getParentId());
            ProdCategory newParentCategory = selectByPrimaryKey(newParentId);

            if (parentCategory.getParentId() != newParentCategory.getParentId()) {
                throw new RuntimeException("修改二级分类时，不能修改其对应的一级分类");
            }
        } else if (currentLevel == 3) {
            // 修改三级分类时，不能修改其所在的上级分类
            ProdCategory currentCategory = selectByPrimaryKey(categoryId);
            ProdCategory currentParent = selectByPrimaryKey(currentCategory.getParentId());

            if (!currentParent.getId().equals(newParentId)) {
                throw new RuntimeException("修改三级分类时，不能修改其所在的上级分类");
            }
        }
    }
}