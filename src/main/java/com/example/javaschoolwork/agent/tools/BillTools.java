package com.example.javaschoolwork.agent.tools;

import com.example.javaschoolwork.agent.toolcontext.AgentExchange;
import com.example.javaschoolwork.entity.Bill;
import com.example.javaschoolwork.mapper.BillMapper;
import com.example.javaschoolwork.mapper.UserProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Slf4j
@Component
@RequiredArgsConstructor
public class BillTools {

    private static final Set<String> CATEGORIES =
            Set.of("餐饮", "交通", "购物", "娱乐", "医疗", "居住", "其他");

    private static final Set<String> CHANNELS =
            Set.of("微信", "支付宝", "银行卡", "现金", "其他");

    private final BillMapper billMapper;

    private final UserProfileMapper userProfileMapper;

    // ==================== 写：记账 ====================

    @Tool(name = "recordBills", description = """
            当用户描述了一笔或多笔消费、需要记账时调用。
            只有用户明确说出金额时才调用；没提金额不要调用，改为追问价格。
            """)
    public String recordBills(
            @ToolParam(description = """
                    账目列表。每笔包含 amount(金额,必填)、category(分类)、channel(支付渠道)、date(日期yyyy-MM-dd)。
                    分类只能是：餐饮/交通/购物/娱乐/医疗/居住/其他；
                    渠道只能是：微信/支付宝/银行卡/现金/其他，用户没提就留空。
                    date：用户说的是"今天/昨天/前天/上周"这类相对日期时留空即可，系统会按用户原话推算；
                    只有用户明确说"3月8日"这种具体日期时才填。
                    """)
            List<BillItem> items,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文，未记账。";
        }
        if (items == null || items.isEmpty()) {
            return "没有解析到账目，请让用户补充金额。";
        }

        BigDecimal total = BigDecimal.ZERO;
        List<String> lines = new ArrayList<>();
        int saved = 0;

        // 一句话里逐条写了日期（如"12月4日午饭28，12月5日奶茶18"）时，按顺序一一对应
        List<LocalDate> textDates = explicitDates(exchange.getLastUserText());
        boolean alignByOrder = textDates.size() == items.size();
        int index = -1;

        for (BillItem item : items) {
            index++;
            if (item == null || item.amount() == null
                    || item.amount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            LocalDate recordDate = alignByOrder
                    ? textDates.get(index)
                    : parseDateOrToday(item.date(), exchange.getLastUserText());

            Bill bill = new Bill();
            bill.setUserId(exchange.getUserId());                 // 服务端可信来源
            bill.setAmount(item.amount());
            bill.setCategory(normalizeCategory(item.category()));
            bill.setChannel(normalizeChannel(item.channel(), exchange.getUserId()));
            bill.setRecordTime(recordDate);
            bill.setRawText(exchange.getLastUserText());           // 用户原话
            billMapper.insert(bill);

            saved++;
            total = total.add(item.amount());
            lines.add(bill.getCategory() + " " + item.amount() + " 元（" + bill.getChannel()
                    + "），日期 " + bill.getRecordTime());
        }

        if (saved == 0) {
            return "没有解析到有效金额，未记账。请和用户确认金额。";
        }

        log.info("记账成功 userId={} 笔数={} 合计={}", exchange.getUserId(), saved, total);
        return "已记录 " + saved + " 笔：" + String.join("；", lines) + "。合计 " + total + " 元。";
    }

    // ==================== 读：明细 ====================

    @Tool(name = "queryBills", description = """
            当用户想查看某段时间的账目明细、某一类消费、或某笔具体记录时调用。
            日期不传默认本月。
            """)
    public String queryBills(
            @ToolParam(required = false, description = "开始日期 yyyy-MM-dd，不传则默认本月1号")
            String startDate,
            @ToolParam(required = false, description = "结束日期 yyyy-MM-dd，不传则默认今天")
            String endDate,
            @ToolParam(required = false, description = "分类过滤，不传则不筛选")
            String category,
            @ToolParam(required = false, description = "最多返回条数，默认10，上限20")
            Integer limit,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }

        LocalDate start = parseDateOrDefault(startDate, LocalDate.now().withDayOfMonth(1));
        LocalDate end = parseDateOrDefault(endDate, LocalDate.now());
        int max = limit == null ? 10 : Math.min(Math.max(limit, 1), 20);

        List<Bill> bills = billMapper.selectBillsByDateRange(
                exchange.getUserId(), start.toString(), end.toString());

        if (bills == null || bills.isEmpty()) {
            return start + " 到 " + end + " 没有任何账目记录。";
        }

        List<Bill> filtered = bills.stream()
                .filter(b -> category == null || category.isBlank() || category.equals(b.getCategory()))
                .toList();

        if (filtered.isEmpty()) {
            return start + " 到 " + end + " 没有「" + category + "」分类的账目。";
        }

        BigDecimal total = filtered.stream()
                .map(Bill::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        StringBuilder sb = new StringBuilder();
        sb.append(start).append(" ~ ").append(end)
                .append(" 共 ").append(filtered.size()).append(" 笔，合计 ")
                .append(total).append(" 元。明细：\n");

        filtered.stream().limit(max).forEach(b -> sb
                .append("- [id=").append(b.getId()).append("] ")
                .append(b.getRecordTime())
                .append(" ").append(b.getCategory())
                .append(" ").append(b.getAmount()).append(" 元")
                .append(b.getChannel() == null ? "" : "（" + b.getChannel() + "）")
                .append("\n"));

        if (filtered.size() > max) {
            sb.append("（仅列出前 ").append(max).append(" 条）\n");
        }
        return sb.toString();
    }

    // ==================== 改 / 删 ====================

    @Tool(name = "updateBill", description = """
            当用户要修改一笔已记录账单的金额、分类、支付渠道或日期时调用。
            必须先用 queryBills 查到该账目的 id，再传 billId。只提交要修改的字段。
            """)
    public String updateBill(
            @ToolParam(description = "账目 id，必须先从 queryBills 结果里拿到")
            Long billId,
            @ToolParam(required = false, description = "新的金额，单位元")
            BigDecimal amount,
            @ToolParam(required = false, description = "新的分类")
            String category,
            @ToolParam(required = false, description = "新的支付渠道")
            String channel,
            @ToolParam(required = false, description = "新的日期 yyyy-MM-dd")
            String date,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }
        if (billId == null) {
            return "需要提供账目 id，请先用 queryBills 查询。";
        }

        Bill bill = billMapper.selectById(billId);
        if (bill == null || !exchange.getUserId().equals(bill.getUserId())) {
            return "没有找到 id=" + billId + " 的账目，可能不属于当前用户，请重新查询。";
        }

        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            bill.setAmount(amount);
        }
        if (category != null && !category.isBlank()) {
            bill.setCategory(normalizeCategory(category));
        }
        if (channel != null && !channel.isBlank()) {
            bill.setChannel(normalizeChannel(channel, exchange.getUserId()));
        }
        if (date != null && !date.isBlank()) {
            bill.setRecordTime(parseDateOrDefault(date, bill.getRecordTime()));
        }

        billMapper.updateById(bill);

        log.info("修改账目 userId={} id={}", exchange.getUserId(), billId);
        return "已修改 id=" + billId + "：" + bill.getCategory() + " " + bill.getAmount()
                + " 元（" + bill.getChannel() + "），日期 " + bill.getRecordTime() + "。";
    }

    @Tool(name = "deleteBill", description = """
            当用户要删除某笔账单时调用。
            必须先用 queryBills 查到该账目的 id，再传 billId。
            """)
    public String deleteBill(
            @ToolParam(description = "账目 id，必须先从 queryBills 结果里拿到")
            Long billId,
            ToolContext toolContext) {

        AgentExchange exchange = exchange(toolContext);
        if (exchange == null) {
            return "内部错误：缺少用户上下文。";
        }
        if (billId == null) {
            return "需要提供账目 id，请先用 queryBills 查询。";
        }

        Bill bill = billMapper.selectById(billId);
        if (bill == null || !exchange.getUserId().equals(bill.getUserId())) {
            return "没有找到 id=" + billId + " 的账目，可能不属于当前用户，请重新查询。";
        }

        billMapper.deleteById(billId);

        log.info("删除账目 userId={} id={}", exchange.getUserId(), billId);
        return "已删除 id=" + billId + "：" + bill.getCategory() + " " + bill.getAmount()
                + " 元（" + bill.getRecordTime() + "）。";
    }

    // ==================== 私有辅助 ====================

    private AgentExchange exchange(ToolContext toolContext) {
        if (toolContext == null || toolContext.getContext() == null) {
            return null;
        }
        Object value = toolContext.getContext().get(AgentExchange.KEY);
        return value instanceof AgentExchange agentExchange ? agentExchange : null;
    }

    private String normalizeCategory(String category) {
        return (category != null && CATEGORIES.contains(category.trim())) ? category.trim() : "其他";
    }

    /**
     * 渠道归一化：用户没说渠道时，优先用他记录过的默认渠道（偏好），最后才落到微信。
     */
    private String normalizeChannel(String channel, Long userId) {

        if (channel != null && CHANNELS.contains(channel.trim())) {
            return channel.trim();
        }
        if (userId != null) {
            try {
                String preferred = userProfileMapper.findValue(userId, "default.channel");
                if (preferred != null && CHANNELS.contains(preferred.trim())) {
                    return preferred.trim();
                }
            } catch (Exception e) {
                log.warn("读取默认渠道失败 userId={}", userId, e);
            }
        }
        return "微信";
    }

    /** 抽取用户原话里所有"X月Y日/号"，按出现顺序返回 */
    private List<LocalDate> explicitDates(String userMessage) {

        List<LocalDate> dates = new ArrayList<>();
        if (userMessage == null || userMessage.isBlank()) {
            return dates;
        }
        LocalDate today = LocalDate.now();
        Matcher matcher = Pattern.compile("(\\d{1,2})\\s*月\\s*(\\d{1,2})\\s*[日号]").matcher(userMessage);
        while (matcher.find()) {
            try {
                int month = Integer.parseInt(matcher.group(1));
                int day = Integer.parseInt(matcher.group(2));
                LocalDate date = LocalDate.of(today.getYear(), month, day);
                dates.add(date.isAfter(today.plusDays(1)) ? date.minusYears(1) : date);
            } catch (Exception ignored) {
                // 非法日期直接跳过
            }
        }
        return dates;
    }

    private LocalDate parseDateOrToday(String text) {
        return parseDateOrDefault(text, LocalDate.now());
    }

    /**
     * 记账日期：用户原话里如果有"今天/昨天/前天/上周"这类相对日期，一律以原话为准，
     * 避免模型自己换算时把年份算错（曾出现"昨天"被算成去年同一天，账落到了去年）。
     */
    private LocalDate parseDateOrToday(String text, String userMessage) {

        LocalDate today = LocalDate.now();

        LocalDate byText = dateFromText(userMessage, today);
        if (byText != null) {
            return byText;
        }

        LocalDate parsed = null;
        if (text != null && !text.isBlank()) {
            try {
                parsed = LocalDate.parse(text.trim());
            } catch (DateTimeParseException ignored) {
                // 解析失败按今天
            }
        }

        // 明显不合理的日期（未来 / 一年多以前）直接落到今天
        if (parsed == null || parsed.isAfter(today.plusDays(1)) || parsed.isBefore(today.minusMonths(13))) {
            return today;
        }
        return parsed;
    }

    /**
     * 用户原话里的日期。
     * 只有"一个明确的 X月Y日"时才由这里决定；一句话里出现多个日期时返回 null，
     * 交给模型给的逐条日期（否则多条账会全落到第一个日期上）。
     */
    private LocalDate dateFromText(String userMessage, LocalDate today) {

        if (userMessage == null || userMessage.isBlank()) {
            return null;
        }

        Matcher monthDay = Pattern.compile("(\\d{1,2})\\s*月\\s*(\\d{1,2})\\s*[日号]").matcher(userMessage);
        LocalDate explicit = null;
        int explicitCount = 0;
        while (monthDay.find()) {
            explicitCount++;
            if (explicitCount == 1) {
                try {
                    int month = Integer.parseInt(monthDay.group(1));
                    int day = Integer.parseInt(monthDay.group(2));
                    LocalDate date = LocalDate.of(today.getYear(), month, day);
                    explicit = date.isAfter(today.plusDays(1)) ? date.minusYears(1) : date;
                } catch (Exception ignored) {
                    // 非法日期，忽略
                }
            }
        }
        if (explicitCount == 1 && explicit != null) {
            return explicit;
        }
        if (explicitCount > 1) {
            return null;
        }

        if (userMessage.contains("前天")) {
            return today.minusDays(2);
        }
        if (userMessage.contains("昨天") || userMessage.contains("昨晚")) {
            return today.minusDays(1);
        }
        if (userMessage.contains("今天") || userMessage.contains("今晚") || userMessage.contains("刚刚")) {
            return today;
        }
        if (userMessage.contains("上周") || userMessage.contains("上个星期") || userMessage.contains("上礼拜")) {
            return today.minusDays(7);
        }
        return null;
    }

    private LocalDate parseDateOrDefault(String text, LocalDate fallback) {
        if (text != null && !text.isBlank()) {
            try {
                return LocalDate.parse(text.trim());
            } catch (DateTimeParseException ignored) {
                // 解析失败就用默认日期
            }
        }
        return fallback;
    }
}
