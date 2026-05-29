package com.demo.service;

import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.entity.StoreRanking;
import com.demo.entity.SysUser;
import com.demo.mapper.StoreRankingMapper;
import com.demo.mapper.SysUserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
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

    private HomeService homeService;

    @BeforeEach
    void setUp() {
        homeService = new HomeService(sysUserMapper, storeRankingMapper);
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

    @Test
    void getKpiShouldReturnAllFields() {
        KpiResponse kpi = homeService.getKpi(1L);

        assertNotNull(kpi);
        assertEquals(12580, kpi.getTodayRevenue());
        assertEquals(new BigDecimal("12.5"), kpi.getRevenueChange());
        assertEquals(386000, kpi.getMonthRevenue());
        assertEquals(2486, kpi.getMonthOrders());
        assertEquals(12, kpi.getMonthRank());
    }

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

    private StoreRanking createRanking(Long storeId, String name, int rank, int revenue) {
        StoreRanking r = new StoreRanking();
        r.setStoreId(storeId);
        r.setStoreName(name);
        r.setRank(rank);
        r.setRevenue(new BigDecimal(revenue));
        return r;
    }
}
