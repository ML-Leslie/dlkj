package com.dlkj.dlkongjian.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlkj.dlkongjian.dto.Result;
import com.dlkj.dlkongjian.dto.UserDTO;
import com.dlkj.dlkongjian.entity.Moment;
import com.dlkj.dlkongjian.mapper.MomentMapper;
import com.dlkj.dlkongjian.service.IMomentService;
import com.dlkj.dlkongjian.service.IVenueAiService;
import com.dlkj.dlkongjian.utils.RedisConstants;
import com.dlkj.dlkongjian.utils.UserHolder;

import groovy.util.logging.Slf4j;

@Slf4j
@Service
public class MomentServiceImpl extends ServiceImpl<MomentMapper, Moment> implements IMomentService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private IVenueAiService venueAiService;

    private final static DefaultRedisScript<Long> INCREMENT_AND_CHECK_SCRIPT;

    static{
        INCREMENT_AND_CHECK_SCRIPT = new DefaultRedisScript<>();
        INCREMENT_AND_CHECK_SCRIPT.setLocation(new ClassPathResource("callAiSummary.lua"));
        INCREMENT_AND_CHECK_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Result saveMoment(Moment moment) {
        UserDTO user = UserHolder.getUser();
        moment.setUserId(user.getId());
        boolean isSuccess = this.save(moment);
        if(!isSuccess) {
            return Result.fail("保存动态失败");
        }
        // TODO: 消息队列推送给粉丝

        // 更新新增的用户动态计数 - 用于 AI 总结
        Long venueId = moment.getVenueId();
        if(venueId == null) {
            return Result.fail("没有绑定场所 ID");
        }
        callAiSummaryService(venueId);

        return Result.ok(moment.getId());
    }

    private void callAiSummaryService(Long venueId){
        if (venueId != null) {
            String redisKey = RedisConstants.VENUE_NEW_COMMENT_KEY + venueId;
            
            Long isCall = stringRedisTemplate.execute(INCREMENT_AND_CHECK_SCRIPT, List.of(redisKey), String.valueOf(RedisConstants.AI_SUMMARY_THRESHOLD));

            // 判断是否达到触发 AI 总结的阈值
            if (isCall != null && isCall == 1) {

                // 从数据库查询该场馆最近的 20 条优质评价文本
                // select content from tb_moment where venue_id = ? order by create_time desc limit ?
                List<Moment> recentMoments = lambdaQuery()
                                            .eq(Moment::getVenueId, venueId)
                                            .orderByDesc(Moment::getCreateTime)
                                            .page(new Page<>(1, RedisConstants.AI_SUMMARY_INPUT_LIMIT)) 
                                            .getRecords();
                                                   
                List<String> commentTexts = recentMoments.stream()
                                                         .map(Moment::getContent)
                                                         .collect(Collectors.toList());

                if (CollectionUtils.isEmpty(recentMoments)) return;

                // 异步调用 Spring AI 服务
                venueAiService.generateAndSaveAiSummary(venueId, commentTexts);
            }
        }
    }
    
}
