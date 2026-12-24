package org.example.wms.dto;

import org.example.wms.common.PageRequest;
import org.example.wms.entity.InboundReceivingTask;

public class ReceivingTaskPageRequest extends PageRequest {
    private InboundReceivingTask condition;

    public InboundReceivingTask getCondition() {
        return condition;
    }

    public void setCondition(InboundReceivingTask condition) {
        this.condition = condition;
    }
}