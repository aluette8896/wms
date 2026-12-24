package org.example.wms.service;

import org.example.wms.entity.PutawayStrategy;
import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;

import java.util.List;

public interface PutawayStrategyService {
  PutawayStrategy getById(Long id);

  PutawayStrategy getByCode(String code);

  List<PutawayStrategy> getAll();

  PageResult<PutawayStrategy> getPage(PutawayStrategy condition, PageRequest pageRequest);

  int insert(PutawayStrategy record);

  int update(PutawayStrategy record);

  int delete(Long id);
}
