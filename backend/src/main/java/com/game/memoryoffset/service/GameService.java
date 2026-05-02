package com.game.memoryoffset.service;

import com.game.memoryoffset.dto.*;
import com.game.memoryoffset.entity.GameItem;
import com.game.memoryoffset.entity.GameSession;
import com.game.memoryoffset.entity.GameStatus;
import com.game.memoryoffset.entity.Leaderboard;
import com.game.memoryoffset.repository.GameSessionRepository;
import com.game.memoryoffset.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GameService {

    private static final int MIN_ITEMS = 5;
    private static final int MAX_ITEMS = 8;
    private static final int MEMORY_TIME_SECONDS = 5;
    private static final double MODIFY_PERCENTAGE_MIN = 0.30;
    private static final double MODIFY_PERCENTAGE_MAX = 0.60;

    @Autowired
    private DataGeneratorService dataGeneratorService;

    @Autowired
    private ContentModifierService contentModifierService;

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    @Transactional
    public GameStartResponse startGame(String playerName) {
        int itemCount = MIN_ITEMS + new Random().nextInt(MAX_ITEMS - MIN_ITEMS + 1);
        
        GameSession session = new GameSession();
        session.setSessionCode(generateSessionCode());
        session.setPlayerName(playerName != null && !playerName.isBlank() ? playerName : "匿名玩家");
        session.setTotalItems(itemCount);
        session.setStatus(GameStatus.MEMORY_PHASE);
        
        List<GameItem> items = dataGeneratorService.generateItems(itemCount);
        for (GameItem item : items) {
            session.addItem(item);
        }
        
        GameSession savedSession = gameSessionRepository.save(session);
        
        GameStartResponse response = new GameStartResponse();
        response.setSessionCode(savedSession.getSessionCode());
        response.setTotalItems(savedSession.getTotalItems());
        response.setMemoryTimeSeconds(MEMORY_TIME_SECONDS);
        response.setItems(items.stream()
                .map(item -> new GameStartResponse.ItemDto(item.getItemIndex(), item.getOriginalContent(), item.getItemType()))
                .collect(Collectors.toList()));
        
        return response;
    }

    @Transactional
    public List<GameStartResponse.ItemDto> enterJudgePhase(String sessionCode) {
        GameSession session = gameSessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + sessionCode));
        
        if (session.getStatus() != GameStatus.MEMORY_PHASE) {
            throw new IllegalStateException("游戏状态不正确");
        }
        
        contentModifierService.modifyItems(session.getItems(), MODIFY_PERCENTAGE_MIN, MODIFY_PERCENTAGE_MAX);
        
        long modifiedCount = session.getItems().stream()
                .filter(GameItem::getIsModified)
                .count();
        session.setModifiedCount((int) modifiedCount);
        
        List<GameItem> displayOrder = new ArrayList<>(session.getItems());
        Collections.shuffle(displayOrder);
        
        Map<Integer, GameItem> originalMap = session.getItems().stream()
                .collect(Collectors.toMap(GameItem::getItemIndex, item -> item));
        
        for (int i = 0; i < displayOrder.size(); i++) {
            GameItem item = originalMap.get(displayOrder.get(i).getItemIndex());
            item.setItemIndex(i);
        }
        
        session.setStatus(GameStatus.JUDGE_PHASE);
        GameSession savedSession = gameSessionRepository.save(session);
        
        return savedSession.getItems().stream()
                .sorted(Comparator.comparing(GameItem::getItemIndex))
                .map(item -> new GameStartResponse.ItemDto(item.getItemIndex(), item.getModifiedContent(), item.getItemType()))
                .collect(Collectors.toList());
    }

    @Transactional
    public ResultResponse submitAnswers(JudgeRequest request) {
        GameSession session = gameSessionRepository.findBySessionCode(request.getSessionCode())
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + request.getSessionCode()));
        
        if (session.getStatus() != GameStatus.JUDGE_PHASE) {
            throw new IllegalStateException("游戏状态不正确");
        }
        
        Map<Integer, JudgeRequest.ItemJudge> answerMap = request.getAnswers().stream()
                .collect(Collectors.toMap(
                    JudgeRequest.ItemJudge::getIndex,
                    a -> a,
                    (existing, replacement) -> existing
                ));
        
        int correctCount = 0;
        int wrongCount = 0;
        
        for (GameItem item : session.getItems()) {
            JudgeRequest.ItemJudge answer = answerMap.get(item.getItemIndex());
            if (answer != null) {
                item.setUserAnswer(answer.getUserAnswer());
                boolean isCorrect = Objects.equals(item.getIsModified(), answer.getUserAnswer());
                item.setIsCorrect(isCorrect);
                if (isCorrect) {
                    correctCount++;
                } else {
                    wrongCount++;
                }
            }
        }
        
        int score = calculateScore(correctCount, session.getTotalItems());
        
        session.setCorrectCount(correctCount);
        session.setWrongCount(wrongCount);
        session.setScore(score);
        session.setStatus(GameStatus.COMPLETED);
        session.setCompletedAt(LocalDateTime.now());
        
        GameSession savedSession = gameSessionRepository.save(session);
        
        saveToLeaderboard(savedSession);
        
        return buildResultResponse(savedSession);
    }

    private int calculateScore(int correctCount, int totalItems) {
        if (totalItems == 0) return 0;
        double accuracy = (double) correctCount / totalItems;
        return (int) (accuracy * 100);
    }

    private void saveToLeaderboard(GameSession session) {
        Leaderboard leaderboard = new Leaderboard();
        leaderboard.setPlayerName(session.getPlayerName());
        leaderboard.setScore(session.getScore());
        leaderboard.setCorrectCount(session.getCorrectCount());
        leaderboard.setTotalItems(session.getTotalItems());
        leaderboard.setSessionCode(session.getSessionCode());
        leaderboardRepository.save(leaderboard);
    }

    private ResultResponse buildResultResponse(GameSession session) {
        ResultResponse response = new ResultResponse();
        response.setSessionCode(session.getSessionCode());
        response.setPlayerName(session.getPlayerName());
        response.setTotalItems(session.getTotalItems());
        response.setCorrectCount(session.getCorrectCount());
        response.setWrongCount(session.getWrongCount());
        response.setModifiedCount(session.getModifiedCount());
        response.setScore(session.getScore());
        
        List<ResultResponse.ItemResult> itemResults = session.getItems().stream()
                .sorted(Comparator.comparing(GameItem::getItemIndex))
                .map(item -> {
                    ResultResponse.ItemResult result = new ResultResponse.ItemResult();
                    result.setIndex(item.getItemIndex());
                    result.setOriginalContent(item.getOriginalContent());
                    result.setModifiedContent(item.getModifiedContent());
                    result.setIsModified(item.getIsModified());
                    result.setUserAnswer(item.getUserAnswer());
                    result.setIsCorrect(item.getIsCorrect());
                    return result;
                })
                .collect(Collectors.toList());
        
        response.setItems(itemResults);
        return response;
    }

    public List<Leaderboard> getLeaderboard(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return leaderboardRepository.findAllByOrderByScoreDescCreatedAtAsc(pageable);
    }

    private String generateSessionCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
