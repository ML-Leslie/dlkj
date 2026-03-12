package com.dlkj.dlkongjian.task;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dlkj.dlkongjian.entity.Moment;
import com.dlkj.dlkongjian.service.IMomentService;
import com.dlkj.dlkongjian.service.IVenueAiService;
import com.dlkj.dlkongjian.utils.RedisConstants;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class VenueAiScheduler {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @Autowired
    private IVenueAiService venueAiService;

    @Autowired
    private IMomentService momentService;

    /**
     * 每天凌晨 3:00 执行一次兜底跑批，处理那些没达到触发阈值的长尾场馆数据
     * Cron 表达式解析：秒 分 时 日 月 周
     * TODO: 数据库查询优化，查询方法与 MomentService 重合，应该提取
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void fallbackAiSummaryTask() {
        log.info("开始执行场馆 AI 摘要定时兜底任务...");
        String matchPattern = RedisConstants.VENUE_NEW_COMMENT_KEY + "*";
        List<String> keysToDelete = new ArrayList<>();

        // 使用 SCAN 代替 KEYS，避免 Redis 生产环境阻塞
        ScanOptions options = ScanOptions.scanOptions().match(matchPattern).count(100).build();
        
        try (Cursor<String> cursor = stringRedisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                String redisKey = cursor.next();
                keysToDelete.add(redisKey);

                // 从 redis key 中截取出场馆 ID
                String venueIdStr = redisKey.substring(RedisConstants.VENUE_NEW_COMMENT_KEY.length());
                Long venueId = Long.valueOf(venueIdStr);

                // 从数据库拉取该场馆最新的 20 条评价
                List<Moment> recentMoments = momentService.lambdaQuery()
                                            .eq(Moment::getVenueId, venueId)
                                            .orderByDesc(Moment::getCreateTime)
                                            .page(new Page<>(1, RedisConstants.AI_SUMMARY_INPUT_LIMIT)) 
                                            .getRecords();

                // 组装数据并触发 AI 总结
                if (!CollectionUtils.isEmpty(recentMoments)) {
                    List<String> commentTexts = recentMoments.stream()
                            .map(Moment::getContent)
                            .collect(Collectors.toList());

                    // 复用异步方法
                    venueAiService.generateAndSaveAiSummary(venueId, commentTexts);
                    log.info("定时兜底任务触发长尾场馆 ID: {} 的 AI 更新", venueId);
                }
            }

            // 将处理过的 Redis 计数器统一清理掉，开启新一轮的计数
            if (!keysToDelete.isEmpty()) {
                stringRedisTemplate.delete(keysToDelete);
                log.info("兜底任务结束，清理了 {} 个冷门场馆的 Redis 评论计数器", keysToDelete.size());
            }

        } catch (Exception e) {
            log.error("执行场馆 AI 摘要定时兜底任务发生异常", e);
        }
    }
}
