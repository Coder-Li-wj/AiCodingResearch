package com.demo.controller;

import com.demo.common.Result;
import com.demo.dto.KpiResponse;
import com.demo.dto.RankingItemResponse;
import com.demo.service.HomeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping("/user-info")
    public Result<Map<String, Object>> userInfo() {
        Long storeId = getCurrentStoreId();
        return Result.ok(homeService.getUserInfo(storeId));
    }

    @GetMapping("/kpi")
    public Result<KpiResponse> kpi() {
        Long storeId = getCurrentStoreId();
        return Result.ok(homeService.getKpi(storeId));
    }

    @GetMapping("/ranking")
    public Result<Map<String, Object>> ranking() {
        List<RankingItemResponse> rankings = homeService.getRankings();
        Map<String, Object> result = new HashMap<>();
        result.put("rankings", rankings);
        return Result.ok(result);
    }

    private Long getCurrentStoreId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getCredentials();
    }
}
