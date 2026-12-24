package org.example.wms.service;

import org.example.wms.entity.SysUser;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.vo.SysUserVO;

import java.util.List;

public interface SysUserService {
    SysUser getById(Long id);

    SysUser getByUsername(String username);

    List<SysUser> getAll();

    List<SysUserVO> getAllWithRole();

    PageResult<SysUser> getPage(SysUser condition, PageRequest pageRequest);

    int insert(SysUser record);

    int update(SysUser record);

    int delete(Long id);

    int assignRole(Long userId, Long roleId);

    int removeRole(Long userId, Long roleId);
    
    /**
     * 批量分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 影响行数
     */
    int assignRoles(Long userId, List<Long> roleIds);
    
    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 影响行数
     */
    int resetPassword(Long userId, String newPassword);
    
    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 用户状态
     * @return 影响行数
     */
    int updateStatus(Long userId, String status);
}
