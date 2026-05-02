package com.game.memoryoffset.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "game_sessions")
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_code", unique = true, nullable = false, length = 50)
    private String sessionCode;

    @OneToMany(mappedBy = "gameSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("itemIndex ASC")
    private List<GameItem> items = new ArrayList<>();

    @Column(name = "total_items", nullable = false)
    private Integer totalItems;

    @Column(name = "fake_items_count")
    private Integer fakeItemsCount = 0;

    @Column(name = "modified_count")
    private Integer modifiedCount;

    @Column(name = "correct_count")
    private Integer correctCount;

    @Column(name = "wrong_count")
    private Integer wrongCount;

    @Column(name = "fake_correct_count")
    private Integer fakeCorrectCount = 0;

    @Column(name = "fake_wrong_count")
    private Integer fakeWrongCount = 0;

    @Column(name = "score")
    private Integer score;

    @Column(name = "base_score")
    private Integer baseScore = 0;

    @Column(name = "combo_bonus_score")
    private Integer comboBonusScore = 0;

    @Column(name = "round_number")
    private Integer roundNumber = 1;

    @Column(name = "max_rounds")
    private Integer maxRounds = 10;

    @Column(name = "difficulty_level")
    private Integer difficultyLevel = 1;

    @Column(name = "combo")
    private Integer combo = 0;

    @Column(name = "max_combo")
    private Integer maxCombo = 0;

    @Column(name = "is_retro_challenge")
    private Boolean isRetroChallenge = false;

    @Column(name = "retro_reference_round")
    private Integer retroReferenceRound;

    @Column(name = "retro_was_modified")
    private Boolean retroWasModified;

    @Column(name = "retro_user_answer")
    private Boolean retroUserAnswer;

    @Column(name = "retro_is_correct")
    private Boolean retroIsCorrect;

    @Column(name = "theme", length = 50)
    private String theme;

    @Column(name = "hints_remaining")
    private Integer hintsRemaining = 2;

    @Column(name = "hints_used")
    private Integer hintsUsed = 0;

    @Column(name = "hint_modified_index")
    private Integer hintModifiedIndex;

    @Column(name = "hint_unchanged_index")
    private Integer hintUnchangedIndex;

    @Column(name = "star_rating")
    private Integer starRating;

    @Column(name = "is_retry_round")
    private Boolean isRetryRound = false;

    @Column(name = "player_name", length = 100)
    private String playerName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private GameStatus status = GameStatus.MEMORY_PHASE;

    public GameSession() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }

    public List<GameItem> getItems() {
        return items;
    }

    public void setItems(List<GameItem> items) {
        this.items = items;
    }

    public Integer getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(Integer totalItems) {
        this.totalItems = totalItems;
    }

    public Integer getFakeItemsCount() {
        return fakeItemsCount;
    }

    public void setFakeItemsCount(Integer fakeItemsCount) {
        this.fakeItemsCount = fakeItemsCount;
    }

    public Integer getModifiedCount() {
        return modifiedCount;
    }

    public void setModifiedCount(Integer modifiedCount) {
        this.modifiedCount = modifiedCount;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }

    public Integer getFakeCorrectCount() {
        return fakeCorrectCount;
    }

    public void setFakeCorrectCount(Integer fakeCorrectCount) {
        this.fakeCorrectCount = fakeCorrectCount;
    }

    public Integer getFakeWrongCount() {
        return fakeWrongCount;
    }

    public void setFakeWrongCount(Integer fakeWrongCount) {
        this.fakeWrongCount = fakeWrongCount;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getBaseScore() {
        return baseScore;
    }

    public void setBaseScore(Integer baseScore) {
        this.baseScore = baseScore;
    }

    public Integer getComboBonusScore() {
        return comboBonusScore;
    }

    public void setComboBonusScore(Integer comboBonusScore) {
        this.comboBonusScore = comboBonusScore;
    }

    public Integer getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(Integer roundNumber) {
        this.roundNumber = roundNumber;
    }

    public Integer getMaxRounds() {
        return maxRounds;
    }

    public void setMaxRounds(Integer maxRounds) {
        this.maxRounds = maxRounds;
    }

    public Integer getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(Integer difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Integer getCombo() {
        return combo;
    }

    public void setCombo(Integer combo) {
        this.combo = combo;
    }

    public Integer getMaxCombo() {
        return maxCombo;
    }

    public void setMaxCombo(Integer maxCombo) {
        this.maxCombo = maxCombo;
    }

    public Boolean getIsRetroChallenge() {
        return isRetroChallenge;
    }

    public void setIsRetroChallenge(Boolean isRetroChallenge) {
        this.isRetroChallenge = isRetroChallenge;
    }

    public Integer getRetroReferenceRound() {
        return retroReferenceRound;
    }

    public void setRetroReferenceRound(Integer retroReferenceRound) {
        this.retroReferenceRound = retroReferenceRound;
    }

    public Boolean getRetroWasModified() {
        return retroWasModified;
    }

    public void setRetroWasModified(Boolean retroWasModified) {
        this.retroWasModified = retroWasModified;
    }

    public Boolean getRetroUserAnswer() {
        return retroUserAnswer;
    }

    public void setRetroUserAnswer(Boolean retroUserAnswer) {
        this.retroUserAnswer = retroUserAnswer;
    }

    public Boolean getRetroIsCorrect() {
        return retroIsCorrect;
    }

    public void setRetroIsCorrect(Boolean retroIsCorrect) {
        this.retroIsCorrect = retroIsCorrect;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public Integer getHintsRemaining() {
        return hintsRemaining;
    }

    public void setHintsRemaining(Integer hintsRemaining) {
        this.hintsRemaining = hintsRemaining;
    }

    public Integer getHintsUsed() {
        return hintsUsed;
    }

    public void setHintsUsed(Integer hintsUsed) {
        this.hintsUsed = hintsUsed;
    }

    public Integer getHintModifiedIndex() {
        return hintModifiedIndex;
    }

    public void setHintModifiedIndex(Integer hintModifiedIndex) {
        this.hintModifiedIndex = hintModifiedIndex;
    }

    public Integer getHintUnchangedIndex() {
        return hintUnchangedIndex;
    }

    public void setHintUnchangedIndex(Integer hintUnchangedIndex) {
        this.hintUnchangedIndex = hintUnchangedIndex;
    }

    public Integer getStarRating() {
        return starRating;
    }

    public void setStarRating(Integer starRating) {
        this.starRating = starRating;
    }

    public Boolean getIsRetryRound() {
        return isRetryRound;
    }

    public void setIsRetryRound(Boolean isRetryRound) {
        this.isRetryRound = isRetryRound;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public void addItem(GameItem item) {
        items.add(item);
        item.setGameSession(this);
    }
}
