package com.demo.dto;

import java.math.BigDecimal;

public class KpiResponse {
    private Integer todayRevenue;
    private BigDecimal revenueChange;
    private Integer todayOrders;
    private BigDecimal ordersChange;
    private Integer todayCustomers;
    private BigDecimal customersChange;
    private Integer storeRank;
    private Integer rankChange;
    private Integer monthRevenue;
    private Integer monthOrders;
    private Integer monthRank;

    public Integer getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(Integer todayRevenue) { this.todayRevenue = todayRevenue; }
    public BigDecimal getRevenueChange() { return revenueChange; }
    public void setRevenueChange(BigDecimal revenueChange) { this.revenueChange = revenueChange; }
    public Integer getTodayOrders() { return todayOrders; }
    public void setTodayOrders(Integer todayOrders) { this.todayOrders = todayOrders; }
    public BigDecimal getOrdersChange() { return ordersChange; }
    public void setOrdersChange(BigDecimal ordersChange) { this.ordersChange = ordersChange; }
    public Integer getTodayCustomers() { return todayCustomers; }
    public void setTodayCustomers(Integer todayCustomers) { this.todayCustomers = todayCustomers; }
    public BigDecimal getCustomersChange() { return customersChange; }
    public void setCustomersChange(BigDecimal customersChange) { this.customersChange = customersChange; }
    public Integer getStoreRank() { return storeRank; }
    public void setStoreRank(Integer storeRank) { this.storeRank = storeRank; }
    public Integer getRankChange() { return rankChange; }
    public void setRankChange(Integer rankChange) { this.rankChange = rankChange; }
    public Integer getMonthRevenue() { return monthRevenue; }
    public void setMonthRevenue(Integer monthRevenue) { this.monthRevenue = monthRevenue; }
    public Integer getMonthOrders() { return monthOrders; }
    public void setMonthOrders(Integer monthOrders) { this.monthOrders = monthOrders; }
    public Integer getMonthRank() { return monthRank; }
    public void setMonthRank(Integer monthRank) { this.monthRank = monthRank; }
}
