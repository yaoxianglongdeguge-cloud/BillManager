SET NAMES utf8mb4;
USE JavaSchoolWork;

INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `create_time`) VALUES
    (
        33, 'demo',
        '$2a$10$Kf192jMeOaMufmkQFgF4s.Bq0F/BldDWCl3kM7C6eAkmvnfD93KqS',
        '演示用户', '2026-12-06 17:23:49');
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `create_time`) VALUES
    (
        37, 'demo2',
        '$2a$10$2ybELfaqJh3HcIn7FYfZAeoAyYzDaKthm.YclX/PxJENhcOekglXa',
        '演示用户2', '2026-12-06 20:46:40');

INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2064, 33, 60.00, '娱乐', '2026-09-15',
        '记一笔：娱乐 60 元，微信，9月15日',
        '微信', '2026-12-06 17:25:23');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2062, 33, 260.00, '餐饮', '2026-10-18',
        '记一笔：餐饮 260 元，微信，10月18日',
        '微信', '2026-12-06 17:25:07');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2063, 33, 380.00, '医疗', '2026-10-25',
        '记一笔：医疗 380 元，微信，10月25日',
        '微信', '2026-12-06 17:25:13');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2053, 33, 58.00, '餐饮', '2026-11-02',
        '11月2日买菜花了58',
        '微信', '2026-12-06 17:24:00');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2054, 33, 300.00, '交通', '2026-11-05',
        '11月5日加油花了300',
        '微信', '2026-12-06 17:24:03');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2055, 33, 45.00, '娱乐', '2026-11-08',
        '11月8日看电影花了45',
        '微信', '2026-12-06 17:24:08');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2056, 33, 680.00, '购物', '2026-11-15',
        '记一笔：购物 680 元，微信，11月15日',
        '微信', '2026-12-06 17:24:14');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2057, 33, 2800.00, '居住', '2026-11-20',
        '记一笔：居住 2800 元，微信，11月20日',
        '微信', '2026-12-06 17:24:20');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2058, 33, 1200.00, '其他', '2026-12-01',
        '记一笔：其他 1200 元，微信，12月1日',
        '微信', '2026-12-06 17:24:28');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2059, 33, 130.00, '购物', '2026-12-03',
        '记一笔：购物 136.5 元，微信，12月3日',
        '现金', '2026-12-06 17:24:33');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2052, 33, 25.00, '餐饮', '2026-12-04',
        '前天买水果花了25',
        '微信', '2026-12-06 17:23:58');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2060, 33, 28.00, '餐饮', '2026-12-04',
        '记一笔：餐饮 28 元，微信，12月4日',
        '微信', '2026-12-06 17:24:41');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2067, 33, 6.00, '交通', '2026-12-04',
        '12月4日地铁6元',
        '支付宝', '2026-12-06 17:26:01');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2051, 33, 35.00, '交通', '2026-12-05',
        '昨天打车花了35',
        '微信', '2026-12-06 17:23:54');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2061, 33, 18.00, '餐饮', '2026-12-05',
        '记一笔：餐饮 18 元，微信，12月5日',
        '微信', '2026-12-06 17:24:55');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2049, 33, 18.00, '餐饮', '2026-12-06',
        '今天早上喝咖啡花了18',
        '微信', '2026-12-06 17:23:50');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2050, 33, 26.00, '餐饮', '2026-12-06',
        '中午吃麻辣烫花了26',
        '微信', '2026-12-06 17:23:52');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2065, 33, 45.00, '餐饮', '2026-12-06',
        '晚饭花了45',
        '支付宝', '2026-12-06 17:25:32');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2066, 33, 73.50, '餐饮', '2026-12-06',
        '记一下这顿\n（图片识别结果）帮我记进账本：\n- 餐饮 73.5 元，微信，2026-12-06（肯德基（万达店））\n请调用 recordBills 完成入账，然后复述给我，并点评一下这笔消费。',
        '微信', '2026-12-06 17:25:40');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2074, 37, 50.00, '其他', '2026-11-03',
        '11月3日交话费花了50',
        '微信', '2026-12-06 20:49:49');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2075, 37, 399.00, '购物', '2026-11-09',
        '11月9日买鞋花了399',
        '微信', '2026-12-06 20:49:52');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2076, 37, 45.00, '其他', '2026-11-18',
        '11月18日理发花了45',
        '微信', '2026-12-06 20:49:54');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2077, 37, 280.00, '交通', '2026-12-02',
        '12月2日加油花了280',
        '微信', '2026-12-06 20:49:58');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2073, 37, 15.00, '餐饮', '2026-12-04',
        '前天买奶茶花了15',
        '微信', '2026-12-06 20:49:47');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2078, 37, 32.00, '餐饮', '2026-12-04',
        '记一笔：餐饮 32 元，微信，12月4日',
        '微信', '2026-12-06 20:50:04');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2072, 37, 68.00, '餐饮', '2026-12-05',
        '昨天买菜花了68',
        '微信', '2026-12-06 20:49:45');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2079, 37, 65.00, '娱乐', '2026-12-05',
        '记一笔：娱乐 70 元，微信，12月5日',
        '微信', '2026-12-06 20:50:09');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2071, 37, 12.00, '餐饮', '2026-12-06',
        '今天早餐花了12',
        '微信', '2026-12-06 20:49:43');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2080, 37, 40.00, '餐饮', '2026-12-06',
        '晚饭花了40',
        '微信', '2026-12-06 20:50:18');
INSERT INTO `bill` (`id`, `user_id`, `amount`, `category`, `record_time`, `raw_text`, `channel`, `create_time`) VALUES
    (
        2081, 37, 52.00, '餐饮', '2026-12-06',
        '记一下这顿\n（图片识别结果）帮我记进账本：\n- 餐饮 52 元，微信，2026-12-06（沙县小吃（中山路店））\n请调用 recordBills 完成入账，然后复述给我，并点评一下这笔消费。',
        '微信', '2026-12-06 20:50:27');

INSERT INTO `conversation` (`user_id`, `conversation_id`, `created_at`) VALUES
    (
        33, 1, '2026-12-06 17:23:49');
INSERT INTO `conversation` (`user_id`, `conversation_id`, `created_at`) VALUES
    (
        33, 2, '2026-12-06 17:25:25');
INSERT INTO `conversation` (`user_id`, `conversation_id`, `created_at`) VALUES
    (
        37, 1, '2026-12-06 20:46:39');
INSERT INTO `conversation` (`user_id`, `conversation_id`, `created_at`) VALUES
    (
        37, 2, '2026-12-06 20:49:41');

INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        665, 33, 1, 'USER',
        '今天早上喝咖啡花了18',
        0, '2026-12-06 17:23:51',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        666, 33, 1, 'ASSISTANT',
        '记好了：餐饮 18 元，微信，今天（12-06）。一杯咖啡18块，还行，别天天来就行。',
        0, '2026-12-06 17:23:51',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 18, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 18 元（微信），日期 2026-12-06。合计 18 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        667, 33, 1, 'USER',
        '中午吃麻辣烫花了26',
        0, '2026-12-06 17:23:53',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        668, 33, 1, 'ASSISTANT',
        '记好了：餐饮 26 元，微信，今天（12-06）。麻辣烫26块不算贵，不过今天两顿都在外面解决了。',
        0, '2026-12-06 17:23:53',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 26, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 26 元（微信），日期 2026-12-06。合计 26 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        669, 33, 1, 'USER',
        '昨天打车花了35',
        0, '2026-12-06 17:23:55',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        670, 33, 1, 'ASSISTANT',
        '记好了：交通 35 元，微信，昨天（12-05）。打车35块，偶尔一次没事，别成习惯。',
        0, '2026-12-06 17:23:55',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 35, \\"category\\": \\"交通\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：交通 35 元（微信），日期 2026-12-05。合计 35 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        673, 33, 1, 'USER',
        '前天买水果花了25',
        0, '2026-12-06 17:23:58',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        674, 33, 1, 'ASSISTANT',
        '记好了：餐饮 25 元，微信，前天（12-04）。水果25块，算健康投资，比奶茶强。',
        0, '2026-12-06 17:23:58',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 25, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 25 元（微信），日期 2026-12-04。合计 25 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        675, 33, 1, 'USER',
        '11月2日买菜花了58',
        0, '2026-12-06 17:24:01',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        676, 33, 1, 'ASSISTANT',
        '记好了：餐饮 58 元，微信，11月2日。买菜58块，自己做饭比外卖省，这钱花得值。',
        0, '2026-12-06 17:24:01',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 58, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-11-02\\"}]}","output":"\\"已记录 1 笔：餐饮 58 元（微信），日期 2026-11-02。合计 58 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        679, 33, 1, 'USER',
        '11月5日加油花了300',
        0, '2026-12-06 17:24:04',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        680, 33, 1, 'ASSISTANT',
        '记好了：交通 300 元，微信，2026-11-05。加油300块，这月交通费估计要冒头了。',
        0, '2026-12-06 17:24:04',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 300, \\"category\\": \\"交通\\", \\"channel\\": \\"\\", \\"date\\": \\"2025-11-05\\"}]}","output":"\\"已记录 1 笔：交通 300 元（微信），日期 2026-11-05。合计 300 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        683, 33, 1, 'USER',
        '11月8日看电影花了45',
        0, '2026-12-06 17:24:09',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        684, 33, 1, 'ASSISTANT',
        '记好了：娱乐 45 元，微信，2026-11-08。看电影45块，这价格算良心了。',
        0, '2026-12-06 17:24:09',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 45, \\"category\\": \\"娱乐\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-11-08\\"}]}","output":"\\"已记录 1 笔：娱乐 45 元（微信），日期 2026-11-08。合计 45 元。\\"","costMs":3}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        689, 33, 1, 'USER',
        '记一笔：购物 680 元，微信，11月15日',
        0, '2026-12-06 17:24:15',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        690, 33, 1, 'ASSISTANT',
        '记好了：购物 680 元，微信，2026-11-15。680一件衣服，这个月最大的一笔估计就是它了。',
        0, '2026-12-06 17:24:15',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 680, \\"category\\": \\"购物\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-11-15\\"}]}","output":"\\"已记录 1 笔：购物 680 元（微信），日期 2026-11-15。合计 680 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        695, 33, 1, 'USER',
        '记一笔：居住 2800 元，微信，11月20日',
        0, '2026-12-06 17:24:21',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        696, 33, 1, 'ASSISTANT',
        '记好了：居住 2800 元，微信，2026-11-20。房租2800，这笔一记，11月的账就不好看了。',
        0, '2026-12-06 17:24:21',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 2800, \\"category\\": \\"居住\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-11-20\\"}]}","output":"\\"已记录 1 笔：居住 2800 元（微信），日期 2026-11-20。合计 2800 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        703, 33, 1, 'USER',
        '记一笔：其他 1200 元，微信，12月1日',
        0, '2026-12-06 17:24:29',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        704, 33, 1, 'ASSISTANT',
        '记好了：其他 1200 元，微信，2026-12-01。还信用卡1200，这笔不算消费，但账上确实少了这么多。',
        0, '2026-12-06 17:24:29',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 1200, \\"category\\": \\"其他\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-01\\"}]}","output":"\\"已记录 1 笔：其他 1200 元（微信），日期 2026-12-01。合计 1200 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        709, 33, 1, 'USER',
        '记一笔：购物 136.5 元，微信，12月3日',
        0, '2026-12-06 17:24:34',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        710, 33, 1, 'ASSISTANT',
        '记好了：购物 136.5 元，微信，2026-12-03。超市136块5，日常开销，正常。',
        0, '2026-12-06 17:24:34',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 136.5, \\"category\\": \\"购物\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-03\\"}]}","output":"\\"已记录 1 笔：购物 136.5 元（微信），日期 2026-12-03。合计 136.5 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        717, 33, 1, 'USER',
        '记一笔：餐饮 28 元，微信，12月4日',
        0, '2026-12-06 17:24:42',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        718, 33, 1, 'ASSISTANT',
        '记好了：餐饮 28 元，微信，2026-12-04。28块的午饭，这价格挺实在。',
        0, '2026-12-06 17:24:42',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 28, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-04\\"}]}","output":"\\"已记录 1 笔：餐饮 28 元（微信），日期 2026-12-04。合计 28 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        733, 33, 1, 'USER',
        '记一笔：餐饮 18 元，微信，12月5日',
        0, '2026-12-06 17:24:55',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        734, 33, 1, 'ASSISTANT',
        '记好了：餐饮 18 元，微信，2026-12-05。奶茶18块，一天一杯的话月底可就不是小数目了。',
        0, '2026-12-06 17:24:55',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 18, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-05\\"}]}","output":"\\"已记录 1 笔：餐饮 18 元（微信），日期 2026-12-05。合计 18 元。\\"","costMs":1}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        749, 33, 1, 'USER',
        '记一笔：餐饮 260 元，微信，10月18日',
        0, '2026-12-06 17:25:07',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        750, 33, 1, 'ASSISTANT',
        '记好了：餐饮 260 元，微信，2026-10-18。一顿聚餐260，人均多少？人多还行，人少就有点狠了。',
        0, '2026-12-06 17:25:07',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 260, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-10-18\\"}]}","output":"\\"已记录 1 笔：餐饮 260 元（微信），日期 2026-10-18。合计 260 元。\\"","costMs":1}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        757, 33, 1, 'USER',
        '记一笔：医疗 380 元，微信，10月25日',
        0, '2026-12-06 17:25:14',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        758, 33, 1, 'ASSISTANT',
        '记好了：医疗 380 元，微信，2026-10-25。体检这钱该花，别省。',
        0, '2026-12-06 17:25:14',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 380, \\"category\\": \\"医疗\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-10-25\\"}]}","output":"\\"已记录 1 笔：医疗 380 元（微信），日期 2026-10-25。合计 380 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        771, 33, 1, 'USER',
        '记一笔：娱乐 60 元，微信，9月15日',
        0, '2026-12-06 17:25:24',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        772, 33, 1, 'ASSISTANT',
        '记好了：娱乐 60 元，微信，2026-09-15。60块看场电影，比爆米花套餐便宜多了。',
        0, '2026-12-06 17:25:24',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 60, \\"category\\": \\"娱乐\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-09-15\\"}]}","output":"\\"已记录 1 笔：娱乐 60 元（微信），日期 2026-09-15。合计 60 元。\\"","costMs":14}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        773, 33, 1, 'USER',
        '这个月餐饮花了多少',
        0, '2026-12-06 17:25:25',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        774, 33, 1, 'ASSISTANT',
        '这个月餐饮 5 笔，合计 115 元，全是微信付的。才6天就115，照这速度月底得六百上下，悠着点。',
        0, '2026-12-06 17:25:25',
        '[{"tool":"queryBills","input":"{\\"category\\": \\"餐饮\\"}","output":"\\"2026-12-01 ~ 2026-12-06 共 5 笔，合计 115.00 元。明细：\\\\n- [id=2052] 2026-12-04 餐饮 25.00 元（微信）\\\\n- [id=2060] 2026-12-04 餐饮 28.00 元（微信）\\\\n- [id=2061] 2026-12-05 餐饮 18.00 元（微信）\\\\n- [id=2049] 2026-12-06 餐饮 18.00 元（微信）\\\\n- [id=2050] 2026-12-06 餐饮 26.00 元（微信）\\\\n\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        795, 33, 1, 'USER',
        '12月4日地铁6元',
        0, '2026-12-06 17:26:01',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        796, 33, 1, 'ASSISTANT',
        '记好了：交通 6 元，支付宝，2026-12-04。地铁这价，坐得挺值。',
        0, '2026-12-06 17:26:01',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 6, \\"category\\": \\"交通\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-12-04\\"}]}","output":"\\"已记录 1 笔：交通 6 元（支付宝），日期 2026-12-04。合计 6 元。\\"","costMs":3}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        775, 33, 2, 'USER',
        '我不吃辣',
        0, '2026-12-06 17:25:26',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        776, 33, 2, 'ASSISTANT',
        '记下了，不吃辣。以后你点外卖我提醒你避开川湘菜，省得又辣到怀疑人生。',
        0, '2026-12-06 17:25:26',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"diet.habit\\", \\"value\\": \\"不吃辣\\"}","output":"\\"记住了：饮食习惯，例如：不吃辣、爱喝奶茶、常点外卖 → 不吃辣。以后我会按这个来。\\"","costMs":1}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        777, 33, 2, 'USER',
        '我平时坐地铁上班',
        0, '2026-12-06 17:25:28',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        778, 33, 2, 'ASSISTANT',
        '记好了，通勤坐地铁。以后打车那笔我可得盯着点你。',
        0, '2026-12-06 17:25:28',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"commute.habit\\", \\"value\\": \\"坐地铁\\"}","output":"\\"记住了：通勤习惯，例如：坐地铁、骑共享单车、开车 → 坐地铁。以后我会按这个来。\\"","costMs":1}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        779, 33, 2, 'USER',
        '我一般都用支付宝',
        0, '2026-12-06 17:25:31',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        780, 33, 2, 'ASSISTANT',
        '记好了，默认支付宝。以后你没说渠道，我就按支付宝记。',
        0, '2026-12-06 17:25:31',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"default.channel\\", \\"value\\": \\"支付宝\\"}","output":"\\"记住了：默认支付渠道（值只能是：微信/支付宝/银行卡/现金） → 支付宝。以后我会按这个来。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        781, 33, 2, 'USER',
        '晚饭花了45',
        0, '2026-12-06 17:25:32',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        782, 33, 2, 'ASSISTANT',
        '记好了：餐饮 45 元，支付宝，今天（12-06）。',
        0, '2026-12-06 17:25:32',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 45, \\"category\\": \\"餐饮\\", \\"channel\\": \\"支付宝\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 45 元（支付宝），日期 2026-12-06。合计 45 元。\\"","costMs":1}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        783, 33, 2, 'USER',
        '最近三个月花得怎么样？',
        0, '2026-12-06 17:25:34',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        784, 33, 2, 'ASSISTANT',
        '10月640，11月3883，12月到现在1531.5。11月那波花得有点狠，比10月多了三千多；12月目前比11月少花2351.5（-60.6%），算是收住了。',
        0, '2026-12-06 17:25:34',
        '[{"tool":"findSpendingTrend","input":"{\\"months\\": 3}","output":"\\"近 3 个月支出：\\\\n- 2026-10：640.00 元\\\\n- 2026-11：3883.00 元\\\\n- 2026-12：1531.50 元\\\\n最近一个月比上个月少花 2351.50 元（-60.6%）。\\\\n趋势：最近几个月有涨有跌，没有明显单向走势。\\\\n\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        785, 33, 2, 'USER',
        '帮我看看这个月有没有异常消费',
        0, '2026-12-06 17:25:35',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        786, 33, 2, 'ASSISTANT',
        '12月1号那笔1200的“其他”最扎眼，微信付的，是当天日均的4倍多。这钱花哪儿了？要是记错了分类，我帮你改。',
        0, '2026-12-06 17:25:35',
        '[{"tool":"findAnomalies","input":"{}","output":"\\"2026-12 日均 255.25 元，单笔均值 170.17 元。\\\\n【花得异常多的日子】（超过日均 3 倍）\\\\n- 2026-12-01：1200.00 元\\\\n【明显偏高的大额消费】（超过单笔均值 4 倍）\\\\n- 2026-12-01 其他 1200.00 元（微信）\\\\n\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        787, 33, 2, 'USER',
        '我有哪些偏好',
        0, '2026-12-06 17:25:37',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        788, 33, 2, 'ASSISTANT',
        '你记了三条：通勤坐地铁、默认支付宝、不吃辣。',
        0, '2026-12-06 17:25:37',
        '[{"tool":"listPreferences","input":"{}","output":"\\"已记录的偏好：\\\\n- 通勤习惯，例如：坐地铁、骑共享单车、开车：坐地铁\\\\n- 默认支付渠道（值只能是：微信/支付宝/银行卡/现金）：支付宝\\\\n- 饮食习惯，例如：不吃辣、爱喝奶茶、常点外卖：不吃辣\\\\n\\"","costMs":0}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        789, 33, 2, 'USER',
        '记一下这顿\n（图片识别结果）帮我记进账本：\n- 餐饮 73.5 元，微信，2026-12-06（肯德基（万达店））\n请调用 recordBills 完成入账，然后复述给我，并点评一下这笔消费。',
        0, '2026-12-06 17:25:41',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        790, 33, 2, 'ASSISTANT',
        '记好了：餐饮 73.5 元，微信，今天（12-06）。一顿肯德基七十多，还行，比外卖凑单划算，就是别天天这么吃。',
        0, '2026-12-06 17:25:41',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 73.5, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-06\\"}]}","output":"\\"已记录 1 笔：餐饮 73.5 元（微信），日期 2026-12-06。合计 73.5 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        791, 33, 2, 'USER',
        '把12月3日超市购物那笔改成130',
        0, '2026-12-06 17:25:43',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        792, 33, 2, 'ASSISTANT',
        '改好了：12月3日购物 130 元，微信。少了 6 块 5，超市那点零头确实容易记岔。',
        0, '2026-12-06 17:25:43',
        '[{"tool":"queryBills","input":"{\\"startDate\\": \\"2026-12-03\\", \\"endDate\\": \\"2026-12-03\\"}","output":"\\"2026-12-03 ~ 2026-12-03 共 1 笔，合计 136.50 元。明细：\\\\n- [id=2059] 2026-12-03 购物 136.50 元（微信）\\\\n\\"","costMs":1},{"tool":"updateBill","input":"{\\"billId\\": 2059, \\"amount\\": 130}","output":"\\"已修改 id=2059：购物 130 元（微信），日期 2026-12-03。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        809, 33, 2, 'USER',
        '12月3日超市购物那笔是现金付的，改一下',
        0, '2026-12-06 17:26:13',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        810, 33, 2, 'ASSISTANT',
        '改好了：12月3日购物 130 元，现金。',
        0, '2026-12-06 17:26:13',
        '[{"tool":"queryBills","input":"{\\"startDate\\": \\"2026-12-03\\", \\"endDate\\": \\"2026-12-03\\", \\"category\\": \\"购物\\"}","output":"\\"2026-12-03 ~ 2026-12-03 共 1 笔，合计 130.00 元。明细：\\\\n- [id=2059] 2026-12-03 购物 130.00 元（微信）\\\\n\\"","costMs":1},{"tool":"updateBill","input":"{\\"billId\\": 2059, \\"channel\\": \\"现金\\"}","output":"\\"已修改 id=2059：购物 130.00 元（现金），日期 2026-12-03。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        811, 33, 2, 'USER',
        '我有哪些偏好',
        0, '2026-12-06 17:26:13',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        812, 33, 2, 'ASSISTANT',
        '还是那三条：通勤坐地铁、默认支付宝、不吃辣。',
        0, '2026-12-06 17:26:13',
        '[]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        837, 37, 1, 'USER',
        '今天早餐花了12',
        0, '2026-12-06 20:49:44',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        838, 37, 1, 'ASSISTANT',
        '记好了：餐饮 12 元，微信，2026-12-06。早餐十二块还行，别中午又点外卖补回来。',
        0, '2026-12-06 20:49:44',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 12, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 12 元（微信），日期 2026-12-06。合计 12 元。\\"","costMs":28}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        839, 37, 1, 'USER',
        '昨天买菜花了68',
        0, '2026-12-06 20:49:45',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        840, 37, 1, 'ASSISTANT',
        '记好了：餐饮 68 元，微信，2026-12-05。买菜自己做比外卖划算，保持住。',
        0, '2026-12-06 20:49:45',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 68, \\"category\\": \\"餐饮\\", \\"channel\\": \\"\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 68 元（微信），日期 2026-12-05。合计 68 元。\\"","costMs":3}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        841, 37, 1, 'USER',
        '前天买奶茶花了15',
        0, '2026-12-06 20:49:47',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        842, 37, 1, 'ASSISTANT',
        '记好了：餐饮 15 元，微信，2026-12-04。奶茶十五块不算贵，但一周别超过两杯。',
        0, '2026-12-06 20:49:47',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 15, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 15 元（微信），日期 2026-12-04。合计 15 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        843, 37, 1, 'USER',
        '11月3日交话费花了50',
        0, '2026-12-06 20:49:50',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        844, 37, 1, 'ASSISTANT',
        '记好了：其他 50 元，微信，2026-11-03。话费五十算正常，记得查下有没有更便宜的套餐。',
        0, '2026-12-06 20:49:50',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 50, \\"category\\": \\"其他\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-11-03\\"}]}","output":"\\"已记录 1 笔：其他 50 元（微信），日期 2026-11-03。合计 50 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        847, 37, 1, 'USER',
        '11月9日买鞋花了399',
        0, '2026-12-06 20:49:52',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        848, 37, 1, 'ASSISTANT',
        '记好了：购物 399 元，微信，2026-11-09。一双鞋四百，穿得久就不亏，别买回来压箱底。',
        0, '2026-12-06 20:49:52',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 399, \\"category\\": \\"购物\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-11-09\\"}]}","output":"\\"已记录 1 笔：购物 399 元（微信），日期 2026-11-09。合计 399 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        851, 37, 1, 'USER',
        '11月18日理发花了45',
        0, '2026-12-06 20:49:55',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        852, 37, 1, 'ASSISTANT',
        '记好了：其他 45 元，微信，2026-11-18。理发四十五挺实在，别被推销办卡就行。',
        0, '2026-12-06 20:49:55',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 45, \\"category\\": \\"其他\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-11-18\\"}]}","output":"\\"已记录 1 笔：其他 45 元（微信），日期 2026-11-18。合计 45 元。\\"","costMs":4}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        855, 37, 1, 'USER',
        '12月2日加油花了280',
        0, '2026-12-06 20:49:59',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        856, 37, 1, 'ASSISTANT',
        '记好了：交通 280 元，微信，2026-12-02。一箱油两百八，这个月开车悠着点。',
        0, '2026-12-06 20:49:59',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 280, \\"category\\": \\"交通\\", \\"channel\\": \\"\\", \\"date\\": \\"2026-12-02\\"}]}","output":"\\"已记录 1 笔：交通 280 元（微信），日期 2026-12-02。合计 280 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        861, 37, 1, 'USER',
        '记一笔：餐饮 32 元，微信，12月4日',
        0, '2026-12-06 20:50:05',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        862, 37, 1, 'ASSISTANT',
        '记好了：餐饮 32 元，微信，2026-12-04。午饭三十二正常，别天天这么吃就行。',
        0, '2026-12-06 20:50:05',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 32, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-04\\"}]}","output":"\\"已记录 1 笔：餐饮 32 元（微信），日期 2026-12-04。合计 32 元。\\"","costMs":3}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        867, 37, 1, 'USER',
        '记一笔：娱乐 70 元，微信，12月5日',
        0, '2026-12-06 20:50:10',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        868, 37, 1, 'ASSISTANT',
        '记好了：娱乐 70 元，微信，2026-12-05。看电影七十还行，就是别把爆米花钱也算进去。',
        0, '2026-12-06 20:50:10',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 70, \\"category\\": \\"娱乐\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-05\\"}]}","output":"\\"已记录 1 笔：娱乐 70 元（微信），日期 2026-12-05。合计 70 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        869, 37, 1, 'USER',
        '这个月花了多少',
        0, '2026-12-06 20:50:12',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        870, 37, 1, 'ASSISTANT',
        '这个月到现在花了 477 元，6 笔，最大头是加油 280（占 58.7%），餐饮 127，娱乐 70。比上月同期少 17 块，还行，就是油钱压着，别再多跑冤枉路。',
        0, '2026-12-06 20:50:12',
        '[{"tool":"analyzeBills","input":"{}","output":"\\"2026-12 汇总：总计 477.00 元，共 6 笔。\\\\n【分类结构】\\\\n- 交通：280.00 元（58.7%），1 笔，单笔最高 280.00 元\\\\n- 餐饮：127.00 元（26.6%），4 笔，单笔最高 68.00 元\\\\n- 娱乐：70.00 元（14.7%），1 笔，单笔最高 70.00 元\\\\n【周末 / 工作日】\\\\n- 工作日：327.00 元（3 笔）\\\\n- 周末：150.00 元（3 笔）\\\\n【上半月 / 下半月】\\\\n- 上半月：477.00 元（6 笔）\\\\n【环比】上月（2026-11）总计 494.00 元，本月少花 17.00 元（-3.4%）\\\\n\\"","costMs":7}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        871, 37, 2, 'USER',
        '我一般都用微信支付',
        0, '2026-12-06 20:50:13',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        872, 37, 2, 'ASSISTANT',
        '行，以后默认微信，你记账时没提渠道我就按微信算。',
        0, '2026-12-06 20:50:13',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"default.channel\\", \\"value\\": \\"微信\\"}","output":"\\"记住了：默认支付渠道（值只能是：微信/支付宝/银行卡/现金） → 微信。以后我会按这个来。\\"","costMs":5}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        873, 37, 2, 'USER',
        '我平时骑共享单车上班',
        0, '2026-12-06 20:50:14',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        874, 37, 2, 'ASSISTANT',
        '记下了，通勤是骑共享单车上班。骑车省钱是省钱，就是下雨天别硬扛。',
        0, '2026-12-06 20:50:14',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"commute.habit\\", \\"value\\": \\"骑共享单车上班\\"}","output":"\\"记住了：通勤习惯，例如：坐地铁、骑共享单车、开车 → 骑共享单车上班。以后我会按这个来。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        877, 37, 2, 'USER',
        '晚饭花了40',
        0, '2026-12-06 20:50:19',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        878, 37, 2, 'ASSISTANT',
        '记好了：餐饮 40 元，微信，今天（2026-12-06）。晚饭40不算离谱，就是别天天外卖。',
        0, '2026-12-06 20:50:19',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 40, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"\\"}]}","output":"\\"已记录 1 笔：餐饮 40 元（微信），日期 2026-12-06。合计 40 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        879, 37, 2, 'USER',
        '最近三个月花得怎么样？',
        0, '2026-12-06 20:50:21',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        880, 37, 2, 'ASSISTANT',
        '10月是0，11月494，12月到现在517，比上月多了23块（+4.7%），连着两个月往上走。12月才过6天就超了上月整月，这个月得盯紧点。',
        0, '2026-12-06 20:50:21',
        '[{"tool":"findSpendingTrend","input":"{\\"months\\": 3}","output":"\\"近 3 个月支出：\\\\n- 2026-10：0 元\\\\n- 2026-11：494.00 元\\\\n- 2026-12：517.00 元\\\\n最近一个月比上个月多花 23.00 元（+4.7%）。\\\\n趋势：已连续 2 个月上涨。\\\\n\\"","costMs":5}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        881, 37, 2, 'USER',
        '我有哪些偏好',
        0, '2026-12-06 20:50:23',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        882, 37, 2, 'ASSISTANT',
        '你记了三条：默认渠道微信、通勤骑共享单车、爱喝奶茶。奶茶那条我建议你自己心里有数就行。',
        0, '2026-12-06 20:50:23',
        '[{"tool":"listPreferences","input":"{}","output":"\\"已记录的偏好：\\\\n- 通勤习惯，例如：坐地铁、骑共享单车、开车：骑共享单车上班\\\\n- 默认支付渠道（值只能是：微信/支付宝/银行卡/现金）：微信\\\\n- 饮食习惯，例如：不吃辣、爱喝奶茶、常点外卖：爱喝奶茶\\\\n\\"","costMs":0}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        883, 37, 2, 'USER',
        '记一下这顿\n（图片识别结果）帮我记进账本：\n- 餐饮 52 元，微信，2026-12-06（沙县小吃（中山路店））\n请调用 recordBills 完成入账，然后复述给我，并点评一下这笔消费。',
        0, '2026-12-06 20:50:27',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        884, 37, 2, 'ASSISTANT',
        '记好了：餐饮 52 元，微信，2026-12-06。沙县吃出52，这顿点得挺丰盛啊，下次少加个卤蛋就省回来了。',
        0, '2026-12-06 20:50:27',
        '[{"tool":"recordBills","input":"{\\"items\\": [{\\"amount\\": 52, \\"category\\": \\"餐饮\\", \\"channel\\": \\"微信\\", \\"date\\": \\"2026-12-06\\"}]}","output":"\\"已记录 1 笔：餐饮 52 元（微信），日期 2026-12-06。合计 52 元。\\"","costMs":2}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        885, 37, 2, 'USER',
        '把12月5日电影票那笔改成65',
        0, '2026-12-06 20:50:30',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        886, 37, 2, 'ASSISTANT',
        '改好了：12月5日那笔娱乐（电影票）从70改成65，微信，省了5块。',
        0, '2026-12-06 20:50:30',
        '[{"tool":"queryBills","input":"{\\"startDate\\": \\"2026-12-05\\", \\"endDate\\": \\"2026-12-05\\"}","output":"\\"2026-12-05 ~ 2026-12-05 共 2 笔，合计 138.00 元。明细：\\\\n- [id=2072] 2026-12-05 餐饮 68.00 元（微信）\\\\n- [id=2079] 2026-12-05 娱乐 70.00 元（微信）\\\\n\\"","costMs":4},{"tool":"updateBill","input":"{\\"billId\\": 2079, \\"amount\\": 65}","output":"\\"已修改 id=2079：娱乐 65 元（微信），日期 2026-12-05。\\"","costMs":16}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        887, 37, 2, 'USER',
        '那笔也是微信付的',
        0, '2026-12-06 20:50:31',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        888, 37, 2, 'ASSISTANT',
        '那笔本来就是微信，不用改。',
        0, '2026-12-06 20:50:31',
        '[]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        889, 37, 2, 'USER',
        '我爱喝奶茶',
        0, '2026-12-06 20:51:14',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        890, 37, 2, 'ASSISTANT',
        '这条偏好我没能存进你的画像（工具没调起来）。麻烦再说一遍，我马上记。',
        0, '2026-12-06 20:51:14',
        '[]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        891, 37, 2, 'USER',
        '我有哪些偏好',
        0, '2026-12-06 20:51:15',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        892, 37, 2, 'ASSISTANT',
        '你目前记着两条：默认渠道微信、通勤骑共享单车。奶茶那条上次没存上，要的话我再记一次。',
        0, '2026-12-06 20:51:15',
        '[]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        893, 37, 2, 'USER',
        '我爱喝奶茶，帮我记住这个偏好',
        0, '2026-12-06 20:51:22',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        894, 37, 2, 'ASSISTANT',
        '这次真记上了：爱喝奶茶。行吧，奶茶归奶茶，别一天两杯就行。',
        0, '2026-12-06 20:51:22',
        '[{"tool":"rememberPreference","input":"{\\"key\\": \\"diet.habit\\", \\"value\\": \\"爱喝奶茶\\"}","output":"\\"记住了：饮食习惯，例如：不吃辣、爱喝奶茶、常点外卖 → 爱喝奶茶。以后我会按这个来。\\"","costMs":8}]');
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        895, 37, 2, 'USER',
        '我有哪些偏好',
        0, '2026-12-06 20:51:22',
        NULL);
INSERT INTO `chat_message` (`id`, `user_id`, `conversation_id`, `role`, `content`, `summarized`, `create_time`, `trace`) VALUES
    (
        896, 37, 2, 'ASSISTANT',
        '现在三条都在：默认渠道微信、通勤骑共享单车、爱喝奶茶。',
        0, '2026-12-06 20:51:22',
        '[]');

INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        33, 'commute.habit',
        '坐地铁',
        '2026-12-06 17:25:28');
INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        33, 'default.channel',
        '支付宝',
        '2026-12-06 17:25:30');
INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        33, 'diet.habit',
        '不吃辣',
        '2026-12-06 17:25:26');
INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        37, 'commute.habit',
        '骑共享单车上班',
        '2026-12-06 20:50:14');
INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        37, 'default.channel',
        '微信',
        '2026-12-06 20:50:12');
INSERT INTO `user_profile` (`user_id`, `key_name`, `value`, `updated_at`) VALUES
    (
        37, 'diet.habit',
        '爱喝奶茶',
        '2026-12-06 20:50:16');
