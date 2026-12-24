package org.example.wms.service;

import org.example.wms.entity.SysMenu;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface SysMenuService {
    SysMenu getById(Long id);

    List<SysMenu> getAll();

    List<SysMenu> getTree();

    List<SysMenu> getByRoleId(Long roleId);

    PageResult<SysMenu> getPage(SysMenu condition, PageRequest pageRequest);

    int insert(SysMenu record);

    int update(SysMenu record);

    int delete(Long id);
}