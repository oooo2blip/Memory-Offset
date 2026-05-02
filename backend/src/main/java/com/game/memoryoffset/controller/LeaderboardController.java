package com.game.memoryoffset.controller;

import com.game.memoryoffset.entity.Leaderboard;
import com.game.memoryoffset.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*")
public class LeaderboardController {

    @Autowired
    private GameService gameService;

    @GetMapping
    public ResponseEntity<List<Leaderboard>> getLeaderboard(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<Leaderboard> leaderboard = gameService.getLeaderboard(limit);
        return ResponseEntity.ok(leaderboard);
    }
}
