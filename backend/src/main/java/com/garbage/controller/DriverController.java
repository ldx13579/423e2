package com.garbage.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.garbage.common.Result;
import com.garbage.entity.Driver;
import com.garbage.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping("/available")
    public Result<List<Driver>> getAvailableDrivers() {
        List<Driver> list = driverService.getAvailableDrivers();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<Page<Driver>> getDriverPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        Page<Driver> page = driverService.getDriverPage(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Driver> getDriverById(@PathVariable Long id) {
        Driver driver = driverService.getDriverById(id);
        return Result.success(driver);
    }

    @PostMapping
    public Result<Boolean> addDriver(@RequestBody Driver driver) {
        boolean success = driverService.save(driver);
        return success ? Result.success("添加成功", true) : Result.error("添加失败");
    }

    @PutMapping
    public Result<Boolean> updateDriver(@RequestBody Driver driver) {
        boolean success = driverService.updateById(driver);
        return success ? Result.success("更新成功", true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteDriver(@PathVariable Long id) {
        boolean success = driverService.removeById(id);
        return success ? Result.success("删除成功", true) : Result.error("删除失败");
    }

    @PutMapping("/status/{id}")
    public Result<Boolean> updateDriverStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = driverService.updateDriverStatus(id, status);
        return success ? Result.success("状态更新成功", true) : Result.error("状态更新失败");
    }
}
