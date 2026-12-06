package com.example.javaschoolwork.billinformation.service.impl;

import com.example.javaschoolwork.infra.Result;
import com.example.javaschoolwork.entity.Bill;
import com.example.javaschoolwork.mapper.BillMapper;
import com.example.javaschoolwork.billinformation.service.BillService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.javaschoolwork.billinformation.dto.BillItemVO;
import com.example.javaschoolwork.billinformation.dto.BillPageVO;
import com.example.javaschoolwork.billinformation.dto.CategoryStatVO;
import com.example.javaschoolwork.billinformation.dto.ChannelStatVO;
import com.example.javaschoolwork.billinformation.dto.DailyStatVO;
import com.example.javaschoolwork.billinformation.dto.MonthOverviewVO;
import com.example.javaschoolwork.billinformation.dto.MonthStatsVO;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Service
public class BillserviceImpl implements BillService {

    @Autowired
    BillMapper billMapper;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public Result getBillPage(Long userId, String startDate, String endDate, String category, Integer page, Integer size) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        if (!validRange(startDate, endDate)) {
            return Result.fail("日期格式错误，请使用 yyyy-MM-dd 格式");
        }

        int currentPage = (page == null || page < 1) ? 1 : page;
        int pageSize = (size == null || size < 1) ? 20 : Math.min(size, 100);

        List<Bill> bills = loadBills(userId, startDate, endDate);
        List<Bill> filtered = new ArrayList<>();
        for (Bill bill : bills) {
            if (category == null || category.isBlank() || category.equals(bill.getCategory())) {
                filtered.add(bill);
            }
        }

        int from = Math.min((currentPage - 1) * pageSize, filtered.size());
        int to = Math.min(from + pageSize, filtered.size());

        List<BillItemVO> rows = new ArrayList<>();
        for (Bill bill : filtered.subList(from, to)) {
            rows.add(toItemVO(bill));
        }

        BillPageVO vo = new BillPageVO();
        vo.setList(rows);
        vo.setTotalAmount(sumAmount(filtered));
        vo.setCount(filtered.size());
        vo.setPage(currentPage);
        vo.setSize(pageSize);
        return Result.ok(vo);
    }

    public Result getMonthStats(Long userId, String month) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }

        String targetMonth = resolveMonth(month);
        List<Map<String, Object>> rows = billMapper.selectMonthlyStats(userId, targetMonth);
        if (rows == null || rows.isEmpty()) {
            return Result.fail(targetMonth + " 没有任何消费记录");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalCount = 0;
        for (Map<String, Object> row : rows) {
            totalAmount = totalAmount.add(asDecimal(row.get("total")));
            totalCount += asInt(row.get("count"));
        }

        List<CategoryStatVO> categories = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            CategoryStatVO vo = new CategoryStatVO();
            vo.setCategory(String.valueOf(row.get("category")));
            vo.setTotal(asDecimal(row.get("total")));
            vo.setCount(asInt(row.get("count")));
            vo.setMax(asDecimal(row.get("max_amount")));
            vo.setPercent(percent(vo.getTotal(), totalAmount));
            categories.add(vo);
        }

        MonthStatsVO vo = new MonthStatsVO();
        vo.setMonth(targetMonth);
        vo.setTotalAmount(totalAmount);
        vo.setCount(totalCount);
        vo.setCategories(categories);
        return Result.ok(vo);
    }

    public Result getDailyStats(Long userId, String month) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }

        String targetMonth = resolveMonth(month);
        YearMonth yearMonth = YearMonth.parse(targetMonth);
        List<Bill> bills = loadBills(userId, targetMonth);

        Map<LocalDate, BigDecimal> amountByDay = new HashMap<>();
        Map<LocalDate, Integer> countByDay = new HashMap<>();
        for (Bill bill : bills) {
            LocalDate day = bill.getRecordTime();
            if (day == null) {
                continue;
            }
            amountByDay.merge(day, bill.getAmount(), BigDecimal::add);
            countByDay.merge(day, 1, Integer::sum);
        }

        LocalDate end = yearMonth.atEndOfMonth();
        LocalDate today = LocalDate.now();
        if (yearMonth.equals(YearMonth.from(today)) && today.isBefore(end)) {
            end = today;
        }

        List<DailyStatVO> result = new ArrayList<>();
        for (LocalDate day = yearMonth.atDay(1); !day.isAfter(end); day = day.plusDays(1)) {
            DailyStatVO vo = new DailyStatVO();
            vo.setDate(day);
            vo.setTotal(amountByDay.getOrDefault(day, BigDecimal.ZERO));
            vo.setCount(countByDay.getOrDefault(day, 0));
            result.add(vo);
        }
        return Result.ok(result);
    }

    public Result getChannelStats(Long userId, String month) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }

        String targetMonth = resolveMonth(month);
        List<Bill> bills = loadBills(userId, targetMonth);
        if (bills.isEmpty()) {
            return Result.fail(targetMonth + " 没有任何消费记录");
        }

        BigDecimal totalAmount = sumAmount(bills);
        Map<String, BigDecimal> amountByChannel = new LinkedHashMap<>();
        Map<String, Integer> countByChannel = new LinkedHashMap<>();
        for (Bill bill : bills) {
            String channel = (bill.getChannel() == null || bill.getChannel().isBlank())
                    ? "未知"
                    : bill.getChannel();
            amountByChannel.merge(channel, bill.getAmount(), BigDecimal::add);
            countByChannel.merge(channel, 1, Integer::sum);
        }

        List<Map.Entry<String, BigDecimal>> sorted = new ArrayList<>(amountByChannel.entrySet());
        sorted.sort((left, right) -> right.getValue().compareTo(left.getValue()));

        List<ChannelStatVO> result = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : sorted) {
            ChannelStatVO vo = new ChannelStatVO();
            vo.setChannel(entry.getKey());
            vo.setTotal(entry.getValue());
            vo.setCount(countByChannel.getOrDefault(entry.getKey(), 0));
            vo.setPercent(percent(entry.getValue(), totalAmount));
            result.add(vo);
        }
        return Result.ok(result);
    }

    public Result getMonthOverview(Long userId, String month) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }

        String targetMonth = resolveMonth(month);
        YearMonth yearMonth = YearMonth.parse(targetMonth);
        List<Bill> bills = loadBills(userId, targetMonth);

        BigDecimal totalAmount = sumAmount(bills);

        LocalDate end = yearMonth.equals(YearMonth.now()) ? LocalDate.now() : yearMonth.atEndOfMonth();
        int elapsedDays = (int) (end.toEpochDay() - yearMonth.atDay(1).toEpochDay()) + 1;
        if (elapsedDays < 1) {
            elapsedDays = 1;
        }

        BigDecimal dailyAvg = totalAmount.divide(BigDecimal.valueOf(elapsedDays), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal predicted = dailyAvg.multiply(BigDecimal.valueOf(yearMonth.lengthOfMonth()))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        BigDecimal lastMonthTotal = sumAmount(loadBills(userId, yearMonth.minusMonths(1).toString()));

        Double changePercent = null;
        if (lastMonthTotal.compareTo(BigDecimal.ZERO) > 0) {
            changePercent = percent(totalAmount.subtract(lastMonthTotal), lastMonthTotal);
        }

        MonthOverviewVO vo = new MonthOverviewVO();
        vo.setMonth(targetMonth);
        vo.setTotalAmount(totalAmount);
        vo.setCount(bills.size());
        vo.setDailyAvg(dailyAvg);
        vo.setPredictedMonthEnd(predicted);
        vo.setLastMonthTotal(lastMonthTotal);
        vo.setChangePercent(changePercent);
        return Result.ok(vo);
    }

    private boolean validRange(String startDate, String endDate) {
        if (startDate == null || endDate == null || startDate.length() != 10 || endDate.length() != 10) {
            return false;
        }
        try {
            LocalDate.parse(startDate);
            LocalDate.parse(endDate);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String resolveMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now().toString();
        }
        try {
            return YearMonth.parse(month.trim()).toString();
        } catch (Exception e) {
            return YearMonth.now().toString();
        }
    }

    private List<Bill> loadBills(Long userId, String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        List<Bill> bills = billMapper.selectBillsByDateRange(
                userId, yearMonth.atDay(1).toString(), yearMonth.atEndOfMonth().toString());
        return bills == null ? new ArrayList<>() : bills;
    }

    private List<Bill> loadBills(Long userId, String startDate, String endDate) {
        List<Bill> bills = billMapper.selectBillsByDateRange(userId, startDate, endDate);
        return bills == null ? new ArrayList<>() : bills;
    }

    private BigDecimal sumAmount(List<Bill> bills) {
        BigDecimal total = BigDecimal.ZERO;
        for (Bill bill : bills) {
            if (bill.getAmount() != null) {
                total = total.add(bill.getAmount());
            }
        }
        return total;
    }

    private BillItemVO toItemVO(Bill bill) {
        BillItemVO vo = new BillItemVO();
        vo.setId(bill.getId());
        vo.setRecordTime(bill.getRecordTime());
        vo.setAmount(bill.getAmount());
        vo.setCategory(bill.getCategory());
        vo.setChannel(bill.getChannel());
        vo.setRawText(bill.getRawText());
        return vo;
    }

    private BigDecimal asDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(value.toString());
    }

    private int asInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private Double percent(BigDecimal part, BigDecimal total) {
        if (part == null || total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return 0.0;
        }
        double value = part.divide(total, 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).doubleValue();
        return Math.round(value * 10) / 10.0;
    }

}
