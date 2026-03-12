package com.dlkj.dlkongjian.service.impl;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.dlkj.dlkongjian.dto.VenueSummaryDTO;
import com.dlkj.dlkongjian.entity.Venue;
import com.dlkj.dlkongjian.service.IVenueAiService;
import com.dlkj.dlkongjian.service.IVenueService;
import com.dlkj.dlkongjian.utils.SystemConstants;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VenueAiService implements IVenueAiService {

    private final IVenueService venueService;
    private final ChatClient chatClient;

    // 构造器注入
    public VenueAiService(IVenueService venueService, ChatClient.Builder chatClientBuilder) {
        this.venueService = venueService;
        this.chatClient = chatClientBuilder.build();
    }

    @Async
    @Override
    public void generateAndSaveAiSummary(Long venueId, List<String> recentComments) {
        if (recentComments == null || recentComments.isEmpty()) {
            return;
        }

        // 获取格式化指令
        BeanOutputConverter<VenueSummaryDTO> converter = new BeanOutputConverter<>(VenueSummaryDTO.class);
        String formatInstructions = converter.getFormat();

        // 拼接用户评价上下文
        String commentsContext = String.join("\n", recentComments);

        try {
            // // 方案2：使用正确的ChatOptions禁用流式响应
            // VenueSummaryDTO summaryDTO = chatClient.prompt()
            //         .system(s -> s.text(SystemConstants.AI_PROMT_MOMENT_SUMMARY)
            //                 .param("format", formatInstructions))
            //                 .temperature(0.7f)
            //                 .model("grok-4")
            //                 .build()
            //                 .call()
            //                 .entity(converter);

            // 方案3：如果上面还不行，尝试使用content()然后手动解析
            
            // 使用 .stream() 获取流式输出 (返回的是 Flux<String>)
            String response = chatClient.prompt()
                    .system(s -> s.text(SystemConstants.AI_PROMT_MOMENT_SUMMARY)
                            .param("format", formatInstructions))
                    .user("用户评价如下：\n" + commentsContext)
                    .stream()
                    .content()
                    // 收集所有流式片段
                    .collectList()
                    // 阻塞等待流结束
                    .block()
                    .stream()
                    // 将所有片段拼成一个完整的字符串
                    .reduce(String::concat)
                    .orElse("");
            
            VenueSummaryDTO summaryDTO = converter.convert(response);
            

            // 将提取出的结构化数据转为 JSON 字符串存入数据库
            Venue venue = new Venue();
            venue.setId(venueId);
            venue.setAiSummary(JSONUtil.toJsonStr(summaryDTO));
            venueService.updateById(venue);
            
            log.info("场馆 ID: {} AI 摘要基于 Spring AI 生成成功", venueId);

        } catch (Exception e) {
            // TODO: 异常投入队列重试
            log.error("Spring AI 生成摘要异常，场馆 ID: {}", venueId, e);
        }
    }

    
}
