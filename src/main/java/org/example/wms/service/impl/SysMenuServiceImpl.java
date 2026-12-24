package org.example.wms.service.impl;

import org.example.wms.entity.SysMenu;
import org.example.wms.mapper.SysMenuMapper;
import org.example.wms.service.SysMenuService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    public SysMenu getById(Long id) {
        return sysMenuMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<SysMenu> getAll() {
        return sysMenuMapper.selectAll();
    }

    @Override
    public List<SysMenu> getTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildTree(allMenus, 0L);
    }

    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                menu.setChildren(buildTree(menus, menu.getMenuId()));
                tree.add(menu);
            }
        }
        return tree;
    }

    @Override
    public List<SysMenu> getByRoleId(Long roleId) {
        return sysMenuMapper.selectByRoleId(roleId);
    }

    @Override
    public PageResult<SysMenu> getPage(SysMenu condition, PageRequest pageRequest) {
        List<SysMenu> list = sysMenuMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(SysMenu record) {
        return sysMenuMapper.insert(record);
    }

    @Override
    public int update(SysMenu record) {
        return sysMenuMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public int delete(Long id) {
        return sysMenuMapper.deleteByPrimaryKey(id);
    }
}