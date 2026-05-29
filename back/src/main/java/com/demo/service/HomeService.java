package com.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.entity.SysUser;
import com.demo.entity.StoreRanking;
import com.demo.mapper.StoreRankingMapper;
import com.demo.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HomeService {

    private final SysUserMapper sysUserMapper;
    private final StoreRankingMapper storeRankingMapper;

    public HomeService(SysUserMapper sysUserMapper, StoreRankingMapper storeRankingMapper) {
        this.sysUserMapper = sysUserMapper;
        this.storeRankingMapper = storeRankingMapper;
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
        KpiResponse kpi = new KpiResponse();
        kpi.setTodayRevenue(12580);
        kpi.setRevenueChange(new BigDecimal("12.5"));
        kpi.setTodayOrders(86);
        kpi.setOrdersChange(new BigDecimal("8.3"));
        kpi.setTodayCustomers(62);
        kpi.setCustomersChange(new BigDecimal("-3.1"));
        kpi.setStoreRank(12);
        kpi.setRankChange(2);
        kpi.setMonthRevenue(386000);
        kpi.setMonthOrders(2486);
        kpi.setMonthRank(12);
        return kpi;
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
