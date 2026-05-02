package com.game.memoryoffset.service;

import com.game.memoryoffset.dto.*;
import com.game.memoryoffset.entity.GameItem;
import com.game.memoryoffset.entity.GameSession;
import com.game.memoryoffset.entity.GameStatus;
import com.game.memoryoffset.entity.Leaderboard;
import com.game.memoryoffset.repository.GameSessionRepository;
import com.game.memoryoffset.repository.LeaderboardRepository;
import com.game.memoryoffset.service.DifficultyService.DifficultyParams;
import com.game.memoryoffset.service.SemanticModifierService.ModificationResult;
import com.game.memoryoffset.service.RetroChallengeService.RetroChallengeData;
import com.game.memoryoffset.service.RetroChallengeService.RoundHistory;
import com.game.memoryoffset.service.ComboScorerService.ComboResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class MultiRoundGameService {

    private static final int MAX_ROUNDS = 10;
    private static final Random RANDOM = new Random();
    private static final int MAX_HINTS = 2;
    private static final int HINT_PENALTY_PER_USE = 10;

    private final Map<String, List<RoundHistory>> sessionRoundHistories = new ConcurrentHashMap<>();
    private final Map<String, DataGeneratorService.Theme> sessionThemes = new ConcurrentHashMap<>();

    @Autowired
    private DataGeneratorService dataGeneratorService;

    @Autowired
    private SemanticModifierService semanticModifierService;

    @Autowired
    private FakeGeneratorService fakeGeneratorService;

    @Autowired
    private DifficultyService difficultyService;

    @Autowired
    private ComboScorerService comboScorerService;

    @Autowired
    private RetroChallengeService retroChallengeService;

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    @Transactional
    public GameRoundStartResponse startNewGame(String playerName) {
        GameSession session = new GameSession();
        session.setSessionCode(generateSessionCode());
        session.setPlayerName(playerName != null && !playerName.isBlank() ? playerName : "匿名玩家");
        session.setRoundNumber(1);
        session.setMaxRounds(MAX_ROUNDS);
        session.setDifficultyLevel(1);
        session.setCombo(0);
        session.setMaxCombo(0);
        session.setBaseScore(0);
        session.setComboBonusScore(0);
        session.setStatus(GameStatus.MEMORY_PHASE);
        session.setHintsRemaining(MAX_HINTS);
        session.setHintsUsed(0);
        session.setIsRetryRound(false);

        sessionRoundHistories.remove(session.getSessionCode());
        sessionRoundHistories.put(session.getSessionCode(), new ArrayList<>());
        sessionThemes.remove(session.getSessionCode());

        return startRound(session, 1);
    }

    @Transactional
    public GameRoundStartResponse startNextRound(String sessionCode) {
        GameSession session = gameSessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + sessionCode));

        int nextRound = session.getRoundNumber() + 1;
        if (nextRound > session.getMaxRounds()) {
            throw new IllegalStateException("游戏已完成所有回合");
        }

        session.setRoundNumber(nextRound);
        session.setStatus(GameStatus.MEMORY_PHASE);
        session.setHintsRemaining(MAX_HINTS);
        session.setHintsUsed(0);
        session.setHintModifiedIndex(null);
        session.setHintUnchangedIndex(null);
        session.setIsRetryRound(false);

        return startRound(session, nextRound);
    }

    @Transactional
    public GameRoundStartResponse retryCurrentRound(String sessionCode) {
        GameSession session = gameSessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + sessionCode));

        int currentRound = session.getRoundNumber();

        session.setStatus(GameStatus.MEMORY_PHASE);
        session.setHintsRemaining(MAX_HINTS);
        session.setHintsUsed(0);
        session.setHintModifiedIndex(null);
        session.setHintUnchangedIndex(null);
        session.setIsRetryRound(true);

        return startRound(session, currentRound);
    }

    @Transactional
    public JudgeResponse useHint(String sessionCode, String hintType) {
        GameSession session = gameSessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + sessionCode));

        if (session.getStatus() != GameStatus.JUDGE_PHASE) {
            throw new IllegalStateException("当前不在判断阶段，无法使用提示");
        }

        if (session.getHintsRemaining() == null || session.getHintsRemaining() <= 0) {
            throw new IllegalStateException("没有剩余的提示次数");
        }

        if ("modified".equals(hintType)) {
            if (session.getHintModifiedIndex() != null) {
                throw new IllegalStateException("该类型提示已使用");
            }
            List<GameItem> modifiedItems = session.getItems().stream()
                    .filter(item -> !Boolean.TRUE.equals(item.getIsFake()))
                    .filter(GameItem::getIsModified)
                    .collect(Collectors.toList());
            if (!modifiedItems.isEmpty()) {
                GameItem selected = modifiedItems.get(RANDOM.nextInt(modifiedItems.size()));
                session.setHintModifiedIndex(selected.getItemIndex());
            }
        } else if ("unchanged".equals(hintType)) {
            if (session.getHintUnchangedIndex() != null) {
                throw new IllegalStateException("该类型提示已使用");
            }
            List<GameItem> unchangedItems = session.getItems().stream()
                    .filter(item -> !Boolean.TRUE.equals(item.getIsFake()))
                    .filter(item -> !Boolean.TRUE.equals(item.getIsModified()))
                    .collect(Collectors.toList());
            if (!unchangedItems.isEmpty()) {
                GameItem selected = unchangedItems.get(RANDOM.nextInt(unchangedItems.size()));
                session.setHintUnchangedIndex(selected.getItemIndex());
            }
        } else {
            throw new IllegalArgumentException("无效的提示类型");
        }

        session.setHintsRemaining(session.getHintsRemaining() - 1);
        session.setHintsUsed(session.getHintsUsed() != null ? session.getHintsUsed() + 1 : 1);

        gameSessionRepository.save(session);

        return buildJudgeResponse(session, difficultyService.getDifficultyParams(
                session.getRoundNumber(), session.getDifficultyLevel()));
    }

    private GameRoundStartResponse startRound(GameSession session, int roundNumber) {
        List<RoundHistory> histories = sessionRoundHistories.get(session.getSessionCode());
        if (histories == null) {
            histories = new ArrayList<>();
            sessionRoundHistories.put(session.getSessionCode(), histories);
        }

        boolean isRetroChallenge = retroChallengeService.shouldTriggerRetroChallenge(roundNumber);

        if (isRetroChallenge && roundNumber > 1) {
            RetroChallengeData retroData = retroChallengeService.generateRetroChallenge(roundNumber, histories);
            if (retroData != null) {
                session.setIsRetroChallenge(true);
                session.setRetroReferenceRound(retroData.getReferenceRound());
                session.setRetroWasModified(retroData.isWasModified());
                
                GameSession savedSession = gameSessionRepository.save(session);
                return buildRetroChallengeResponse(savedSession, retroData);
            }
        }

        session.setIsRetroChallenge(false);

        DifficultyParams difficultyParams = difficultyService.getDifficultyParams(
                roundNumber, session.getDifficultyLevel());
        
        session.setDifficultyLevel(difficultyParams.getDifficultyLevel());

        DataGeneratorService.Theme theme;
        if (Boolean.TRUE.equals(session.getIsRetryRound()) && session.getTheme() != null) {
            theme = DataGeneratorService.Theme.valueOf(session.getTheme());
        } else {
            theme = dataGeneratorService.getRandomTheme();
            session.setTheme(theme.name());
            sessionThemes.put(session.getSessionCode(), theme);
        }

        int realItemCount = difficultyParams.getItemCount();
        List<GameItem> realItems = dataGeneratorService.generateItems(realItemCount, theme);

        List<String> existingContents = realItems.stream()
                .map(GameItem::getOriginalContent)
                .collect(Collectors.toList());

        int fakeItemCount = fakeGeneratorService.calculateFakeItemCount(
                difficultyParams.getDifficultyLevel(), realItemCount);
        List<GameItem> fakeItems = fakeGeneratorService.generateFakeItems(
                fakeItemCount, existingContents, difficultyParams.getDifficultyLevel());

        session.setTotalItems(realItemCount + fakeItemCount);
        session.setFakeItemsCount(fakeItemCount);

        session.getItems().clear();
        for (GameItem item : realItems) {
            session.addItem(item);
        }
        for (GameItem item : fakeItems) {
            session.addItem(item);
        }

        List<GameItem> allItems = new ArrayList<>(session.getItems());
        Collections.shuffle(allItems);
        for (int i = 0; i < allItems.size(); i++) {
            allItems.get(i).setItemIndex(i);
        }

        session.setItems(allItems);
        session.setStatus(GameStatus.MEMORY_PHASE);

        GameSession savedSession = gameSessionRepository.save(session);

        return buildRoundStartResponse(savedSession, difficultyParams);
    }

    @Transactional
    public JudgeResponse enterJudgePhase(String sessionCode) {
        GameSession session = gameSessionRepository.findBySessionCode(sessionCode)
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + sessionCode));

        if (session.getStatus() != GameStatus.MEMORY_PHASE) {
            throw new IllegalStateException("游戏状态不正确");
        }

        if (Boolean.TRUE.equals(session.getIsRetroChallenge())) {
            session.setStatus(GameStatus.JUDGE_PHASE);
            gameSessionRepository.save(session);
            return buildRetroJudgeResponse(session);
        }

        DifficultyParams difficultyParams = difficultyService.getDifficultyParams(
                session.getRoundNumber(), session.getDifficultyLevel());

        List<GameItem> realItems = session.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsFake()))
                .collect(Collectors.toList());

        for (GameItem item : realItems) {
            ModificationResult result = semanticModifierService.modifyContentSemantically(
                    item.getOriginalContent(),
                    item.getItemType(),
                    difficultyParams.getDifficultyLevel()
            );
            item.setModifiedContent(result.getModifiedContent());
            item.setModifyType(result.getModifyType());
            item.setIsModified(!result.getModifiedContent().equals(item.getOriginalContent()));
        }

        double modifyPercentage = difficultyParams.getModifyPercentageMin() +
                RANDOM.nextDouble() * (difficultyParams.getModifyPercentageMax() - difficultyParams.getModifyPercentageMin());
        int targetModifyCount = (int) Math.ceil(realItems.size() * modifyPercentage);

        long alreadyModified = realItems.stream()
                .filter(GameItem::getIsModified)
                .count();

        int needMore = targetModifyCount - (int) alreadyModified;
        if (needMore > 0) {
            List<GameItem> unmodified = realItems.stream()
                    .filter(item -> !Boolean.TRUE.equals(item.getIsModified()))
                    .collect(Collectors.toList());
            Collections.shuffle(unmodified);

            for (int i = 0; i < needMore && i < unmodified.size(); i++) {
                GameItem item = unmodified.get(i);
                ModificationResult result = semanticModifierService.modifyContentSemantically(
                        item.getOriginalContent(),
                        item.getItemType(),
                        difficultyParams.getDifficultyLevel()
                );
                if (!result.getModifiedContent().equals(item.getOriginalContent())) {
                    item.setModifiedContent(result.getModifiedContent());
                    item.setModifyType(result.getModifyType());
                    item.setIsModified(true);
                }
            }
        }

        long modifiedCount = realItems.stream()
                .filter(GameItem::getIsModified)
                .count();
        session.setModifiedCount((int) modifiedCount);

        List<GameItem> allItems = new ArrayList<>(session.getItems());
        Collections.shuffle(allItems);
        for (int i = 0; i < allItems.size(); i++) {
            allItems.get(i).setItemIndex(i);
        }
        session.setItems(allItems);

        session.setStatus(GameStatus.JUDGE_PHASE);
        GameSession savedSession = gameSessionRepository.save(session);

        return buildJudgeResponse(savedSession, difficultyParams);
    }

    @Transactional
    public RoundResultResponse submitRoundAnswers(JudgeRequest request) {
        GameSession session = gameSessionRepository.findBySessionCode(request.getSessionCode())
                .orElseThrow(() -> new IllegalArgumentException("游戏会话不存在: " + request.getSessionCode()));

        if (session.getStatus() != GameStatus.JUDGE_PHASE) {
            throw new IllegalStateException("游戏状态不正确");
        }

        if (Boolean.TRUE.equals(session.getIsRetroChallenge())) {
            return processRetroChallengeAnswer(session, request);
        }

        Map<Integer, JudgeRequest.ItemJudge> answerMap = request.getAnswers().stream()
                .collect(Collectors.toMap(
                    JudgeRequest.ItemJudge::getIndex,
                    a -> a,
                    (existing, replacement) -> existing
                ));

        int realCorrect = 0;
        int realWrong = 0;
        int fakeCorrect = 0;
        int fakeWrong = 0;
        int currentCombo = session.getCombo();
        int maxCombo = session.getMaxCombo();
        int baseScore = session.getBaseScore();
        int comboBonus = session.getComboBonusScore();
        boolean comboBroken = false;
        boolean comboActivated = false;

        for (GameItem item : session.getItems()) {
            JudgeRequest.ItemJudge answer = answerMap.get(item.getItemIndex());
            if (answer != null) {
                if (Boolean.TRUE.equals(item.getIsFake())) {
                    item.setUserFakeAnswer(answer.getUserFakeAnswer());
                    boolean isFakeCorrect = Objects.equals(Boolean.TRUE, answer.getUserFakeAnswer());
                    item.setIsFakeCorrect(isFakeCorrect);

                    if (isFakeCorrect) {
                        fakeCorrect++;
                        ComboResult comboResult = comboScorerService.processAnswer(
                                true, currentCombo, maxCombo, baseScore, comboBonus);
                        currentCombo = comboResult.getNewCombo();
                        maxCombo = comboResult.getMaxCombo();
                        baseScore = comboResult.getBaseScore();
                        comboBonus = comboResult.getComboBonus();
                        if (comboResult.isComboActivated()) {
                            comboActivated = true;
                        }
                    } else {
                        fakeWrong++;
                        if (currentCombo > 0) {
                            comboBroken = true;
                        }
                        currentCombo = 0;
                    }
                } else {
                    item.setUserAnswer(answer.getUserAnswer());
                    boolean isCorrect = Objects.equals(item.getIsModified(), answer.getUserAnswer());
                    item.setIsCorrect(isCorrect);

                    if (isCorrect) {
                        realCorrect++;
                        ComboResult comboResult = comboScorerService.processAnswer(
                                true, currentCombo, maxCombo, baseScore, comboBonus);
                        currentCombo = comboResult.getNewCombo();
                        maxCombo = comboResult.getMaxCombo();
                        baseScore = comboResult.getBaseScore();
                        comboBonus = comboResult.getComboBonus();
                        if (comboResult.isComboActivated()) {
                            comboActivated = true;
                        }
                    } else {
                        realWrong++;
                        if (currentCombo > 0) {
                            comboBroken = true;
                        }
                        currentCombo = 0;
                    }
                }
            }
        }

        session.setCorrectCount(realCorrect);
        session.setWrongCount(realWrong);
        session.setFakeCorrectCount(fakeCorrect);
        session.setFakeWrongCount(fakeWrong);
        session.setCombo(currentCombo);
        session.setMaxCombo(maxCombo);
        session.setBaseScore(baseScore);
        session.setComboBonusScore(comboBonus);

        int totalCorrect = realCorrect + fakeCorrect;
        int totalItems = session.getItems().size();
        
        int hintsUsed = session.getHintsUsed() != null ? session.getHintsUsed() : 0;
        int hintsPenalty = hintsUsed * HINT_PENALTY_PER_USE;

        double accuracy = totalItems > 0 ? (double) totalCorrect / totalItems * 100 : 0;
        int starRating = calculateStarRating(accuracy, hintsUsed);
        session.setStarRating(starRating);

        ComboResult finalResult = comboScorerService.calculateFinalScore(
                totalCorrect, totalItems, maxCombo);
        int totalScore = Math.max(0, finalResult.getTotalScore() - hintsPenalty);
        session.setScore(totalScore);

        saveRoundHistory(session);

        boolean isGameComplete = session.getRoundNumber() >= session.getMaxRounds();
        session.setStatus(isGameComplete ? GameStatus.COMPLETED : GameStatus.MEMORY_PHASE);

        if (isGameComplete) {
            session.setCompletedAt(LocalDateTime.now());
            saveToLeaderboard(session);
        }

        GameSession savedSession = gameSessionRepository.save(session);

        return buildRoundResultResponse(savedSession, realCorrect, realWrong, fakeCorrect, fakeWrong,
                comboBroken, comboActivated, isGameComplete, starRating, hintsUsed, hintsPenalty, accuracy);
    }

    private RoundResultResponse processRetroChallengeAnswer(GameSession session, JudgeRequest request) {
        Boolean userAnswer = request.getRetroUserAnswer();
        session.setRetroUserAnswer(userAnswer);

        boolean isCorrect = Objects.equals(session.getRetroWasModified(), userAnswer);
        session.setRetroIsCorrect(isCorrect);

        int currentCombo = session.getCombo();
        int maxCombo = session.getMaxCombo();
        int baseScore = session.getBaseScore();
        int comboBonus = session.getComboBonusScore();
        boolean comboBroken = false;
        boolean comboActivated = false;

        if (isCorrect) {
            ComboResult comboResult = comboScorerService.processAnswer(
                    true, currentCombo, maxCombo, baseScore, comboBonus);
            currentCombo = comboResult.getNewCombo();
            maxCombo = comboResult.getMaxCombo();
            baseScore = comboResult.getBaseScore();
            comboBonus = comboResult.getComboBonus();
            if (comboResult.isComboActivated()) {
                comboActivated = true;
            }
        } else {
            if (currentCombo > 0) {
                comboBroken = true;
            }
            currentCombo = 0;
        }

        session.setCombo(currentCombo);
        session.setMaxCombo(maxCombo);
        session.setBaseScore(baseScore);
        session.setComboBonusScore(comboBonus);

        boolean isGameComplete = session.getRoundNumber() >= session.getMaxRounds();
        session.setStatus(isGameComplete ? GameStatus.COMPLETED : GameStatus.MEMORY_PHASE);
        session.setIsRetroChallenge(false);

        if (isGameComplete) {
            session.setCompletedAt(LocalDateTime.now());
            saveToLeaderboard(session);
        }

        GameSession savedSession = gameSessionRepository.save(session);

        return buildRetroResultResponse(savedSession, isCorrect, comboBroken, comboActivated, isGameComplete);
    }

    private void saveRoundHistory(GameSession session) {
        List<RoundHistory> histories = sessionRoundHistories.computeIfAbsent(
                session.getSessionCode(), k -> new ArrayList<>());

        List<GameItem> itemsCopy = new ArrayList<>();
        for (GameItem item : session.getItems()) {
            GameItem copy = new GameItem();
            copy.setItemIndex(item.getItemIndex());
            copy.setOriginalContent(item.getOriginalContent());
            copy.setModifiedContent(item.getModifiedContent());
            copy.setItemType(item.getItemType());
            copy.setIsModified(item.getIsModified());
            copy.setIsFake(item.getIsFake());
            itemsCopy.add(copy);
        }

        RoundHistory history = new RoundHistory(
                session.getRoundNumber(),
                itemsCopy,
                session.getModifiedCount() != null ? session.getModifiedCount() : 0,
                session.getTotalItems()
        );
        histories.add(history);
    }

    private GameRoundStartResponse buildRoundStartResponse(GameSession session, DifficultyParams params) {
        GameRoundStartResponse response = new GameRoundStartResponse();
        response.setSessionCode(session.getSessionCode());
        response.setRoundNumber(session.getRoundNumber());
        response.setMaxRounds(session.getMaxRounds());
        response.setTotalItems(session.getTotalItems());
        response.setMemoryTimeSeconds(params.getMemoryTimeSeconds());
        response.setRetroChallenge(false);

        List<GameRoundStartResponse.ItemDto> items = session.getItems().stream()
                .sorted(Comparator.comparing(GameItem::getItemIndex))
                .map(item -> new GameRoundStartResponse.ItemDto(
                        item.getItemIndex(),
                        item.getOriginalContent(),
                        item.getItemType(),
                        Boolean.TRUE.equals(item.getIsFake())
                ))
                .collect(Collectors.toList());
        response.setItems(items);

        GameRoundStartResponse.DifficultyInfo difficulty = new GameRoundStartResponse.DifficultyInfo();
        difficulty.setLevel(params.getDifficultyLevel());
        difficulty.setMaxLevel(difficultyService.getMaxDifficultyLevel());
        difficulty.setProgress(params.getDifficultyProgress());
        difficulty.setParams(params.toMap());
        response.setDifficulty(difficulty);

        GameRoundStartResponse.ComboInfo combo = new GameRoundStartResponse.ComboInfo();
        combo.setCurrent(session.getCombo() != null ? session.getCombo() : 0);
        combo.setMax(session.getMaxCombo() != null ? session.getMaxCombo() : 0);
        combo.setThreshold(ComboScorerService.getComboThreshold());
        combo.setMultiplier(ComboScorerService.getComboMultiplier());
        combo.setActive(combo.getCurrent() >= ComboScorerService.getComboThreshold());
        response.setCombo(combo);

        if (session.getTheme() != null) {
            response.setTheme(session.getTheme());
            try {
                DataGeneratorService.Theme theme = DataGeneratorService.Theme.valueOf(session.getTheme());
                response.setThemeDisplayName(theme.getDisplayName());
            } catch (IllegalArgumentException e) {
                response.setThemeDisplayName(session.getTheme());
            }
        }
        response.setHintsRemaining(session.getHintsRemaining() != null ? session.getHintsRemaining() : MAX_HINTS);
        response.setHintsUsed(session.getHintsUsed() != null ? session.getHintsUsed() : 0);
        response.setRetryRound(Boolean.TRUE.equals(session.getIsRetryRound()));

        return response;
    }

    private GameRoundStartResponse buildRetroChallengeResponse(GameSession session, RetroChallengeData data) {
        GameRoundStartResponse response = new GameRoundStartResponse();
        response.setSessionCode(session.getSessionCode());
        response.setRoundNumber(session.getRoundNumber());
        response.setMaxRounds(session.getMaxRounds());
        response.setTotalItems(data.getReferenceItems().size());
        response.setMemoryTimeSeconds(3);
        response.setRetroChallenge(true);

        List<GameRoundStartResponse.ItemDto> items = new ArrayList<>();
        for (int i = 0; i < data.getReferenceItems().size(); i++) {
            items.add(new GameRoundStartResponse.ItemDto(i, data.getReferenceItems().get(i), "text", false));
        }
        response.setItems(items);

        GameRoundStartResponse.RetroChallengeInfo retroInfo = new GameRoundStartResponse.RetroChallengeInfo();
        retroInfo.setReferenceRound(data.getReferenceRound());
        retroInfo.setReferenceItems(data.getReferenceItems());
        retroInfo.setOriginalTotalItems(data.getOriginalTotalItems());
        response.setRetroChallenge(retroInfo);

        return response;
    }

    private JudgeResponse buildJudgeResponse(GameSession session, DifficultyParams params) {
        JudgeResponse response = new JudgeResponse();
        response.setSessionCode(session.getSessionCode());
        response.setRoundNumber(session.getRoundNumber());
        response.setTotalItems(session.getTotalItems());
        response.setRetroChallenge(false);

        long realCount = session.getItems().stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsFake()))
                .count();
        response.setRealItemsCount((int) realCount);
        response.setFakeItemsCount(session.getFakeItemsCount() != null ? session.getFakeItemsCount() : 0);

        List<JudgeResponse.ItemDto> items = session.getItems().stream()
                .sorted(Comparator.comparing(GameItem::getItemIndex))
                .map(item -> new JudgeResponse.ItemDto(
                        item.getItemIndex(),
                        item.getModifiedContent(),
                        item.getItemType(),
                        item.getModifyType(),
                        Boolean.TRUE.equals(item.getIsFake())
                ))
                .collect(Collectors.toList());
        response.setItems(items);

        JudgeResponse.ComboInfo combo = new JudgeResponse.ComboInfo();
        combo.setCurrent(session.getCombo() != null ? session.getCombo() : 0);
        combo.setMax(session.getMaxCombo() != null ? session.getMaxCombo() : 0);
        combo.setThreshold(ComboScorerService.getComboThreshold());
        combo.setMultiplier(ComboScorerService.getComboMultiplier());
        combo.setActive(combo.getCurrent() >= ComboScorerService.getComboThreshold());
        response.setCombo(combo);

        JudgeResponse.DifficultyInfo difficulty = new JudgeResponse.DifficultyInfo();
        difficulty.setLevel(params.getDifficultyLevel());
        difficulty.setMaxLevel(difficultyService.getMaxDifficultyLevel());
        difficulty.setProgress(params.getDifficultyProgress());
        response.setDifficulty(difficulty);

        response.setHintsRemaining(session.getHintsRemaining() != null ? session.getHintsRemaining() : MAX_HINTS);
        response.setHintsUsed(session.getHintsUsed() != null ? session.getHintsUsed() : 0);
        response.setHintModifiedIndex(session.getHintModifiedIndex());
        response.setHintUnchangedIndex(session.getHintUnchangedIndex());

        return response;
    }

    private JudgeResponse buildRetroJudgeResponse(GameSession session) {
        JudgeResponse response = new JudgeResponse();
        response.setSessionCode(session.getSessionCode());
        response.setRoundNumber(session.getRoundNumber());
        response.setRetroChallenge(true);

        JudgeResponse.RetroJudgeInfo retroInfo = new JudgeResponse.RetroJudgeInfo();
        retroInfo.setReferenceRound(session.getRetroReferenceRound());
        response.setRetroJudge(retroInfo);

        return response;
    }

    private RoundResultResponse buildRoundResultResponse(
            GameSession session, int realCorrect, int realWrong,
            int fakeCorrect, int fakeWrong,
            boolean comboBroken, boolean comboActivated, boolean isGameComplete,
            int starRating, int hintsUsed, int hintsPenalty, double roundAccuracy) {

        RoundResultResponse response = new RoundResultResponse();
        response.setSessionCode(session.getSessionCode());
        response.setPlayerName(session.getPlayerName());
        response.setRoundNumber(session.getRoundNumber());
        response.setMaxRounds(session.getMaxRounds());
        response.setGameComplete(isGameComplete);
        response.setRetroChallenge(false);

        response.setTotalItems(session.getTotalItems());
        response.setRealItemsCount(session.getTotalItems() -
                (session.getFakeItemsCount() != null ? session.getFakeItemsCount() : 0));
        response.setFakeItemsCount(session.getFakeItemsCount() != null ? session.getFakeItemsCount() : 0);
        response.setModifiedCount(session.getModifiedCount() != null ? session.getModifiedCount() : 0);

        response.setRealCorrectCount(realCorrect);
        response.setRealWrongCount(realWrong);
        response.setFakeCorrectCount(fakeCorrect);
        response.setFakeWrongCount(fakeWrong);

        int roundScore = (realCorrect + fakeCorrect) * ComboScorerService.getBaseScorePerCorrect();
        response.setRoundScore(roundScore);
        response.setBaseScore(session.getBaseScore() != null ? session.getBaseScore() : 0);
        response.setComboBonusScore(session.getComboBonusScore() != null ? session.getComboBonusScore() : 0);
        response.setTotalScore(session.getScore() != null ? session.getScore() : 0);

        response.setCurrentCombo(session.getCombo() != null ? session.getCombo() : 0);
        response.setMaxCombo(session.getMaxCombo() != null ? session.getMaxCombo() : 0);
        response.setComboBroken(comboBroken);
        response.setComboActivated(comboActivated);

        response.setStarRating(starRating);
        response.setHintsUsed(hintsUsed);
        response.setHintsPenalty(hintsPenalty);
        response.setRoundAccuracy(roundAccuracy);

        List<RoundResultResponse.ItemResult> items = session.getItems().stream()
                .sorted(Comparator.comparing(GameItem::getItemIndex))
                .map(item -> {
                    RoundResultResponse.ItemResult result = new RoundResultResponse.ItemResult();
                    result.setIndex(item.getItemIndex());
                    result.setOriginalContent(item.getOriginalContent());
                    result.setModifiedContent(item.getModifiedContent());
                    result.setFake(Boolean.TRUE.equals(item.getIsFake()));
                    result.setIsModified(item.getIsModified());
                    result.setModifyType(item.getModifyType());
                    result.setUserAnswer(item.getUserAnswer());
                    result.setUserFakeAnswer(item.getUserFakeAnswer());
                    result.setIsCorrect(item.getIsCorrect());
                    result.setIsFakeCorrect(item.getIsFakeCorrect());
                    return result;
                })
                .collect(Collectors.toList());
        response.setItems(items);

        if (!isGameComplete) {
            RoundResultResponse.NextRoundInfo nextRound = new RoundResultResponse.NextRoundInfo();
            int nextRoundNum = session.getRoundNumber() + 1;
            nextRound.setNextRoundNumber(nextRoundNum);
            nextRound.setWillBeRetroChallenge(retroChallengeService.shouldTriggerRetroChallenge(nextRoundNum));
            response.setNextRound(nextRound);
        }

        return response;
    }

    private RoundResultResponse buildRetroResultResponse(
            GameSession session, boolean isCorrect,
            boolean comboBroken, boolean comboActivated, boolean isGameComplete) {

        RoundResultResponse response = new RoundResultResponse();
        response.setSessionCode(session.getSessionCode());
        response.setPlayerName(session.getPlayerName());
        response.setRoundNumber(session.getRoundNumber());
        response.setMaxRounds(session.getMaxRounds());
        response.setGameComplete(isGameComplete);
        response.setRetroChallenge(true);

        RoundResultResponse.RetroResult retroResult = new RoundResultResponse.RetroResult();
        retroResult.setReferenceRound(session.getRetroReferenceRound());
        retroResult.setWasModified(Boolean.TRUE.equals(session.getRetroWasModified()));
        retroResult.setUserAnswer(session.getRetroUserAnswer());
        retroResult.setCorrect(isCorrect);
        response.setRetroResult(retroResult);

        response.setTotalScore(session.getScore() != null ? session.getScore() : 0);
        response.setCurrentCombo(session.getCombo() != null ? session.getCombo() : 0);
        response.setMaxCombo(session.getMaxCombo() != null ? session.getMaxCombo() : 0);
        response.setComboBroken(comboBroken);
        response.setComboActivated(comboActivated);

        if (!isGameComplete) {
            RoundResultResponse.NextRoundInfo nextRound = new RoundResultResponse.NextRoundInfo();
            int nextRoundNum = session.getRoundNumber() + 1;
            nextRound.setNextRoundNumber(nextRoundNum);
            nextRound.setWillBeRetroChallenge(retroChallengeService.shouldTriggerRetroChallenge(nextRoundNum));
            response.setNextRound(nextRound);
        }

        return response;
    }

    private void saveToLeaderboard(GameSession session) {
        Leaderboard leaderboard = new Leaderboard();
        leaderboard.setPlayerName(session.getPlayerName());
        leaderboard.setScore(session.getScore() != null ? session.getScore() : 0);
        leaderboard.setCorrectCount(
                (session.getCorrectCount() != null ? session.getCorrectCount() : 0) +
                (session.getFakeCorrectCount() != null ? session.getFakeCorrectCount() : 0)
        );
        leaderboard.setTotalItems(session.getTotalItems());
        leaderboard.setSessionCode(session.getSessionCode());
        leaderboardRepository.save(leaderboard);
    }

    private int calculateStarRating(double accuracy, int hintsUsed) {
        double adjustedAccuracy = accuracy;
        if (hintsUsed > 0) {
            adjustedAccuracy = Math.max(0, accuracy - (hintsUsed * 10));
        }

        if (adjustedAccuracy >= 71) {
            return 3;
        } else if (adjustedAccuracy >= 41) {
            return 2;
        } else {
            return 1;
        }
    }

    private String generateSessionCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
