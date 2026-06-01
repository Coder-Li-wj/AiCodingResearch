package com.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.demo.entity.DailyStoreMetric;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

@Mapper
public interface DailyStoreMetricMapper extends BaseMapper<DailyStoreMetric> {

    @Select("SELECT rnk FROM (SELECT store_id, RANK() OVER (ORDER BY revenue DESC) AS rnk "
            + "FROM daily_store_metrics WHERE stat_date = #{date}) t "
            + "WHERE store_id = #{storeId}")
    Integer getTodayRank(@Param("storeId") Long storeId, @Param("date") LocalDate date);

    @Select("SELECT rnk FROM (SELECT store_id, RANK() OVER (ORDER BY SUM(revenue) DESC) AS rnk "
            + "FROM daily_store_metrics WHERE stat_date BETWEEN #{startDate} AND #{endDate} "
            + "GROUP BY store_id) t WHERE store_id = #{storeId}")
    Integer getMonthRank(@Param("storeId") Long storeId,
                         @Param("startDate") LocalDate startDate,
                         @Param("endDate") LocalDate endDate);
}
