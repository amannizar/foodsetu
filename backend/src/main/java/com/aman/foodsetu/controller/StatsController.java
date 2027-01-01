package com.aman.foodsetu.controller;

import com.aman.foodsetu.dto.MyStatsResponse;
import com.aman.foodsetu.dto.PublicStatsResponse;
import com.aman.foodsetu.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Impact statistics: public totals and personal totals. */
@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/public")
    public ResponseEntity<PublicStatsResponse> publicStats() {
        return ResponseEntity.ok(statsService.publicStats());
    }

    @GetMapping("/me")
    public ResponseEntity<MyStatsResponse> myStats(Authentication authentication) {
        return ResponseEntity.ok(statsService.myStats(authentication.getName()));
    }
}
