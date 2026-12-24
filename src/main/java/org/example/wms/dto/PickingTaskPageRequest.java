package org.example.wms.dto;

import org.example.wms.common.PageRequest;
import org.example.wms.entity.OutboundPickingTask;

public class PickingTaskPageRequest extends PageRequest {
    private OutboundPickingTask condition;

    public OutboundPickingTask getCondition() {
        return condition;
    }

    public void setCondition(OutboundPickingTask condition) {
        this.condition = condition;
    }
}