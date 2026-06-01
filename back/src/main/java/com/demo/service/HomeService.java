package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.entity.DailyStoreMetric;
import com.demo.entity.SysUser;
import com.demo.entity.StoreRanking;
import com.demo.mapper.DailyStoreMetricMapper;
import com.demo.mapper.StoreRankingMapper;
import com.demo.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HomeService {

    private final SysUserMapper sysUserMapper;
    private final StoreRankingMapper storeRankingMapper;
    private final DailyStoreMetricMapper dailyStoreMetricMapper;

    public HomeService(SysUserMapper sysUserMapper,
                       StoreRankingMapper storeRankingMapper,
                       DailyStoreMetricMapper dailyStoreMetricMapper) {
        this.sysUserMapper = sysUserMapper;
        this.storeRankingMapper = storeRankingMapper;
        this.dailyStoreMetricMapper = dailyStoreMetricMapper;
    }

    public Map<String, Object> getUserInfo(Long storeId) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStoreId, storeId)
                        .last("LIMIT 1"));

        Map<String, Object> info = new HashMap<>();
        info.put("name", user.getName());
        info.put("storeName", user.getStoreName());
        info.put("storeId", user.getStoreId());
        return info;
    }

    public KpiResponse getKpi(Long storeId) {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        DailyStoreMetric todayMetric = dailyStoreMetricMapper.selectOne(
                new LambdaQueryWrapper<DailyStoreMetric>()
                        .eq(DailyStoreMetric::getStoreId, storeId)
                        .eq(DailyStoreMetric::getStatDate, today)
                        .last("LIMIT 1"));

        if (todayMetric == null) {
            return new KpiResponse();
        }

        DailyStoreMetric yesterdayMetric = dailyStoreMetricMapper.selectOne(
                new LambdaQueryWrapper<DailyStoreMetric>()
                        .eq(DailyStoreMetric::getStoreId, storeId)
                        .eq(DailyStoreMetric::getStatDate, yesterday)
                        .last("LIMIT 1"));

        KpiResponse kpi = new KpiResponse();
        kpi.setTodayRevenue(todayMetric.getRevenue().intValue());
        kpi.setTodayOrders(todayMetric.getOrdersCount());
        kpi.setTodayCustomers(todayMetric.getCustomersCount());

        if (yesterdayMetric != null) {
            kpi.setRevenueChange(calcChange(todayMetric.getRevenue(), yesterdayMetric.getRevenue()));
            kpi.setOrdersChange(calcChange(
                    new BigDecimal(todayMetric.getOrdersCount()),
                    new BigDecimal(yesterdayMetric.getOrdersCount())));
            kpi.setCustomersChange(calcChange(
                    new BigDecimal(todayMetric.getCustomersCount()),
                    new BigDecimal(yesterdayMetric.getCustomersCount())));

            Integer todayRank = dailyStoreMetricMapper.getTodayRank(storeId, today);
            Integer yesterdayRank = dailyStoreMetricMapper.getTodayRank(storeId, yesterday);
            kpi.setStoreRank(todayRank);
            if (todayRank != null && yesterdayRank != null) {
                kpi.setRankChange(yesterdayRank - todayRank);
            }
        } else {
            Integer todayRank = dailyStoreMetricMapper.getTodayRank(storeId, today);
            kpi.setStoreRank(todayRank);
        }

        // Monthly aggregates
        LocalDate startOfMonth = YearMonth.from(today).atDay(1);
        List<DailyStoreMetric> monthMetrics = dailyStoreMetricMapper.selectList(
                new LambdaQueryWrapper<DailyStoreMetric>()
                        .eq(DailyStoreMetric::getStoreId, storeId)
                        .between(DailyStoreMetric::getStatDate, startOfMonth, today));

        int monthRevenue = monthMetrics.stream()
                .mapToInt(m -> m.getRevenue().intValue())
                .sum();
        int monthOrders = monthMetrics.stream()
                .mapToInt(DailyStoreMetric::getOrdersCount)
                .sum();

        kpi.setMonthRevenue(monthRevenue);
        kpi.setMonthOrders(monthOrders);
        kpi.setMonthRank(dailyStoreMetricMapper.getMonthRank(storeId, startOfMonth, today));

        return kpi;
    }

    private BigDecimal calcChange(BigDecimal todayVal, BigDecimal yesterdayVal) {
        if (yesterdayVal.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return todayVal.subtract(yesterdayVal)
                .divide(yesterdayVal, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(1, RoundingMode.HALF_UP);
    }

    public List<RankingItemResponse> getRankings() {
        List<StoreRanking> rankings = storeRankingMapper.selectList(
                new LambdaQueryWrapper<StoreRanking>()
                        .orderByAsc(StoreRanking::getRank));

        return rankings.stream()
                .map(r -> new RankingItemResponse(
                        r.getRank(),
                        r.getStoreName(),
                        r.getRevenue().intValue()))
                .collect(Collectors.toList());
    }
}
