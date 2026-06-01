package com.demo.service;

import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.entity.DailyStoreMetric;
import com.demo.entity.StoreRanking;
import com.demo.entity.SysUser;
import com.demo.mapper.DailyStoreMetricMapper;
import com.demo.mapper.StoreRankingMapper;
import com.demo.mapper.SysUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeServiceTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private StoreRankingMapper storeRankingMapper;

    @Mock
    private DailyStoreMetricMapper dailyStoreMetricMapper;

    private HomeService homeService;

    @BeforeEach
    void setUp() {
        homeService = new HomeService(sysUserMapper, storeRankingMapper, dailyStoreMetricMapper);
    }

    @Test
    void getUserInfoShouldReturnUserData() {
        SysUser user = new SysUser();
        user.setName("张建国");
        user.setStoreName("朝阳旗舰店");
        user.setStoreId(1L);

        when(sysUserMapper.selectOne(any())).thenReturn(user);

        Map<String, Object> info = homeService.getUserInfo(1L);

        assertEquals("张建国", info.get("name"));
        assertEquals("朝阳旗舰店", info.get("storeName"));
        assertEquals(1L, info.get("storeId"));
    }

    // ========== KPI tests with real data queries ==========

    @Test
    void getKpiShouldReturnTodayMetricsFromDatabase() {
        DailyStoreMetric today = metric(1L, "朝阳旗舰店", LocalDate.now(), 12580, 86, 62);
        DailyStoreMetric yesterday = metric(1L, "朝阳旗舰店", LocalDate.now().minusDays(1), 11200, 80, 65);
        List<DailyStoreMetric> monthData = Arrays.asList(today, yesterday);

        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(today, yesterday);
        when(dailyStoreMetricMapper.selectList(any())).thenReturn(monthData);
        when(dailyStoreMetricMapper.getTodayRank(any(), any())).thenReturn(12);
        when(dailyStoreMetricMapper.getMonthRank(any(), any(), any())).thenReturn(12);

        KpiResponse kpi = homeService.getKpi(1L);

        assertNotNull(kpi);
        assertEquals(12580, kpi.getTodayRevenue());
        assertEquals(86, kpi.getTodayOrders());
        assertEquals(62, kpi.getTodayCustomers());
    }

    @Test
    void getKpiShouldCalculateChangeRates() {
        DailyStoreMetric today = metric(1L, "朝阳旗舰店", LocalDate.now(), 12580, 86, 62);
        DailyStoreMetric yesterday = metric(1L, "朝阳旗舰店", LocalDate.now().minusDays(1), 11200, 80, 65);
        List<DailyStoreMetric> monthData = Arrays.asList(today, yesterday);

        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(today, yesterday);
        when(dailyStoreMetricMapper.selectList(any())).thenReturn(monthData);
        when(dailyStoreMetricMapper.getTodayRank(any(), any())).thenReturn(12);
        when(dailyStoreMetricMapper.getMonthRank(any(), any(), any())).thenReturn(12);

        KpiResponse kpi = homeService.getKpi(1L);

        // (12580-11200)/11200*100 = 12.3
        assertEquals(0, new BigDecimal("12.3").compareTo(kpi.getRevenueChange()));
        // (86-80)/80*100 = 7.5
        assertEquals(0, new BigDecimal("7.5").compareTo(kpi.getOrdersChange()));
        // (62-65)/65*100 = -4.6
        assertEquals(0, new BigDecimal("-4.6").compareTo(kpi.getCustomersChange()));
    }

    @Test
    void getKpiShouldReturnNullChangesWhenNoYesterdayData() {
        DailyStoreMetric today = metric(1L, "朝阳旗舰店", LocalDate.now(), 12580, 86, 62);
        List<DailyStoreMetric> monthData = Collections.singletonList(today);

        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(today, null);
        when(dailyStoreMetricMapper.selectList(any())).thenReturn(monthData);
        when(dailyStoreMetricMapper.getTodayRank(any(), any())).thenReturn(12);
        when(dailyStoreMetricMapper.getMonthRank(any(), any(), any())).thenReturn(12);

        KpiResponse kpi = homeService.getKpi(1L);

        assertNull(kpi.getRevenueChange());
        assertNull(kpi.getOrdersChange());
        assertNull(kpi.getCustomersChange());
        assertNull(kpi.getRankChange());
    }

    @Test
    void getKpiShouldReturnNullWhenNoTodayData() {
        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(null);

        KpiResponse kpi = homeService.getKpi(1L);

        assertNull(kpi.getTodayRevenue());
        assertNull(kpi.getTodayOrders());
        assertNull(kpi.getTodayCustomers());
    }

    @Test
    void getKpiShouldCalculateRankChangeCorrectly() {
        DailyStoreMetric today = metric(1L, "朝阳旗舰店", LocalDate.now(), 12580, 86, 62);
        DailyStoreMetric yesterday = metric(1L, "朝阳旗舰店", LocalDate.now().minusDays(1), 11200, 80, 65);
        List<DailyStoreMetric> monthData = Arrays.asList(today, yesterday);

        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(today, yesterday);
        when(dailyStoreMetricMapper.selectList(any())).thenReturn(monthData);
        // Today rank 5, yesterday rank 10 → rankChange = 5 (上升)
        when(dailyStoreMetricMapper.getTodayRank(any(), any())).thenReturn(5, 10);
        when(dailyStoreMetricMapper.getMonthRank(any(), any(), any())).thenReturn(12);

        KpiResponse kpi = homeService.getKpi(1L);

        assertEquals(5, kpi.getStoreRank());
        assertEquals(5, kpi.getRankChange());
    }

    @Test
    void getKpiShouldCalculateMonthAggregates() {
        DailyStoreMetric day1 = metric(1L, "朝阳旗舰店", LocalDate.now().minusDays(2), 10000, 70, 50);
        DailyStoreMetric day2 = metric(1L, "朝阳旗舰店", LocalDate.now().minusDays(1), 12000, 80, 55);
        DailyStoreMetric today = metric(1L, "朝阳旗舰店", LocalDate.now(), 11000, 75, 52);
        List<DailyStoreMetric> monthData = Arrays.asList(day1, day2, today);

        when(dailyStoreMetricMapper.selectOne(any())).thenReturn(today, day2);
        when(dailyStoreMetricMapper.selectList(any())).thenReturn(monthData);
        when(dailyStoreMetricMapper.getTodayRank(any(), any())).thenReturn(1);
        when(dailyStoreMetricMapper.getMonthRank(any(), any(), any())).thenReturn(1);

        KpiResponse kpi = homeService.getKpi(1L);

        // 10000 + 12000 + 11000 = 33000
        assertEquals(33000, kpi.getMonthRevenue());
        // 70 + 80 + 75 = 225
        assertEquals(225, kpi.getMonthOrders());
    }

    // ========== Ranking tests (unchanged logic) ==========

    @Test
    void getRankingsShouldReturnOrderedList() {
        StoreRanking r1 = createRanking(1L, "朝阳旗舰店", 1, 68420);
        StoreRanking r2 = createRanking(2L, "海淀中心店", 2, 52300);

        when(storeRankingMapper.selectList(any())).thenReturn(Arrays.asList(r1, r2));

        List<RankingItemResponse> rankings = homeService.getRankings();

        assertEquals(2, rankings.size());
        assertEquals(1, rankings.get(0).getRank());
        assertEquals("朝阳旗舰店", rankings.get(0).getStoreName());
        assertEquals(68420, rankings.get(0).getRevenue());
        assertEquals(2, rankings.get(1).getRank());
    }

    // ========== Helpers ==========

    private DailyStoreMetric metric(Long storeId, String storeName, LocalDate date, int revenue, int orders, int customers) {
        DailyStoreMetric m = new DailyStoreMetric();
        m.setStoreId(storeId);
        m.setStoreName(storeName);
        m.setStatDate(date);
        m.setRevenue(new BigDecimal(revenue));
        m.setOrdersCount(orders);
        m.setCustomersCount(customers);
        return m;
    }

    private StoreRanking createRanking(Long storeId, String name, int rank, int revenue) {
        StoreRanking r = new StoreRanking();
        r.setStoreId(storeId);
        r.setStoreName(name);
        r.setRank(rank);
        r.setRevenue(new BigDecimal(revenue));
        return r;
    }
}
