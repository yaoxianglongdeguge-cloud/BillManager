package com.example.javaschoolwork.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.javaschoolwork.entity.Bill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface BillMapper extends BaseMapper<Bill> {

    @Select("SELECT " +
            "  category, " +
            "  SUM(amount) as total, " +        // 该分类总金额
            "  COUNT(*) as count, " +          // 该分类消费笔数
            "  MAX(amount) as max_amount " +   // 该分类的单笔最高消费
            "FROM bill " +
            "WHERE user_id = #{userId} " +
            "  AND DATE_FORMAT(record_time, '%Y-%m') = #{monthStr} " + // 限定月份
            "GROUP BY category " +
            "ORDER BY total DESC")
    List<Map<String, Object>> selectMonthlyStats(@Param("userId") Long userId, @Param("monthStr") String monthStr);


    @Select("SELECT " +
            "  CASE WHEN DAYOFWEEK(record_time) IN (1, 7) THEN '周末' ELSE '工作日' END AS day_type, " +
            "  SUM(amount) AS total, " +
            "  COUNT(*) AS count " +
            "FROM bill " +
            "WHERE user_id = #{userId} " +
            "  AND DATE_FORMAT(record_time, '%Y-%m') = #{monthStr} " +
            "GROUP BY day_type")
    List<Map<String, Object>> selectWeekendStats(@Param("userId") Long userId, @Param("monthStr") String monthStr);


    @Select("SELECT " +
            "  CASE WHEN DAY(record_time) <= 15 THEN '上半月' ELSE '下半月' END AS half_month, " +
            "  SUM(amount) AS total, " +
            "  COUNT(*) AS count " +
            "FROM bill " +
            "WHERE user_id = #{userId} " +
            "  AND DATE_FORMAT(record_time, '%Y-%m') = #{monthStr} " +
            "GROUP BY half_month")
    List<Map<String, Object>> selectMonthHalfStats(@Param("userId") Long userId, @Param("monthStr") String monthStr);

    @Select("SELECT id, record_time, amount, category, raw_text, channel " +
            "FROM bill " +
            "WHERE user_id = #{userId} " +
            "AND record_time BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY record_time ASC")
    List<Bill> selectBillsByDateRange(@Param("userId") Long userId,
                                      @Param("startDate") String startDate,
                                      @Param("endDate") String endDate);

    @Select("SELECT COUNT(*) FROM bill " +
            "WHERE user_id = #{userId} AND amount = #{amount} AND record_time = #{recordTime}")
    int countSameBill(@Param("userId") Long userId,
                      @Param("amount") java.math.BigDecimal amount,
                      @Param("recordTime") String recordTime);

}
