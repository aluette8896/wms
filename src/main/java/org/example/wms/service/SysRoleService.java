package org.example.wms.service;

import org.example.wms.entity.SysRole;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface SysRoleService {
    SysRole getById(Long id);

    List<SysRole> getAll();

    PageResult<SysRole> getPage(SysRole condition, PageRequest pageRequest);

    int insert(SysRole record);

    int update(SysRole record);

    int delete(Long id);

    int assignMenu(Long roleId, Long menuId);

    int removeMenu(Long roleId, Long menuId);

    List<Long> getMenuIdsByRoleId(Long roleId);
    
    /**
     * 批量分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int assignMenus(Long roleId, List<Long> menuIds);
}