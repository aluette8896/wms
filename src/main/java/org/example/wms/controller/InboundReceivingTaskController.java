package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.common.PageResult;
import org.example.wms.dto.ReceivingTaskPageRequest;
import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.service.InboundReceivingTaskService;
import org.example.wms.vo.InboundReceivingTaskVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.example.wms.service.InboundService;

@RestController
@RequestMapping("/api/inbound-receiving-task")
public class InboundReceivingTaskController {

    @Autowired
    private InboundReceivingTaskService inboundReceivingTaskService;

    @Autowired
    private InboundService inboundService;

    // ... (existing methods)

    @PutMapping("/cancel/{id}")
    public Result<Integer> cancel(@PathVariable Long id) {
        int result = inboundService.cancelReceivingTask(id);
        if (result > 0) {
            return Result.success("撤销成功", result);
        }
        return Result.error("撤销失败");
    }

    @PutMapping("/complete/{id}")
    public Result<Integer> complete(@PathVariable Long id, @RequestBody InboundReceivingTask task) {
        // task中包含 actualQuantity, locationId (binId) 等信息
        // 这里简化处理，假设 task.getBinId() 是用户选择的库位ID
        // 注意：前端传参结构可能需要调整适配
        org.example.wms.dto.CompleteTaskDTO dto = new org.example.wms.dto.CompleteTaskDTO();
        dto.setTaskId(id);
        dto.setBinId(task.getBinId());
        // 如果 task 中有 quantity，可以设置到 trays 中（这里简化，暂不设置 trays，走默认逻辑）

        int result = inboundService.completeReceivingTask(dto);
        if (result > 0) {
            return Result.success("完成收货成功", result);
        }
        return Result.error("完成收货失败");
    }

    @GetMapping
    public Result<List<InboundReceivingTaskVO>> getAll() {
        List<InboundReceivingTaskVO> result = inboundReceivingTaskService.selectAllWithDetails();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InboundReceivingTask>> getAllList() {
        List<InboundReceivingTask> result = inboundReceivingTaskService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InboundReceivingTask>> query(@RequestBody InboundReceivingTask condition) {
        List<InboundReceivingTask> result = inboundReceivingTaskService.selectByCondition(condition);
        return Result.success(result);
    }

    @PostMapping("/page")
    public Result<PageResult<InboundReceivingTask>> selectPage(@RequestBody ReceivingTaskPageRequest pageRequest) {
        PageResult<InboundReceivingTask> result = inboundReceivingTaskService.selectPage(
                pageRequest.getCondition(), pageRequest);
        return Result.success(result);
    }

    @GetMapping("/status/{taskStatus}")
    public Result<List<InboundReceivingTask>> selectByTaskStatus(@PathVariable Byte taskStatus) {
        List<InboundReceivingTask> result = inboundReceivingTaskService.selectByTaskStatus(taskStatus);
        return Result.success(result);
    }

    @GetMapping("/inbound/{inboundId}")
    public Result<List<InboundReceivingTask>> getByInboundId(@PathVariable Long inboundId) {
        List<InboundReceivingTask> result = inboundReceivingTaskService.selectByInboundId(inboundId);
        return Result.success(result);
    }
}
