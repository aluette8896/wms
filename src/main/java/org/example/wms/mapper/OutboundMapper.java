package org.example.wms.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.wms.entity.Outbound;
import org.example.wms.vo.OutboundVO;
import java.util.List;

@Mapper
public interface OutboundMapper {
    int insert(Outbound record);

    int insertSelective(Outbound record);

    Outbound selectByPrimaryKey(Long id);

    Outbound selectByNo(String outboundNo);

    int updateByPrimaryKeySelective(Outbound record);

    int updateByPrimaryKey(Outbound record);

    int deleteByPrimaryKey(Long id);

    List<Outbound> selectAll();

    List<Outbound> selectByCondition(Outbound condition);

    String selectMaxOutboundNoByPrefix(String prefix);

    List<OutboundVO> selectAllWithDetails();
}
