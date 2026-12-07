-- 演示数据（所有账号密码均为 123456）
USE campus_market;

-- 测试账号：管理员 admin / 123456；学生 2022001、2022002 / 123456
INSERT INTO user (id, student_no, nickname, password, phone, role) VALUES
(1, 'admin',   '管理员',  '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', '13800000000', 1),
(2, '2022001', '张同学', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', '13800000001', 0),
(3, '2022002', '李同学', '$2a$10$EblZqNptyYvcLm/VwDCVAuBjzZOI7khzdyGPBr08PpIi0na624b8.', '13800000002', 0);

INSERT INTO category (id, name, parent_id, sort) VALUES
(1,'教材书籍',0,1),(2,'电子产品',0,2),(3,'生活用品',0,3),
(4,'运动器材',0,4),(5,'代步工具',0,5),(9,'其他',0,9);

-- 8件演示物品（含1件待审核供管理员审核演示）
INSERT INTO item (id, seller_id, category_id, title, price, description, images, status, cond) VALUES
(1, 2, 1, '高等数学(第七版)上下册', 25.00, '九成新，有少量笔记，考研复习可参考', '/uploads/demo/1.png', 1, 1),
(2, 2, 2, '小米手环7 全套',        99.00, '用了半年，功能完好，配件齐全',       '/uploads/demo/2.png', 1, 2),
(3, 3, 3, '宿舍折叠晾衣架',        15.00, '全新多余，毕业清仓',                 '/uploads/demo/3.png', 1, 0),
(4, 3, 2, '罗技无线鼠标 M185',     39.00, '电池供电，灵敏度好',                 '/uploads/demo/4.png', 1, 2),
(5, 2, 4, '羽毛球拍 尤尼克斯',    120.00, '单拍，附拍套，线无断',               '/uploads/demo/5.png', 1, 1),
(6, 3, 5, '捷安特自行车 ATX660',  450.00, '骑了一学期，刹车已调试',             '/uploads/demo/6.png', 1, 3),
(7, 2, 1, '数据结构(C语言版)',      12.00, '严蔚敏版，无笔记',                   '/uploads/demo/7.png', 1, 1),
(8, 3, 2, '蓝牙音箱 小米小钢炮',    55.00, '音质好，续航8小时，待审核',          '/uploads/demo/8.png', 0, 1);

-- 订单演示：一笔已完成、一笔待确认
INSERT INTO orders (buyer_id, seller_id, item_id, amount, status) VALUES
(3, 2, 7, 12.00, 2),
(3, 2, 1, 25.00, 0);

INSERT INTO favorite (user_id, item_id) VALUES (3, 2), (2, 6);

INSERT INTO message (from_id, to_id, item_id, content) VALUES
(3, 2, 1, '同学你好，高数书还在吗？'),
(2, 3, 1, '在的，今晚7点图书馆门口交易？'),
(3, 2, 1, '好的，不见不散');

INSERT INTO audit_record (item_id, auditor_id, result, reason) VALUES (1, 1, 1, '信息完整，通过');
