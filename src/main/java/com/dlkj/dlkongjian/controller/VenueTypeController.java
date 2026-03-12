package com.dlkj.dlkongjian.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.service.IVenueTypeService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;


@Slf4j
@RestController
@RequestMapping("/venue-type")
public class VenueTypeController {

    @Autowired
    private IVenueTypeService venueTypeService;

    @GetMapping("/list")
    public Result getVenueType() {
        return venueTypeService.getVenueType(   );
    }
    
    // TODO: 添加场地类型、修改场地类型、删除场地类型等接口
}
