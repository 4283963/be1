INSERT INTO sensors (id, sensor_id, area_name, type, threshold, pos_x, pos_y, online, created_at, updated_at) VALUES
(1, 'SENSOR-A1', 'A区-生鲜区', 'water_depth', 5.00, 0.15, 0.25, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'SENSOR-A2', 'A区-生鲜区', 'humidity', 80.00, 0.35, 0.25, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'SENSOR-A3', 'A区-冷藏区', 'water_depth', 5.00, 0.55, 0.25, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'SENSOR-A4', 'A区-冷藏区', 'humidity', 80.00, 0.75, 0.25, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'SENSOR-B1', 'B区-干货区', 'water_depth', 5.00, 0.15, 0.65, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'SENSOR-B2', 'B区-干货区', 'humidity', 80.00, 0.35, 0.65, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'SENSOR-B3', 'B区-仓储区', 'water_depth', 5.00, 0.55, 0.65, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'SENSOR-B4', 'B区-仓储区', 'humidity', 80.00, 0.75, 0.65, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO threshold_config (id, area_name, water_depth_threshold, humidity_threshold, updated_at) VALUES
(1, 'A区-生鲜区', 5.00, 80.00, CURRENT_TIMESTAMP),
(2, 'A区-冷藏区', 5.00, 80.00, CURRENT_TIMESTAMP),
(3, 'B区-干货区', 5.00, 80.00, CURRENT_TIMESTAMP),
(4, 'B区-仓储区', 5.00, 80.00, CURRENT_TIMESTAMP);
