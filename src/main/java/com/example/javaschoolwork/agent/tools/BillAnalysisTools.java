package com.example.javaschoolwork.agent.tools;

import com.example.javaschoolwork.agent.toolcontext.AgentExchange;
import com.example.javaschoolwork.entity.Bill;
import com.example.javaschoolwork.mapper.BillMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillAnalysisTools {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private final BillMapper billMapper;

    // ==================== 月度结构（分类 / 时间 / 环比） ====================

    @Tool(name = "analyzeBills", description = """
            当用户想了解某个月的消费结构、分类占比、周末与工作日的差别、
            上半月与下半月的差别、或和上月对比时调用。
            本工具只返回统计数字，分析文案由你根据数据自己组织。
            """)
    public String analyzeBills(
            @ToolParam(required = false, description = "月份 yyyy-MM，不传则默认本月")
            String month,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        Long userId = exchange.getUserId();
        String targetMonth = resolveMonth(month);

        List<Map<String, Object>> byCategory = billMapper.selectMonthlyStats(userId, targetMonth);
        List<Map<String, Object>> byWeekend = billMapper.selectWeekendStats(userId, targetMonth);
        List<Map<String, Object>> byHalfMonth = billMapper.selectMonthHalfStats(userId, targetMonth);

        if (byCategory == null || byCategory.isEmpty()) {
            return targetMonth + " 没有任何消费记录，无法统计。";
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalCount = 0;
        for (Map<String, Object> row : byCategory) {
            totalAmount = totalAmount.add(asDecimal(row.get("total")));
            totalCount += asInt(row.get("count"));
        }

        StringBuilder sb = new StringBuilder();
        sb.append(targetMonth).append(" 汇总：总计 ").append(totalAmount)
                .append(" 元，共 ").append(totalCount).append(" 笔。\n");

        sb.append("【分类结构】\n");
        for (Map<String, Object> row : byCategory) {
            BigDecimal amount = asDecimal(row.get("total"));
            sb.append("- ").append(row.get("category")).append("：")
                    .append(amount).append(" 元（").append(percent(amount, totalAmount)).append("%），")
                    .append(asInt(row.get("count"))).append(" 笔，单笔最高 ")
                    .append(asDecimal(row.get("max_amount"))).append(" 元\n");
        }

        sb.append("【周末 / 工作日】\n");
        if (byWeekend != null) {
            for (Map<String, Object> row : byWeekend) {
                sb.append("- ").append(row.get("day_type")).append("：")
                        .append(asDecimal(row.get("total"))).append(" 元（")
                        .append(asInt(row.get("count"))).append(" 笔）\n");
            }
        }

        sb.append("【上半月 / 下半月】\n");
        if (byHalfMonth != null) {
            for (Map<String, Object> row : byHalfMonth) {
                sb.append("- ").append(row.get("half_month")).append("：")
                        .append(asDecimal(row.get("total"))).append(" 元（")
                        .append(asInt(row.get("count"))).append(" 笔）\n");
            }
        }

        appendMonthOverMonth(sb, userId, targetMonth, totalAmount);
        log.info("analyzeBills({}) -> {}", targetMonth, sb);
        return sb.toString();
    }

    // ==================== 最大的几笔 ====================

    @Tool(name = "findTopExpenses", description = """
            当用户问"哪笔花得最多"、"最大的开销"、"最狠/最贵的一笔"、
            或想知道钱主要花在哪些大额消费上时调用。
            """)
    public String findTopExpenses(
            @ToolParam(required = false, description = "月份 yyyy-MM，不传则默认本月")
            String month,
            @ToolParam(required = false, description = "返回条数，默认5，上限10")
            Integer limit,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        YearMonth ym = parseMonth(month);
        List<Bill> bills = loadBills(exchange.getUserId(), ym);
        if (bills.isEmpty()) {
            return ym.format(MONTH) + " 没有消费记录。";
        }

        int top = limit == null ? 5 : Math.min(Math.max(limit, 1), 10);
        BigDecimal total = sum(bills);

        List<Bill> sorted = bills.stream()
                .sorted(Comparator.comparing(Bill::getAmount).reversed())
                .limit(top)
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append(ym.format(MONTH)).append(" 共 ").append(bills.size())
                .append(" 笔，合计 ").append(total).append(" 元。最大的 ")
                .append(sorted.size()).append(" 笔：\n");

        int index = 1;
        for (Bill bill : sorted) {
            sb.append(index++).append(". ")
                    .append(bill.getRecordTime().format(DateTimeFormatter.ofPattern("MM-dd")))
                    .append(" ").append(bill.getCategory())
                    .append(" ").append(bill.getAmount()).append(" 元")
                    .append(bill.getChannel() == null ? "" : "（" + bill.getChannel() + "）")
                    .append("，占本月 ").append(percent(bill.getAmount(), total)).append("%")
                    .append("\n");
        }

        Bill max = sorted.get(0);
        sb.append("其中最大一笔是 ").append(max.getRecordTime())
                .append(" 的 ").append(max.getCategory())
                .append(" ").append(max.getAmount()).append(" 元。\n");

        log.info("findTopExpenses({}) -> {}", ym.format(MONTH), sb);
        return sb.toString();
    }

    // ==================== 月度趋势 ====================

    @Tool(name = "findSpendingTrend", description = """
            当用户问"最近几个月花得怎么样"、"是不是越来越能花"、
            "这个月比之前多还是少"时调用。返回近几个月的总额走势。
            """)
    public String findSpendingTrend(
            @ToolParam(required = false, description = "看最近几个月，默认3，范围2~12")
            Integer months,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        int count = months == null ? 3 : Math.min(Math.max(months, 2), 12);
        Long userId = exchange.getUserId();
        YearMonth current = YearMonth.now();

        List<YearMonth> monthsList = new ArrayList<>();
        List<BigDecimal> totals = new ArrayList<>();

        for (int i = count - 1; i >= 0; i--) {
            YearMonth ym = current.minusMonths(i);
            List<Bill> bills = loadBills(userId, ym);
            monthsList.add(ym);
            totals.add(sum(bills));
        }

        StringBuilder sb = new StringBuilder();
        sb.append("近 ").append(count).append(" 个月支出：\n");
        for (int i = 0; i < monthsList.size(); i++) {
            sb.append("- ").append(monthsList.get(i).format(MONTH)).append("：")
                    .append(totals.get(i)).append(" 元\n");
        }

        // 最近一个月 vs 上一个月
        if (totals.size() >= 2) {
            BigDecimal latest = totals.get(totals.size() - 1);
            BigDecimal previous = totals.get(totals.size() - 2);
            if (previous.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal diff = latest.subtract(previous);
                sb.append("最近一个月比上个月")
                        .append(diff.signum() >= 0 ? "多花 " : "少花 ")
                        .append(diff.abs()).append(" 元（")
                        .append(signPercent(diff, previous)).append("%）。\n");
            }
        }

        // 连续上升 / 下降的判断
        int rising = 0;
        int falling = 0;
        for (int i = totals.size() - 1; i > 0; i--) {
            int cmp = totals.get(i).compareTo(totals.get(i - 1));
            if (cmp > 0 && (rising > 0 || falling == 0)) {
                rising++;
            } else if (cmp < 0 && (falling > 0 || rising == 0)) {
                falling++;
            } else {
                break;
            }
        }
        if (rising >= 2) {
            sb.append("趋势：已连续 ").append(rising).append(" 个月上涨。\n");
        } else if (falling >= 2) {
            sb.append("趋势：已连续 ").append(falling).append(" 个月下降。\n");
        } else {
            sb.append("趋势：最近几个月有涨有跌，没有明显单向走势。\n");
        }

        log.info("findSpendingTrend({}) -> {}", count, sb);
        return sb.toString();
    }

    // ==================== 异常消费 ====================

    @Tool(name = "findAnomalies", description = """
            当用户问"有没有花得特别多的日子"、"哪几天超支了"、
            "有没有什么异常消费"时调用。找出明显高于平时水平的日期和大额单笔。
            """)
    public String findAnomalies(
            @ToolParam(required = false, description = "月份 yyyy-MM，不传则默认本月")
            String month,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        YearMonth ym = parseMonth(month);
        List<Bill> bills = loadBills(exchange.getUserId(), ym);
        if (bills.isEmpty()) {
            return ym.format(MONTH) + " 没有消费记录，没有异常。";
        }

        BigDecimal total = sum(bills);

        // 已过天数（当月只算到今天）
        LocalDate end = ym.equals(YearMonth.now()) ? LocalDate.now() : ym.atEndOfMonth();
        long elapsedDays = Math.max(1, ChronoUnit.DAYS.between(ym.atDay(1), end) + 1);

        BigDecimal dailyAverage = total.divide(BigDecimal.valueOf(elapsedDays), 2, RoundingMode.HALF_UP);
        BigDecimal dayThreshold = dailyAverage.multiply(BigDecimal.valueOf(3));

        Map<LocalDate, BigDecimal> byDay = new TreeMap<>();
        for (Bill bill : bills) {
            byDay.merge(bill.getRecordTime(), bill.getAmount(), BigDecimal::add);
        }

        List<Map.Entry<LocalDate, BigDecimal>> hotDays = byDay.entrySet().stream()
                .filter(entry -> entry.getValue().compareTo(dayThreshold) > 0)
                .sorted(Map.Entry.<LocalDate, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .toList();

        // 单笔异常：超过单笔均值的 4 倍
        BigDecimal billAverage = total.divide(BigDecimal.valueOf(bills.size()), 2, RoundingMode.HALF_UP);
        BigDecimal billThreshold = billAverage.multiply(BigDecimal.valueOf(4));
        List<Bill> bigBills = bills.stream()
                .filter(bill -> bill.getAmount().compareTo(billThreshold) > 0)
                .sorted(Comparator.comparing(Bill::getAmount).reversed())
                .limit(5)
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append(ym.format(MONTH)).append(" 日均 ").append(dailyAverage)
                .append(" 元，单笔均值 ").append(billAverage).append(" 元。\n");

        if (hotDays.isEmpty() && bigBills.isEmpty()) {
            sb.append("没有明显异常，消费比较平稳。\n");
            return sb.toString();
        }

        if (!hotDays.isEmpty()) {
            sb.append("【花得异常多的日子】（超过日均 3 倍）\n");
            for (Map.Entry<LocalDate, BigDecimal> entry : hotDays) {
                sb.append("- ").append(entry.getKey()).append("：")
                        .append(entry.getValue()).append(" 元\n");
            }
        }

        if (!bigBills.isEmpty()) {
            sb.append("【明显偏高的大额消费】（超过单笔均值 4 倍）\n");
            for (Bill bill : bigBills) {
                sb.append("- ").append(bill.getRecordTime()).append(" ")
                        .append(bill.getCategory()).append(" ").append(bill.getAmount()).append(" 元")
                        .append(bill.getChannel() == null ? "" : "（" + bill.getChannel() + "）")
                        .append("\n");
            }
        }

        log.info("findAnomalies({}) -> {}", ym.format(MONTH), sb);
        return sb.toString();
    }

    // ==================== 渠道分布 ====================

    @Tool(name = "getChannelStats", description = """
            当用户问"主要在哪个平台花钱"、"微信和支付宝哪个花得多"、
            或想看支付渠道分布时调用。
            """)
    public String getChannelStats(
            @ToolParam(required = false, description = "月份 yyyy-MM，不传则默认本月")
            String month,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        YearMonth ym = parseMonth(month);
        List<Bill> bills = loadBills(exchange.getUserId(), ym);
        if (bills.isEmpty()) {
            return ym.format(MONTH) + " 没有消费记录。";
        }

        Map<String, BigDecimal> amountByChannel = new LinkedHashMap<>();
        Map<String, Integer> countByChannel = new LinkedHashMap<>();

        for (Bill bill : bills) {
            String channel = (bill.getChannel() == null || bill.getChannel().isBlank())
                    ? "未知"
                    : bill.getChannel();
            amountByChannel.merge(channel, bill.getAmount(), BigDecimal::add);
            countByChannel.merge(channel, 1, Integer::sum);
        }

        BigDecimal total = sum(bills);

        List<Map.Entry<String, BigDecimal>> sorted = amountByChannel.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append(ym.format(MONTH)).append(" 渠道分布（总计 ").append(total).append(" 元）：\n");
        for (Map.Entry<String, BigDecimal> entry : sorted) {
            sb.append("- ").append(entry.getKey()).append("：")
                    .append(entry.getValue()).append(" 元（")
                    .append(percent(entry.getValue(), total)).append("%），")
                    .append(countByChannel.getOrDefault(entry.getKey(), 0)).append(" 笔\n");
        }

        if (!sorted.isEmpty()) {
            sb.append("用得最多的是「").append(sorted.get(0).getKey()).append("」。\n");
        }

        log.info("getChannelStats({}) -> {}", ym.format(MONTH), sb);
        return sb.toString();
    }

    // ==================== 月底预测 ====================

    @Tool(name = "predictMonthEnd", description = """
            当用户问"这个月大概会花多少"、"月底会不会超支"、
            "按现在这个花法月底能剩多少"时调用。
            按本月至今的日均消费线性推算月底总支出。
            """)
    public String predictMonthEnd(ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        Long userId = exchange.getUserId();
        YearMonth ym = YearMonth.now();
        LocalDate today = LocalDate.now();

        int dayOfMonth = today.getDayOfMonth();
        int daysInMonth = ym.lengthOfMonth();

        List<Bill> bills = loadBills(userId, ym);
        if (bills.isEmpty()) {
            return ym.format(MONTH) + " 目前还没有消费记录。今天 " + today
                    + "，本月还剩 " + (daysInMonth - dayOfMonth) + " 天。";
        }

        BigDecimal spent = sum(bills);
        BigDecimal dailyAverage = spent.divide(BigDecimal.valueOf(dayOfMonth), 2, RoundingMode.HALF_UP);
        BigDecimal predicted = dailyAverage.multiply(BigDecimal.valueOf(daysInMonth))
                .setScale(2, RoundingMode.HALF_UP);

        StringBuilder sb = new StringBuilder();
        sb.append("本月（").append(ym.format(MONTH)).append("）到今天（").append(today)
                .append("）已花 ").append(spent).append(" 元，共 ").append(bills.size()).append(" 笔。\n");
        sb.append("日均 ").append(dailyAverage).append(" 元，本月还有 ")
                .append(daysInMonth - dayOfMonth).append(" 天。\n");
        sb.append("按这个速度，月底总计大约 ").append(predicted).append(" 元。\n");

        // 和上月对比
        YearMonth lastMonth = ym.minusMonths(1);
        BigDecimal lastTotal = sum(loadBills(userId, lastMonth));
        if (lastTotal.compareTo(BigDecimal.ZERO) > 0) {
            int cmp = predicted.compareTo(lastTotal);
            if (cmp > 0) {
                sb.append("比上月（").append(lastTotal).append(" 元）预计多花约 ")
                        .append(predicted.subtract(lastTotal)).append(" 元。\n");
            } else if (cmp < 0) {
                sb.append("比上月（").append(lastTotal).append(" 元）预计少花约 ")
                        .append(lastTotal.subtract(predicted)).append(" 元。\n");
            } else {
                sb.append("和上月（").append(lastTotal).append(" 元）基本持平。\n");
            }
        }

        log.info("predictMonthEnd -> {}", sb);
        return sb.toString();
    }

    // ==================== 私有辅助 ====================

    private void appendMonthOverMonth(StringBuilder sb, Long userId,
                                      String targetMonth, BigDecimal currentTotal) {
        String lastMonth;
        try {
            lastMonth = YearMonth.parse(targetMonth, MONTH).minusMonths(1).format(MONTH);
        } catch (Exception e) {
            return;
        }

        List<Map<String, Object>> lastStats = billMapper.selectMonthlyStats(userId, lastMonth);
        if (lastStats == null || lastStats.isEmpty()) {
            sb.append("【环比】上月（").append(lastMonth).append("）没有记录，无法对比。\n");
            return;
        }

        BigDecimal lastTotal = BigDecimal.ZERO;
        for (Map<String, Object> row : lastStats) {
            lastTotal = lastTotal.add(asDecimal(row.get("total")));
        }
        if (lastTotal.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal diff = currentTotal.subtract(lastTotal);
        sb.append("【环比】上月（").append(lastMonth).append("）总计 ").append(lastTotal)
                .append(" 元，本月").append(diff.signum() >= 0 ? "多花 " : "少花 ")
                .append(diff.abs()).append(" 元（")
                .append(signPercent(diff, lastTotal)).append("%）\n");
    }

    private AgentExchange exchange(ToolContext toolContext) {
        if (toolContext == null || toolContext.getContext() == null) {
            return null;
        }
        Object value = toolContext.getContext().get(AgentExchange.KEY);
        return value instanceof AgentExchange agentExchange ? agentExchange : null;
    }

    private List<Bill> loadBills(Long userId, YearMonth ym) {
        List<Bill> bills = billMapper.selectBillsByDateRange(
                userId, ym.atDay(1).toString(), ym.atEndOfMonth().toString());
        return bills == null ? List.of() : bills;
    }

    private BigDecimal sum(List<Bill> bills) {
        BigDecimal total = BigDecimal.ZERO;
        for (Bill bill : bills) {
            if (bill.getAmount() != null) {
                total = total.add(bill.getAmount());
            }
        }
        return total;
    }

    private String resolveMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now().format(MONTH);
        }
        try {
            return YearMonth.parse(month.trim(), MONTH).format(MONTH);
        } catch (Exception e) {
            return YearMonth.now().format(MONTH);
        }
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim(), MONTH);
        } catch (Exception e) {
            return YearMonth.now();
        }
    }

    /** 占比，保留一位小数 */
    private String percent(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return "0.0";
        }
        return String.format(Locale.ROOT, "%.1f",
                part.divide(total, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue());
    }

    /** 带符号的百分比变化，如 +23.4 */
    private String signPercent(BigDecimal diff, BigDecimal base) {
        if (base == null || base.compareTo(BigDecimal.ZERO) <= 0) {
            return "+0.0";
        }
        return String.format(Locale.ROOT, "%+.1f",
                diff.divide(base, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).doubleValue());
    }

    private BigDecimal asDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        return new BigDecimal(value.toString());
    }

    private int asInt(Object value) {
        return value instanceof Number number ? number.intValue() : 0;
    }
}
