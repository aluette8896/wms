package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.SysRole;
import java.util.List;

@Mapper
public interface SysRoleMapper {
    int insert(SysRole record);

    int insertSelective(SysRole record);

    SysRole selectByPrimaryKey(Long id);

    SysRole selectByCode(String code);

    int updateByPrimaryKeySelective(SysRole record);

    int updateByPrimaryKey(SysRole record);

    int deleteByPrimaryKey(Long id);

    List<SysRole> selectAll();

    List<SysRole> selectByCondition(SysRole condition);
}
