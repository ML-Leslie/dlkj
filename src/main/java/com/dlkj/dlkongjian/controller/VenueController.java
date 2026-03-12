package com.dlkj.dlkongjian.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Venue;
import com.dlkj.dlkongjian.service.IVenueService;
import com.dlkj.dlkongjian.utils.SystemConstants;

import cn.hutool.core.util.StrUtil;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/venue")
public class VenueController {
    
    @Autowired
    private IVenueService venueService;

    /**
     * 根据id查询场地信息（缓存穿透）
     * @param id
     * @return
     */
    @GetMapping("/id")
    public Result getById(Long id) {
        return venueService.getVenueById(id);
    }
    
    /**
     * 新增场地信息
     * @param entity
     * @return
     */
    @PostMapping
    public Result saveVenue(@RequestBody Venue entity) {
        return venueService.save(entity) ? Result.ok(entity.getId()) : Result.fail("新增场地失败");
    }
    
    /**
     * 更新场地信息
     * @param venue 场地数据
     * @return id
     */
    @PutMapping
    public Result updateVenue(@RequestBody Venue venue) {
        return venueService.updateVenue(venue);
    }


    /**
     * 根据场地类型分页查询场地信息
     * @param typeId 场地类型
     * @param current 页码
     * @return 场地列表
     */
    @GetMapping("/of/type")
    public Result queryVenueByType(
            @RequestParam("typeId") Integer typeId,
            @RequestParam(value = "current", defaultValue = "1") Integer current
    ) {
        // 根据类型分页查询
        Page<Venue> page = venueService.query()
                .eq("type_id", typeId)
                .page(new Page<>(current, SystemConstants.DEFAULT_PAGE_SIZE));
        // 返回数据
        return Result.ok(page.getRecords());
    }

    /**
     * 根据场地名称关键字分页查询场地信息
     * @param name 场地名称关键字
     * @param current 页码
     * @return 场地列表
     */
    @GetMapping("/of/name")
    public Result queryVenueByName(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "current", defaultValue = "1") Integer current
    ) {
        // 根据类型分页查询
        Page<Venue> page = venueService.query()
                .like(StrUtil.isNotBlank(name), "name", name)
                .page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        // 返回数据
        return Result.ok(page.getRecords());
    }
    
}
