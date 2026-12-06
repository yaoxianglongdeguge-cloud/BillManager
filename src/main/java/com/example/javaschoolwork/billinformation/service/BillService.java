package com.example.javaschoolwork.billinformation.service;

import com.example.javaschoolwork.infra.Result;
import org.springframework.stereotype.Service;

@Service
public interface BillService {

    public Result getBillPage(Long userId, String startDate, String endDate, String category, Integer page, Integer size);

    public Result getMonthStats(Long userId, String month);

    public Result getDailyStats(Long userId, String month);

    public Result getChannelStats(Long userId, String month);

    public Result getMonthOverview(Long userId, String month);

}
