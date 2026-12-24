package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysUser;
import org.example.wms.vo.SysUserVO;
import java.util.List;

@Mapper
public interface SysUserMapper {
    int insert(SysUser record);

    int insertSelective(SysUser record);

    SysUser selectByPrimaryKey(Long userId);

    int updateByPrimaryKeySelective(SysUser record);

    int updateByPrimaryKey(SysUser record);

    int deleteByPrimaryKey(Long userId);

    List<SysUser> selectAll();

    List<SysUser> selectByCondition(SysUser condition);

    SysUser selectByUsername(String username);

    List<SysUserVO> selectAllWithRole();

    List<SysUserVO> selectByConditionWithRole(SysUser condition);
}
