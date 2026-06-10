-- 清理旧数据（TRUNCATE 重置自增计数器，确保 ID 一致）
TRUNCATE TABLE daily_store_metrics;
TRUNCATE TABLE store_ranking;
TRUNCATE TABLE store_account;
TRUNCATE TABLE wallet;

-- 门店排名种子数据
INSERT INTO store_ranking (store_id, store_name, `rank`, revenue, stat_date) VALUES
(1, '朝阳旗舰店', 1, 68420, CURRENT_DATE),
(2, '海淀中心店', 2, 52300, CURRENT_DATE),
(3, '西城主力店', 3, 38900, CURRENT_DATE),
(4, '东城社区店', 4, 35200, CURRENT_DATE),
(5, '南苑新店', 5, 28150, CURRENT_DATE),
(6, '丰台万达店', 6, 25600, CURRENT_DATE),
(7, '通州新城店', 7, 23800, CURRENT_DATE),
(8, '昌平回龙观店', 8, 21200, CURRENT_DATE),
(9, '大兴天宫院店', 9, 18900, CURRENT_DATE),
(10, '石景山万达店', 10, 16500, CURRENT_DATE),
(11, '顺义中央店', 11, 14200, CURRENT_DATE),
(12, '房山长阳店', 12, 12100, CURRENT_DATE);

-- 每日门店经营指标种子数据（12门店 × 31天）
INSERT INTO daily_store_metrics (store_id, store_name, stat_date, revenue, orders_count, customers_count)
SELECT
    s.store_id,
    s.store_name,
    d.stat_date,
    s.base_revenue + (FLOOR(RAND(s.store_id * 1000 + d.day_offset + 1) * s.volatility) - s.volatility / 2) AS revenue,
    (s.base_revenue + (FLOOR(RAND(s.store_id * 1000 + d.day_offset + 2) * s.volatility) - s.volatility / 2)) / 150 AS orders_count,
    (s.base_revenue + (FLOOR(RAND(s.store_id * 1000 + d.day_offset + 3) * s.volatility) - s.volatility / 2)) / 150 * 0.7 AS customers_count
FROM (
    SELECT 1 AS store_id, '朝阳旗舰店' AS store_name, 68000 AS base_revenue, 10000 AS volatility
    UNION ALL SELECT 2, '海淀中心店', 52000, 8000
    UNION ALL SELECT 3, '西城主力店', 39000, 6000
    UNION ALL SELECT 4, '东城社区店', 35000, 5000
    UNION ALL SELECT 5, '南苑新店', 28000, 4000
    UNION ALL SELECT 6, '丰台万达店', 25000, 4000
    UNION ALL SELECT 7, '通州新城店', 23000, 3500
    UNION ALL SELECT 8, '昌平回龙观店', 21000, 3500
    UNION ALL SELECT 9, '大兴天宫院店', 19000, 3000
    UNION ALL SELECT 10, '石景山万达店', 16000, 3000
    UNION ALL SELECT 11, '顺义中央店', 14000, 2500
    UNION ALL SELECT 12, '房山长阳店', 12000, 2500
) s
CROSS JOIN (
    SELECT DATE_SUB(CURRENT_DATE, INTERVAL n DAY) AS stat_date, n AS day_offset
    FROM (
        SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
        UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12 UNION ALL SELECT 13 UNION ALL SELECT 14
        UNION ALL SELECT 15 UNION ALL SELECT 16 UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19
        UNION ALL SELECT 20 UNION ALL SELECT 21 UNION ALL SELECT 22 UNION ALL SELECT 23 UNION ALL SELECT 24
        UNION ALL SELECT 25 UNION ALL SELECT 26 UNION ALL SELECT 27 UNION ALL SELECT 28 UNION ALL SELECT 29
        UNION ALL SELECT 30
    ) nums
) d;

-- 钱包种子数据
INSERT INTO wallet (user_id, recharge_balance) VALUES (1, 4380.50);

-- 门店账户种子数据
INSERT INTO store_account (wallet_id, store_id, store_name, balance, need_recharge, pending_payment) VALUES
(1, 1, '朝阳旗舰店', 28000.00, 1200.00, 800.00),
(1, 2, '海淀中心店', 20000.00, 1300.00, 700.00);
