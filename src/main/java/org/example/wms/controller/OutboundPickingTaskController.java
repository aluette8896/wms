package org.example.wms.controller;

import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.dto.PickingTaskPageRequest;
import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.service.OutboundPickingTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbound-picking-task")
public class OutboundPickingTaskController {

    @Autowired
    private OutboundPickingTaskService outboundPickingTaskService;

    @PostMapping
    public Result<Integer> add(@RequestBody OutboundPickingTask record) {
        int result = outboundPickingTaskService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody OutboundPickingTask record) {
        int result = outboundPickingTaskService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<OutboundPickingTask> getById(@PathVariable Long id) {
        OutboundPickingTask result = outboundPickingTaskService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/outbound/{outboundId}")
    public Result<List<OutboundPickingTask>> getByOutboundId(@PathVariable Long outboundId) {
        List<OutboundPickingTask> result = outboundPickingTaskService.selectByOutboundId(outboundId);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody OutboundPickingTask record) {
        int result = outboundPickingTaskService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody OutboundPickingTask record) {
        int result = outboundPickingTaskService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = outboundPickingTaskService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<OutboundPickingTask>> getAll() {
        List<OutboundPickingTask> result = outboundPickingTaskService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<OutboundPickingTask>> getAllList() {
        List<OutboundPickingTask> result = outboundPickingTaskService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<OutboundPickingTask>> query(@RequestBody OutboundPickingTask condition) {
        List<OutboundPickingTask> result = outboundPickingTaskService.selectByCondition(condition);
        return Result.success(result);
    }
    
    @PostMapping("/page")
    public Result<PageResult<OutboundPickingTask>> selectPage(@RequestBody PickingTaskPageRequest pageRequest) {
        PageResult<OutboundPickingTask> result = outboundPickingTaskService.selectPage(
                pageRequest.getCondition(), pageRequest);
        return Result.success(result);
    }
    
    @GetMapping("/status/{taskStatus}")
    public Result<List<OutboundPickingTask>> selectByTaskStatus(@PathVariable Boolean taskStatus) {
        List<OutboundPickingTask> result = outboundPickingTaskService.selectByTaskStatus(taskStatus);
        return Result.success(result);
    }
    
    @PostMapping("/cancel/{taskId}")
    public Result<Integer> cancelPickingTask(@PathVariable Long taskId) {
        int result = outboundPickingTaskService.cancelPickingTask(taskId);
        if (result > 0) {
            return Result.success("取消拣货任务成功", result);
        }
        return Result.error("取消拣货任务失败");
    }
}
