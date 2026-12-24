package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysUserRoleKey;
import java.util.List;

@Mapper
public interface SysUserRoleMapper {
  int insert(SysUserRoleKey record);

  int insertSelective(SysUserRoleKey record);

  SysUserRoleKey selectByPrimaryKey(SysUserRoleKey key);

  int deleteByPrimaryKey(SysUserRoleKey key);

  int deleteByUserId(Long userId);

  int deleteByRoleId(Long roleId);

  List<SysUserRoleKey> selectAll();
}