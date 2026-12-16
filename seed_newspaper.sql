-- 综合阅览补数：报文阅览写入 audio 表（message_view 是视图，由多张报文表 union 而成）
INSERT INTO 1368_bgan.audio
(file_no, system_type, satellite_id, mode_no, l_down_freq, l_up_freq, signal_bcnid, signal_tbcnid,
 user_bcnid, user_tbcnid, spot_beam_id, service_type, service_code, call_direction, ue_class_id,
 ciphering_flag, imsi, tmsi, imei, imeisv, ptmsi, caller_number, called_number, pdp_address,
 longitude, latitude, importance_level, start_time, end_time, file_type, create_time, voice_duration)
WITH RECURSIVE seq AS (SELECT 0 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 29)
SELECT CONCAT('FILE', 900000 + n), 'B', 18, '1',
       CAST(1626500000 + MOD(n, 8) * 1000000 AS CHAR), CAST(1545000000 + MOD(n, 8) * 1000000 AS CHAR),
       'B101', LPAD(101 + MOD(n, 8), 3, '0'), 'UB101', LPAD(101 + MOD(n, 8), 3, '0'),
       241 + MOD(n, 8), 1, ELT(1 + MOD(n, 5), 1, 2, 5, 6, 7), MOD(n, 2), 12, 1,
       CONCAT('2341500000000', 1 + MOD(n, 8)), LPAD(HEX(6144 + MOD(n, 8)), 8, '0'),
       CONCAT('86500000000000', 1 + MOD(n, 8)), CONCAT('86500000000000', 1 + MOD(n, 8), '1'),
       LPAD(HEX(6144 + MOD(n, 8)), 8, '0'),
       CONCAT('008613900002', LPAD(MOD(n, 30), 2, '0')),
       CONCAT('008613900012', LPAD(MOD(n, 30), 2, '0')),
       CONCAT('10.30.1.', 20 + MOD(n, 20)),
       121.40 + MOD(n, 20) * 0.01, 31.20 + MOD(n, 20) * 0.005, 2,
       DATE_ADD(UTC_TIMESTAMP(), INTERVAL (n - 120) MINUTE),
       DATE_ADD(UTC_TIMESTAMP(), INTERVAL (n - 120) MINUTE) + INTERVAL 45 SECOND,
       1, NOW(), 30 + n
FROM seq;

INSERT INTO 1368_bgan.b_user_info (name, description, country, create_user_name, create_user_id, create_time, update_time, important_level)
WITH RECURSIVE seq AS (SELECT 0 AS n UNION ALL SELECT n + 1 FROM seq WHERE n < 7)
SELECT CONCAT('模拟目标-', n + 1),
       ELT(1 + n, '模拟重点用户，中国', '模拟重点用户，中国', '模拟重点用户，俄罗斯', '模拟重点用户，印度',
           '模拟重点用户，越南', '模拟重点用户，菲律宾', '模拟重点用户，马来西亚', '模拟重点用户，印度尼西亚'),
       ELT(1 + n, '中国', '中国', '俄罗斯', '印度', '越南', '菲律宾', '马来西亚', '印度尼西亚'),
       'admin', 1, NOW(), NOW(), 1 + MOD(n, 3)
FROM seq;

INSERT INTO 1368_bgan.sim_card_info (imsi, b_user_id, satellite_id, spot_beam_id, update_time)
SELECT CONCAT('2341500000000', CAST(SUBSTRING(name, 6) AS UNSIGNED)), id, 18,
       240 + CAST(SUBSTRING(name, 6) AS UNSIGNED), NOW()
FROM 1368_bgan.b_user_info WHERE name LIKE '模拟目标-%';

INSERT INTO 1368_bgan.b_device_info (imei, imeisv, ue_class, cipher_flag, b_user_id, satellite_id, spot_beam_id, update_time)
SELECT CONCAT('86500000000000', CAST(SUBSTRING(name, 6) AS UNSIGNED)),
       CONCAT('86500000000000', CAST(SUBSTRING(name, 6) AS UNSIGNED), '1'),
       12, '1', id, 18, 240 + CAST(SUBSTRING(name, 6) AS UNSIGNED), NOW()
FROM 1368_bgan.b_user_info WHERE name LIKE '模拟目标-%';
