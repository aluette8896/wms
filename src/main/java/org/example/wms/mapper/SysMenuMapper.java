package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysMenu;
import java.util.List;

@Mapper
public interface SysMenuMapper {
    int insert(SysMenu record);

    int insertSelective(SysMenu record);

    SysMenu selectByPrimaryKey(Long menuId);

    int updateByPrimaryKeySelective(SysMenu record);

    int updateByPrimaryKey(SysMenu record);

    int deleteByPrimaryKey(Long menuId);

    List<SysMenu> selectAll();

    List<SysMenu> selectByCondition(SysMenu condition);

    List<SysMenu> selectByParentId(Long parentId);

    List<SysMenu> selectByRoleId(Long roleId);
}
