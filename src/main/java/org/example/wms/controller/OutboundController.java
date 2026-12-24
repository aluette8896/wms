package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.dto.OutboundDTO;
import org.example.wms.entity.Outbound;
import org.example.wms.entity.OutboundPickingTask;
import org.example.wms.service.OutboundService;
import org.example.wms.vo.OutboundVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbound")
public class OutboundController {

    @Autowired
    private OutboundService outboundService;

    @GetMapping("/{id}")
    public Result<Outbound> getById(@PathVariable Long id) {
        Outbound outbound = outboundService.getById(id);
        if (outbound != null) {
            return Result.success(outbound);
        }
        return Result.error("出库单不存在");
    }

    @GetMapping("/no/{outboundNo}")
    public Result<Outbound> getByNo(@PathVariable String outboundNo) {
        Outbound outbound = outboundService.getByNo(outboundNo);
        if (outbound != null) {
            return Result.success(outbound);
        }
        return Result.error("出库单不存在");
    }

    @GetMapping
    public Result<List<Outbound>> getAll() {
        List<Outbound> list = outboundService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Outbound>> getList() {
        List<Outbound> list = outboundService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list-with-details")
    public Result<List<OutboundVO>> getListWithDetails() {
        List<OutboundVO> list = outboundService.selectAllWithDetails();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Outbound condition, PageRequest pageRequest) {
        PageResult pageResult = outboundService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody OutboundDTO outboundDTO) {
        int result = outboundService.insert(outboundDTO);
        if (result > 0) {
            return Result.success("创建成功", result);
        }
        return Result.error("创建失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Outbound outbound) {
        int result = outboundService.update(outbound);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = outboundService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/confirm/{id}")
    public Result<Integer> confirm(@PathVariable Long id) {
        int result = outboundService.confirmOutbound(id);
        if (result > 0) {
            return Result.success("确认成功", result);
        }
        return Result.error("确认失败");
    }

    @PostMapping("/cancel/{id}")
    public Result<Integer> cancel(@PathVariable Long id) {
        int result = outboundService.cancelOutbound(id);
        if (result > 0) {
            return Result.success("取消成功", result);
        }
        return Result.error("取消失败");
    }

    @PostMapping("/generatePickingTask/{outboundId}")
    public Result<List<OutboundPickingTask>> generatePickingTask(@PathVariable Long outboundId) {
        List<OutboundPickingTask> tasks = outboundService.generatePickingTask(outboundId);
        if (tasks != null && !tasks.isEmpty()) {
            return Result.success("生成拣货任务成功", tasks);
        }
        return Result.error("生成拣货任务失败");
    }

    @PostMapping("/completePickingTask/{taskId}")
    public Result<Integer> completePickingTask(@PathVariable Long taskId) {
        int result = outboundService.completePickingTask(taskId);
        if (result > 0) {
            return Result.success("完成拣货任务成功", result);
        }
        return Result.error("完成拣货任务失败");
    }
}
