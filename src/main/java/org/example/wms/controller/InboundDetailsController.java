package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.InboundDetails;
import org.example.wms.service.InboundDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inbound-details")
public class InboundDetailsController {

    @Autowired
    private InboundDetailsService inboundDetailsService;

    @PostMapping
    public Result<Integer> add(@RequestBody InboundDetails record) {
        int result = inboundDetailsService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody InboundDetails record) {
        int result = inboundDetailsService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<InboundDetails> getById(@PathVariable Long id) {
        InboundDetails result = inboundDetailsService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/inbound/{inboundId}")
    public Result<List<InboundDetails>> getByInboundId(@PathVariable Long inboundId) {
        List<InboundDetails> result = inboundDetailsService.selectByInboundId(inboundId);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody InboundDetails record) {
        int result = inboundDetailsService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody InboundDetails record) {
        int result = inboundDetailsService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = inboundDetailsService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<InboundDetails>> getAll() {
        List<InboundDetails> result = inboundDetailsService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<InboundDetails>> getAllList() {
        List<InboundDetails> result = inboundDetailsService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<InboundDetails>> query(@RequestBody InboundDetails condition) {
        List<InboundDetails> result = inboundDetailsService.selectByCondition(condition);
        return Result.success(result);
    }
}
