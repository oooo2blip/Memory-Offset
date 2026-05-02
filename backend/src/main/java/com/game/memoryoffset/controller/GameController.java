package com.game.memoryoffset.controller;

import com.game.memoryoffset.dto.*;
import com.game.memoryoffset.service.GameService;
import com.game.memoryoffset.service.MultiRoundGameService;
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

    @Autowired
    private MultiRoundGameService multiRoundGameService;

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

    @PostMapping("/round/start")
    public ResponseEntity<GameRoundStartResponse> startNewGameRound(@RequestBody(required = false) GameStartRequest request) {
        String playerName = request != null ? request.getPlayerName() : null;
        GameRoundStartResponse response = multiRoundGameService.startNewGame(playerName);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/round/next/{sessionCode}")
    public ResponseEntity<GameRoundStartResponse> startNextRound(@PathVariable String sessionCode) {
        GameRoundStartResponse response = multiRoundGameService.startNextRound(sessionCode);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/round/judge-phase/{sessionCode}")
    public ResponseEntity<JudgeResponse> enterRoundJudgePhase(@PathVariable String sessionCode) {
        JudgeResponse response = multiRoundGameService.enterJudgePhase(sessionCode);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/round/submit")
    public ResponseEntity<RoundResultResponse> submitRoundAnswers(@RequestBody JudgeRequest request) {
        RoundResultResponse response = multiRoundGameService.submitRoundAnswers(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/round/hint/{sessionCode}")
    public ResponseEntity<JudgeResponse> useHint(
            @PathVariable String sessionCode,
            @RequestParam String hintType) {
        JudgeResponse response = multiRoundGameService.useHint(sessionCode, hintType);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/round/retry/{sessionCode}")
    public ResponseEntity<GameRoundStartResponse> retryCurrentRound(@PathVariable String sessionCode) {
        GameRoundStartResponse response = multiRoundGameService.retryCurrentRound(sessionCode);
        return ResponseEntity.ok(response);
    }
}
