package com.exam.api.vo;

import lombok.Data;

@Data
public class ScoreDistributionVO {
    private String range;
    private Integer count;

    public ScoreDistributionVO(String range, Integer count) {
        this.range = range;
        this.count = count;
    }
}
