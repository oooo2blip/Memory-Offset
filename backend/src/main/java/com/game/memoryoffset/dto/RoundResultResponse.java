package com.game.memoryoffset.dto;

import java.util.List;

public class RoundResultResponse {
    private String sessionCode;
    private String playerName;
    private int roundNumber;
    private int maxRounds;
    private boolean isGameComplete;

    private int totalItems;
    private int realItemsCount;
    private int fakeItemsCount;

    private int realCorrectCount;
    private int realWrongCount;
    private int fakeCorrectCount;
    private int fakeWrongCount;

    private int modifiedCount;

    private int roundScore;
    private int baseScore;
    private int comboBonusScore;
    private int totalScore;

    private int currentCombo;
    private int maxCombo;
    private boolean comboBroken;
    private boolean comboActivated;

    private int starRating;
    private int hintsUsed;
    private int hintsPenalty;
    private double roundAccuracy;

    private boolean isRetroChallenge;
    private RetroResult retroResult;

    private DifficultyInfo difficulty;
    private List<ItemResult> items;
    private NextRoundInfo nextRound;

    public RoundResultResponse() {
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public void setMaxRounds(int maxRounds) {
        this.maxRounds = maxRounds;
    }

    public boolean isGameComplete() {
        return isGameComplete;
    }

    public void setGameComplete(boolean gameComplete) {
        isGameComplete = gameComplete;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public int getRealItemsCount() {
        return realItemsCount;
    }

    public void setRealItemsCount(int realItemsCount) {
        this.realItemsCount = realItemsCount;
    }

    public int getFakeItemsCount() {
        return fakeItemsCount;
    }

    public void setFakeItemsCount(int fakeItemsCount) {
        this.fakeItemsCount = fakeItemsCount;
    }

    public int getRealCorrectCount() {
        return realCorrectCount;
    }

    public void setRealCorrectCount(int realCorrectCount) {
        this.realCorrectCount = realCorrectCount;
    }

    public int getRealWrongCount() {
        return realWrongCount;
    }

    public void setRealWrongCount(int realWrongCount) {
        this.realWrongCount = realWrongCount;
    }

    public int getFakeCorrectCount() {
        return fakeCorrectCount;
    }

    public void setFakeCorrectCount(int fakeCorrectCount) {
        this.fakeCorrectCount = fakeCorrectCount;
    }

    public int getFakeWrongCount() {
        return fakeWrongCount;
    }

    public void setFakeWrongCount(int fakeWrongCount) {
        this.fakeWrongCount = fakeWrongCount;
    }

    public int getModifiedCount() {
        return modifiedCount;
    }

    public void setModifiedCount(int modifiedCount) {
        this.modifiedCount = modifiedCount;
    }

    public int getRoundScore() {
        return roundScore;
    }

    public void setRoundScore(int roundScore) {
        this.roundScore = roundScore;
    }

    public int getBaseScore() {
        return baseScore;
    }

    public void setBaseScore(int baseScore) {
        this.baseScore = baseScore;
    }

    public int getComboBonusScore() {
        return comboBonusScore;
    }

    public void setComboBonusScore(int comboBonusScore) {
        this.comboBonusScore = comboBonusScore;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getCurrentCombo() {
        return currentCombo;
    }

    public void setCurrentCombo(int currentCombo) {
        this.currentCombo = currentCombo;
    }

    public int getMaxCombo() {
        return maxCombo;
    }

    public void setMaxCombo(int maxCombo) {
        this.maxCombo = maxCombo;
    }

    public boolean isComboBroken() {
        return comboBroken;
    }

    public void setComboBroken(boolean comboBroken) {
        this.comboBroken = comboBroken;
    }

    public boolean isComboActivated() {
        return comboActivated;
    }

    public void setComboActivated(boolean comboActivated) {
        this.comboActivated = comboActivated;
    }

    public int getStarRating() {
        return starRating;
    }

    public void setStarRating(int starRating) {
        this.starRating = starRating;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public void setHintsUsed(int hintsUsed) {
        this.hintsUsed = hintsUsed;
    }

    public int getHintsPenalty() {
        return hintsPenalty;
    }

    public void setHintsPenalty(int hintsPenalty) {
        this.hintsPenalty = hintsPenalty;
    }

    public double getRoundAccuracy() {
        return roundAccuracy;
    }

    public void setRoundAccuracy(double roundAccuracy) {
        this.roundAccuracy = roundAccuracy;
    }

    public boolean isRetroChallenge() {
        return isRetroChallenge;
    }

    public void setRetroChallenge(boolean retroChallenge) {
        isRetroChallenge = retroChallenge;
    }

    public RetroResult getRetroResult() {
        return retroResult;
    }

    public void setRetroResult(RetroResult retroResult) {
        this.retroResult = retroResult;
    }

    public DifficultyInfo getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyInfo difficulty) {
        this.difficulty = difficulty;
    }

    public List<ItemResult> getItems() {
        return items;
    }

    public void setItems(List<ItemResult> items) {
        this.items = items;
    }

    public NextRoundInfo getNextRound() {
        return nextRound;
    }

    public void setNextRound(NextRoundInfo nextRound) {
        this.nextRound = nextRound;
    }

    public static class ItemResult {
        private int index;
        private String originalContent;
        private String modifiedContent;
        private boolean isFake;
        private Boolean isModified;
        private String modifyType;
        private Boolean userAnswer;
        private Boolean userFakeAnswer;
        private Boolean isCorrect;
        private Boolean isFakeCorrect;

        public ItemResult() {
        }

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public String getOriginalContent() {
            return originalContent;
        }

        public void setOriginalContent(String originalContent) {
            this.originalContent = originalContent;
        }

        public String getModifiedContent() {
            return modifiedContent;
        }

        public void setModifiedContent(String modifiedContent) {
            this.modifiedContent = modifiedContent;
        }

        public boolean isFake() {
            return isFake;
        }

        public void setFake(boolean fake) {
            isFake = fake;
        }

        public Boolean getIsModified() {
            return isModified;
        }

        public void setIsModified(Boolean modified) {
            isModified = modified;
        }

        public String getModifyType() {
            return modifyType;
        }

        public void setModifyType(String modifyType) {
            this.modifyType = modifyType;
        }

        public Boolean getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(Boolean userAnswer) {
            this.userAnswer = userAnswer;
        }

        public Boolean getUserFakeAnswer() {
            return userFakeAnswer;
        }

        public void setUserFakeAnswer(Boolean userFakeAnswer) {
            this.userFakeAnswer = userFakeAnswer;
        }

        public Boolean getIsCorrect() {
            return isCorrect;
        }

        public void setIsCorrect(Boolean correct) {
            isCorrect = correct;
        }

        public Boolean getIsFakeCorrect() {
            return isFakeCorrect;
        }

        public void setIsFakeCorrect(Boolean fakeCorrect) {
            isFakeCorrect = fakeCorrect;
        }
    }

    public static class RetroResult {
        private int referenceRound;
        private boolean wasModified;
        private Boolean userAnswer;
        private boolean isCorrect;

        public RetroResult() {
        }

        public int getReferenceRound() {
            return referenceRound;
        }

        public void setReferenceRound(int referenceRound) {
            this.referenceRound = referenceRound;
        }

        public boolean isWasModified() {
            return wasModified;
        }

        public void setWasModified(boolean wasModified) {
            this.wasModified = wasModified;
        }

        public Boolean getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(Boolean userAnswer) {
            this.userAnswer = userAnswer;
        }

        public boolean isCorrect() {
            return isCorrect;
        }

        public void setCorrect(boolean correct) {
            isCorrect = correct;
        }
    }

    public static class DifficultyInfo {
        private int level;
        private int maxLevel;
        private double progress;
        private int nextLevelAtRound;

        public DifficultyInfo() {
        }

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public int getMaxLevel() {
            return maxLevel;
        }

        public void setMaxLevel(int maxLevel) {
            this.maxLevel = maxLevel;
        }

        public double getProgress() {
            return progress;
        }

        public void setProgress(double progress) {
            this.progress = progress;
        }

        public int getNextLevelAtRound() {
            return nextLevelAtRound;
        }

        public void setNextLevelAtRound(int nextLevelAtRound) {
            this.nextLevelAtRound = nextLevelAtRound;
        }
    }

    public static class NextRoundInfo {
        private int nextRoundNumber;
        private boolean willBeRetroChallenge;

        public NextRoundInfo() {
        }

        public int getNextRoundNumber() {
            return nextRoundNumber;
        }

        public void setNextRoundNumber(int nextRoundNumber) {
            this.nextRoundNumber = nextRoundNumber;
        }

        public boolean isWillBeRetroChallenge() {
            return willBeRetroChallenge;
        }

        public void setWillBeRetroChallenge(boolean willBeRetroChallenge) {
            this.willBeRetroChallenge = willBeRetroChallenge;
        }
    }
}
