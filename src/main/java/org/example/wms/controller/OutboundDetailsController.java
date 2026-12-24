package org.example.wms.controller;

import org.example.wms.common.Result;
import org.example.wms.entity.OutboundDetails;
import org.example.wms.service.OutboundDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbound-details")
public class OutboundDetailsController {

    @Autowired
    private OutboundDetailsService outboundDetailsService;

    @PostMapping
    public Result<Integer> add(@RequestBody OutboundDetails record) {
        int result = outboundDetailsService.insert(record);
        return Result.success(result);
    }

    @PostMapping("/selective")
    public Result<Integer> addSelective(@RequestBody OutboundDetails record) {
        int result = outboundDetailsService.insertSelective(record);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<OutboundDetails> getById(@PathVariable Long id) {
        OutboundDetails result = outboundDetailsService.selectByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping("/outbound/{outboundId}")
    public Result<List<OutboundDetails>> getByOutboundId(@PathVariable Long outboundId) {
        List<OutboundDetails> result = outboundDetailsService.selectByOutboundId(outboundId);
        return Result.success(result);
    }

    @PutMapping
    public Result<Integer> update(@RequestBody OutboundDetails record) {
        int result = outboundDetailsService.updateByPrimaryKey(record);
        return Result.success(result);
    }

    @PutMapping("/selective")
    public Result<Integer> updateSelective(@RequestBody OutboundDetails record) {
        int result = outboundDetailsService.updateByPrimaryKeySelective(record);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = outboundDetailsService.deleteByPrimaryKey(id);
        return Result.success(result);
    }

    @GetMapping
    public Result<List<OutboundDetails>> getAll() {
        List<OutboundDetails> result = outboundDetailsService.selectAll();
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<OutboundDetails>> getAllList() {
        List<OutboundDetails> result = outboundDetailsService.selectAll();
        return Result.success(result);
    }

    @PostMapping("/query")
    public Result<List<OutboundDetails>> query(@RequestBody OutboundDetails condition) {
        List<OutboundDetails> result = outboundDetailsService.selectByCondition(condition);
        return Result.success(result);
    }
}
