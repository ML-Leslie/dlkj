package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.VenueType;

/**
 * 场地类型服务接口
 */
public interface IVenueTypeService extends IService<VenueType> {

    Result getVenueType();

    
}