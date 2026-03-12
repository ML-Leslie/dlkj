package com.dlkj.dlkongjian.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.entity.Moment;

public interface IMomentService extends IService<Moment> {

    Result saveMoment(Moment moment);

    
}