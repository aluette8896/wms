package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.dto.InboundDTO;
import org.example.wms.entity.Inbound;
import org.example.wms.entity.InboundReceivingTask;
import org.example.wms.service.InboundService;
import org.example.wms.vo.InboundVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inbound")
public class InboundController {

    @Autowired
    private InboundService inboundService;

    @GetMapping("/{id}")
    public Result<Inbound> getById(@PathVariable Long id) {
        Inbound inbound = inboundService.getById(id);
        if (inbound != null) {
            return Result.success(inbound);
        }
        return Result.error("入库单不存在");
    }

    @GetMapping
    public Result<List<Inbound>> getAll() {
        List<Inbound> list = inboundService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Inbound>> getList() {
        List<Inbound> list = inboundService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list-with-details")
    public Result<List<InboundVO>> getListWithDetails() {
        List<InboundVO> list = inboundService.selectAllWithDetails();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Inbound condition, PageRequest pageRequest) {
        PageResult pageResult = inboundService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody InboundDTO inboundDTO) {
        int result = inboundService.insert(inboundDTO);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Inbound inbound) {
        int result = inboundService.update(inbound);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inboundService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/confirm/{id}")
    public Result<Integer> confirm(@PathVariable Long id) {
        int result = inboundService.confirmInbound(id);
        if (result > 0) {
            return Result.success("确认成功", result);
        }
        return Result.error("确认失败");
    }

    @PostMapping("/cancel/{id}")
    public Result<Integer> cancel(@PathVariable Long id) {
        int result = inboundService.cancelInbound(id);
        if (result > 0) {
            return Result.success("取消成功", result);
        }
        return Result.error("取消失败");
    }

    @PostMapping("/generate-task/{inboundId}")
    public Result<List<InboundReceivingTask>> generateReceivingTask(@PathVariable Long inboundId) {
        List<InboundReceivingTask> tasks = inboundService.generateReceivingTask(inboundId);
        if (tasks != null && !tasks.isEmpty()) {
            return Result.success("生成收货任务成功", tasks);
        }
        return Result.error("生成收货任务失败");
    }

    @PostMapping("/complete-task/{taskId}")
    public Result<Integer> completeReceivingTask(@PathVariable Long taskId,
            @RequestBody(required = false) org.example.wms.dto.CompleteTaskDTO completeTaskDTO,
            @RequestParam(required = false) Long binId) {
        if (completeTaskDTO == null) {
            completeTaskDTO = new org.example.wms.dto.CompleteTaskDTO();
        }
        completeTaskDTO.setTaskId(taskId);
        // If binId is in query param, use it (for backward compatibility or simpler
        // calls)
        if (binId != null) {
            completeTaskDTO.setBinId(binId);
        }

        int result = inboundService.completeReceivingTask(completeTaskDTO);
        if (result > 0) {
            return Result.success("完成收货任务成功", result);
        }
        return Result.error("完成收货任务失败");
    }

    @PostMapping("/cancel-task/{taskId}")
    public Result<Integer> cancelReceivingTask(@PathVariable Long taskId) {
        // 前端调用的是 /api/receiving-task/cancel/{id}，但这里映射的是
        // /api/inbound/cancel-task/{taskId}
        // 需要在 InboundReceivingTaskController 中添加 /cancel/{id} 接口
        int result = inboundService.cancelReceivingTask(taskId);
        if (result > 0) {
            return Result.success("撤销收货任务成功", result);
        }
        return Result.error("撤销收货任务失败");
    }
}
