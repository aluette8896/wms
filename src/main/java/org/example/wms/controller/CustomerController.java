package org.example.wms.controller;

import org.example.wms.common.PageRequest;
import org.example.wms.common.PageResult;
import org.example.wms.common.Result;
import org.example.wms.entity.Customer;
import org.example.wms.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/{id}")
    public Result<Customer> getById(@PathVariable Long id) {
        Customer customer = customerService.getById(id);
        if (customer != null) {
            return Result.success(customer);
        }
        return Result.error("客户不存在");
    }

    @GetMapping("/code/{code}")
    public Result<Customer> getByCode(@PathVariable String code) {
        Customer customer = customerService.getByCode(code);
        if (customer != null) {
            return Result.success(customer);
        }
        return Result.error("客户不存在");
    }

    @GetMapping
    public Result<List<Customer>> getAll() {
        List<Customer> list = customerService.getAll();
        return Result.success(list);
    }

    @GetMapping("/list")
    public Result<List<Customer>> getList() {
        List<Customer> list = customerService.getAll();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult> getPage(Customer condition, PageRequest pageRequest) {
        PageResult pageResult = customerService.getPage(condition, pageRequest);
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Integer> insert(@RequestBody Customer customer) {
        int result = customerService.insert(customer);
        if (result > 0) {
            return Result.success("添加成功", result);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<Integer> update(@RequestBody Customer customer) {
        int result = customerService.update(customer);
        if (result > 0) {
            return Result.success("更新成功", result);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Integer> delete(@PathVariable Long id) {
        int result = customerService.delete(id);
        if (result > 0) {
            return Result.success("删除成功", result);
        }
        return Result.error("删除失败");
    }
}
