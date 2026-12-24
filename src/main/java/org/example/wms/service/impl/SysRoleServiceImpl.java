package org.example.wms.service.impl;

import org.example.wms.entity.SysRole;
import org.example.wms.entity.SysRoleMenuKey;
import org.example.wms.mapper.SysRoleMapper;
import org.example.wms.mapper.SysRoleMenuMapper;
import org.example.wms.service.SysRoleService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public SysRole getById(Long id) {
        return sysRoleMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<SysRole> getAll() {
        return sysRoleMapper.selectAll();
    }

    @Override
    public PageResult<SysRole> getPage(SysRole condition, PageRequest pageRequest) {
        List<SysRole> list = sysRoleMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    @Override
    public int insert(SysRole record) {
        return sysRoleMapper.insert(record);
    }

    @Override
    public int update(SysRole record) {
        return sysRoleMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @Transactional
    public int delete(Long id) {
        sysRoleMenuMapper.deleteByRoleId(id);
        return sysRoleMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public int assignMenu(Long roleId, Long menuId) {
        SysRoleMenuKey key = new SysRoleMenuKey();
        key.setRoleId(roleId);
        key.setMenuId(menuId);
        return sysRoleMenuMapper.insert(key);
    }

    @Override
    public int removeMenu(Long roleId, Long menuId) {
        SysRoleMenuKey key = new SysRoleMenuKey();
        key.setRoleId(roleId);
        key.setMenuId(menuId);
        return sysRoleMenuMapper.deleteByPrimaryKey(key);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional
    public int assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除该角色所有已分配的菜单
        sysRoleMenuMapper.deleteByRoleId(roleId);
        
        // 再批量分配新菜单
        for (Long menuId : menuIds) {
            SysRoleMenuKey key = new SysRoleMenuKey();
            key.setRoleId(roleId);
            key.setMenuId(menuId);
            sysRoleMenuMapper.insert(key);
        }
        
        return menuIds.size();
    }
}