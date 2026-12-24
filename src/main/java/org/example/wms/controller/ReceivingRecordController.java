package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.ReceivingRecord;
import org.example.wms.service.ReceivingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/receiving-record")
public class ReceivingRecordController {

    @Autowired
    private ReceivingRecordService receivingRecordService;

    @GetMapping("/{id}")
    public Result<ReceivingRecord> getById(@PathVariable Long id) {
        ReceivingRecord receivingRecord = receivingRecordService.getById(id);
        if (receivingRecord != null) {
            return Result.success(receivingRecord);
        }
        return Result.error("收货记录不存在");
    }

    @GetMapping
    public Result<List<ReceivingRecord>> getAll() {
        List<ReceivingRecord> list = receivingRecordService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<ReceivingRecord>> getList() {
        List<ReceivingRecord> list = receivingRecordService.getAll();
        return Result.success(list);
    }

    @GetMapping("/receiving-task/{receivingTaskId}")
    public Result<List<ReceivingRecord>> getByReceivingTaskId(@PathVariable Long receivingTaskId) {
        List<ReceivingRecord> list = receivingRecordService.getByReceivingTaskId(receivingTaskId);
        return Result.success(list);
    }

    @GetMapping("/inbound/{inboundId}")
    public Result<List<ReceivingRecord>> getByInboundId(@PathVariable Long inboundId) {
        List<ReceivingRecord> list = receivingRecordService.getByInboundId(inboundId);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(ReceivingRecord condition, PageRequest pageRequest) {
        PageResult pageResult = receivingRecordService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody ReceivingRecord receivingRecord) {
        int result = receivingRecordService.insert(receivingRecord);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody ReceivingRecord receivingRecord) {
        int result = receivingRecordService.update(receivingRecord);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = receivingRecordService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
