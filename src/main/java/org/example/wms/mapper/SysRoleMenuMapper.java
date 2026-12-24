package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysRoleMenuKey;
import java.util.List;

@Mapper
public interface SysRoleMenuMapper {
    int insert(SysRoleMenuKey record);

    int insertSelective(SysRoleMenuKey record);

    SysRoleMenuKey selectByPrimaryKey(SysRoleMenuKey key);

    int deleteByPrimaryKey(SysRoleMenuKey key);

    int deleteByRoleId(Long roleId);

    int deleteByMenuId(Long menuId);

    List<SysRoleMenuKey> selectAll();

    List<Long> selectMenuIdsByRoleId(Long roleId);
}