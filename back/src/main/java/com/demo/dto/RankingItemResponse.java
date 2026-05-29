package com.demo.dto;

public class RankingItemResponse {
    private Integer rank;
    private String storeName;
    private Integer revenue;

    public RankingItemResponse() {}

    public RankingItemResponse(Integer rank, String storeName, Integer revenue) {
        this.rank = rank;
        this.storeName = storeName;
        this.revenue = revenue;
    }

    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Integer getRevenue() { return revenue; }
    public void setRevenue(Integer revenue) { this.revenue = revenue; }
}
