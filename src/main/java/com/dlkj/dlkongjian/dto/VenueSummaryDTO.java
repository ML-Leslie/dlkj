package com.dlkj.dlkongjian.dto;

import java.util.List;

import lombok.Data;

@Data
public class VenueSummaryDTO {
    private List<String> pros;    // 优点标签
    private List<String> cons;    // 缺点标签
    private String summary;       // 一句话总结
}
