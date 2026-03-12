package com.dlkj.dlkongjian.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Moment;
import com.dlkj.dlkongjian.service.IMomentService;
import com.dlkj.dlkongjian.utils.SystemConstants;

import org.springframework.web.bind.annotation.RequestBody;

/**
 * TODO:点赞…功能未完善
 */
@RestController
@RequestMapping("/moment")
public class MomentController {
    @Autowired
    private IMomentService momentService;

    /**
     * 根据用户id分页查询动态信息
     * @param current
     * @param id
     * @return
     */
    @GetMapping("/of/user")
    public Result queryBlogByUserId(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam("id") Long id) {
        // 根据用户查询
        Page<Moment> page = momentService.query()
                .eq("user_id", id).page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        // 获取当前页数据
        List<Moment> records = page.getRecords();
        return Result.ok(records);
    }

    @PostMapping
    public Result saveBlog(@RequestBody Moment moment) {
        return momentService.saveMoment(moment);
    }
}
