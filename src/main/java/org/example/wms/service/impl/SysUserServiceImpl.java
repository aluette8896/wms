package org.example.wms.service.impl;

import org.example.wms.entity.SysUser;
import org.example.wms.entity.SysUserRoleKey;
import org.example.wms.mapper.SysUserMapper;
import org.example.wms.mapper.SysUserRoleMapper;
import org.example.wms.service.SysUserService;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.vo.SysUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysUserServiceImpl implements SysUserService, UserDetailsService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    public SysUser getById(Long id) {
        return sysUserMapper.selectByPrimaryKey(id);
    }

    @Override
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    @Override
    public List<SysUser> getAll() {
        return sysUserMapper.selectAll();
    }

    @Override
    public List<SysUserVO> getAllWithRole() {
        return sysUserMapper.selectAllWithRole();
    }

    @Override
    public PageResult<SysUser> getPage(SysUser condition, PageRequest pageRequest) {
        List<SysUser> list = sysUserMapper.selectByCondition(condition);
        return PageResult.of((long) list.size(), list);
    }

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public int insert(SysUser record) {
        // 密码加密
        if (record.getPassword() != null) {
            record.setPassword(passwordEncoder.encode(record.getPassword()));
        }
        return sysUserMapper.insert(record);
    }

    @Override
    public int update(SysUser record) {
        return sysUserMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    @Transactional
    public int delete(Long id) {
        sysUserRoleMapper.deleteByUserId(id);
        return sysUserMapper.deleteByPrimaryKey(id);
    }

    @Override
    @Transactional
    public int assignRole(Long userId, Long roleId) {
        SysUserRoleKey key = new SysUserRoleKey();
        key.setUserId(userId);
        key.setRoleId(roleId);
        return sysUserRoleMapper.insert(key);
    }

    @Override
    public int removeRole(Long userId, Long roleId) {
        SysUserRoleKey key = new SysUserRoleKey();
        key.setUserId(userId);
        key.setRoleId(roleId);
        return sysUserRoleMapper.deleteByPrimaryKey(key);
    }

    @Override
    @Transactional
    public int assignRoles(Long userId, List<Long> roleIds) {
        // 先删除该用户所有已分配的角色
        sysUserRoleMapper.deleteByUserId(userId);
        
        // 再批量分配新角色
        for (Long roleId : roleIds) {
            SysUserRoleKey key = new SysUserRoleKey();
            key.setUserId(userId);
            key.setRoleId(roleId);
            sysUserRoleMapper.insert(key);
        }
        
        return roleIds.size();
    }

    @Override
    public int resetPassword(Long userId, String newPassword) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        return sysUserMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public int updateStatus(Long userId, String status) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setStatus(status);
        return sysUserMapper.updateByPrimaryKeySelective(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        return User.builder()
                .username(user.getNickName())
                .password(user.getPassword())
                .roles("USER")
                .build();
    }
}
