package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Venue;

public interface IVenueService extends IService<Venue> {

    Result getVenueById(Long id);

    Result updateVenue(Venue venue);

    public void saveVenue2Redis(Long id, Long expireSeconds);
}