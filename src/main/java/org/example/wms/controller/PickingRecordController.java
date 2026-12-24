package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.PickingRecord;
import org.example.wms.service.PickingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/picking-record")
public class PickingRecordController {

    @Autowired
    private PickingRecordService pickingRecordService;

    @GetMapping("/{id}")
    public Result<PickingRecord> getById(@PathVariable Long id) {
        PickingRecord pickingRecord = pickingRecordService.getById(id);
        if (pickingRecord != null) {
            return Result.success(pickingRecord);
        }
        return Result.error("拣货记录不存在");
    }

    @GetMapping
    public Result<List<PickingRecord>> getAll() {
        List<PickingRecord> list = pickingRecordService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<PickingRecord>> getList() {
        List<PickingRecord> list = pickingRecordService.getAll();
        return Result.success(list);
    }

    @GetMapping("/picking-task/{pickingTaskId}")
    public Result<List<PickingRecord>> getByPickingTaskId(@PathVariable Long pickingTaskId) {
        List<PickingRecord> list = pickingRecordService.getByPickingTaskId(pickingTaskId);
        return Result.success(list);
    }

    @GetMapping("/outbound/{outboundId}")
    public Result<List<PickingRecord>> getByOutboundId(@PathVariable Long outboundId) {
        List<PickingRecord> list = pickingRecordService.getByOutboundId(outboundId);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(PickingRecord condition, PageRequest pageRequest) {
        PageResult pageResult = pickingRecordService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody PickingRecord pickingRecord) {
        int result = pickingRecordService.insert(pickingRecord);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody PickingRecord pickingRecord) {
        int result = pickingRecordService.update(pickingRecord);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = pickingRecordService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
