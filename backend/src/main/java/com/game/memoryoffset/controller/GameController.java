package com.game.memoryoffset.controller;

import com.game.memoryoffset.dto.*;
import com.game.memoryoffset.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameService gameService;

    @PostMapping("/start")
    public ResponseEntity<GameStartResponse> startGame(@RequestBody(required = false) GameStartRequest request) {
        String playerName = request != null ? request.getPlayerName() : null;
        GameStartResponse response = gameService.startGame(playerName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/judge-phase/{sessionCode}")
    public ResponseEntity<Map<String, Object>> enterJudgePhase(@PathVariable String sessionCode) {
        List<GameStartResponse.ItemDto> items = gameService.enterJudgePhase(sessionCode);
        Map<String, Object> response = new HashMap<>();
        response.put("sessionCode", sessionCode);
        response.put("items", items);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/submit")
    public ResponseEntity<ResultResponse> submitAnswers(@RequestBody JudgeRequest request) {
        ResultResponse response = gameService.submitAnswers(request);
        return ResponseEntity.ok(response);
    }
}
