USE campus_market;

-- 演示账号：demo / 123456，密码为 BCrypt 加密结果
INSERT INTO sys_user (id, username, password, nickname, phone, role, status)
VALUES (1, 'demo', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '演示同学', '13800000000', 'USER', 1);

INSERT INTO category (id, name, sort, status) VALUES
(1, '教材书籍', 10, 1),
(2, '数码配件', 20, 1),
(3, '生活用品', 30, 1),
(4, '运动户外', 40, 1),
(5, '代步出行', 50, 1);

INSERT INTO product (seller_id, category_id, title, description, price, original_price, images, status, view_count)
VALUES
(1, 1, 'Java 后端学习教材套装', '九成新，含 Java 基础、Spring Boot、MySQL 相关书籍，校内可自提。', 69.00, 199.00, NULL, 1, 128),
(1, 2, '机械键盘 87 键', '换键盘出，按键正常，支持热插拔，附赠数据线。', 129.00, 299.00, NULL, 1, 256),
(1, 4, '公路车骑行头盔 M 码', '无摔车，内衬可拆洗，适合头围 55-58cm。', 45.00, 129.00, NULL, 1, 86),
(1, 3, '宿舍桌面收纳架', '三层白色收纳架，毕业搬宿舍便宜出。', 15.90, 49.00, NULL, 1, 42);
