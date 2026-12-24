package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Inbound;
import org.example.wms.vo.InboundVO;
import java.util.List;

@Mapper
public interface InboundMapper {
    int insert(Inbound record);

    int insertSelective(Inbound record);

    Inbound selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Inbound record);

    int updateByPrimaryKey(Inbound record);

    int deleteByPrimaryKey(Long id);

    List<Inbound> selectAll();

    List<Inbound> selectByCondition(Inbound condition);

    String selectMaxInboundNoByPrefix(String prefix);

    List<InboundVO> selectAllWithDetails();
}
