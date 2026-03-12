package com.dlkj.dlkongjian.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;


@Data
@TableName("tb_venue")
public class Venue implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 场馆名称
     */
    private String name;

    /**
     * 场馆类型ID
     */
    private Long typeId;

    /**
     * 场馆图片，多个图片以','隔开
     */
    private String images;

    /**
     * 商圈或区域
     */
    private String area;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经度
     */
    private Double x;

    /**
     * 纬度
     */
    private Double y;

    /**
     * 均价，取整数
     */
    private Long avgPrice;

    /**
     * 近期预定量/销量
     */
    private Integer sold;

    /**
     * 评价总数
     */
    private Integer comments;

    /**
     * 评分，10~50代表1~5星
     */
    private Integer score;

    /**
     * 营业时间，例如 08:00-22:00
     */
    private String openHours;

    /**
     * AI智能评价摘要与标签（存储大模型返回的 JSON 字符串）
     */
    private String aiSummary;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}