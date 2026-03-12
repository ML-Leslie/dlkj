package com.dlkj.dlkongjian.service;

import java.util.List;

public interface IVenueAiService {
    /**
     * 根据场馆ID和最近的评论文本，生成AI总结并保存到数据库
     * @param venueId
     * @param recentComments
     */
    void generateAndSaveAiSummary(Long venueId, List<String> recentComments);
}
