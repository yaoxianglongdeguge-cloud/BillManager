package com.example.javaschoolwork.billinformation.controller;

import com.example.javaschoolwork.billinformation.service.BillService;
import com.example.javaschoolwork.infra.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bill")
public class BillQueryController {

    @Autowired
    BillService billService;

    @GetMapping("/list")
    public Result list(@RequestAttribute("userId") Long userId,
                       @RequestParam String startDate,
                       @RequestParam String endDate,
                       @RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "20") Integer size) {
        return billService.getBillPage(userId, startDate, endDate, category, page, size);
    }

    @GetMapping("/stats/monthly")
    public Result monthly(@RequestAttribute("userId") Long userId,
                          @RequestParam(required = false) String month) {
        return billService.getMonthStats(userId, month);
    }

    @GetMapping("/stats/daily")
    public Result daily(@RequestAttribute("userId") Long userId,
                        @RequestParam(required = false) String month) {
        return billService.getDailyStats(userId, month);
    }

    @GetMapping("/stats/channel")
    public Result channel(@RequestAttribute("userId") Long userId,
                          @RequestParam(required = false) String month) {
        return billService.getChannelStats(userId, month);
    }

    @GetMapping("/stats/overview")
    public Result overview(@RequestAttribute("userId") Long userId,
                           @RequestParam(required = false) String month) {
        return billService.getMonthOverview(userId, month);
    }
}
