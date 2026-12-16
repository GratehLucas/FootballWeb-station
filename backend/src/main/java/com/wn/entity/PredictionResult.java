package com.wn.entity;

import lombok.Data;

@Data
public class PredictionResult {
    private String team1;           // 主队
    private String team2;           // 客队
    private Integer homeWinProbability;   // 主队胜概率
    private Integer drawProbability;      // 平局概率
    private Integer awayWinProbability;   // 客队胜概率
    private String predictedResult;       // 预测结果文字
    private String expectedScore;         // 预期比分
}
