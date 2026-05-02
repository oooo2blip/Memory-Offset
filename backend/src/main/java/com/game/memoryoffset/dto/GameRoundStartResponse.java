package com.game.memoryoffset.dto;

import java.util.List;
import java.util.Map;

public class GameRoundStartResponse {
    private String sessionCode;
    private int roundNumber;
    private int maxRounds;
    private List<ItemDto> items;
    private int totalItems;
    private int memoryTimeSeconds;
    private DifficultyInfo difficulty;
    private ComboInfo combo;
    private boolean isRetroChallenge;
    private RetroChallengeInfo retroChallenge;
    private String theme;
    private String themeDisplayName;
    private int hintsRemaining;
    private int hintsUsed;
    private boolean isRetryRound;

    public GameRoundStartResponse() {
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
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

    public List<ItemDto> getItems() {
        return items;
    }

    public void setItems(List<ItemDto> items) {
        this.items = items;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public int getMemoryTimeSeconds() {
        return memoryTimeSeconds;
    }

    public void setMemoryTimeSeconds(int memoryTimeSeconds) {
        this.memoryTimeSeconds = memoryTimeSeconds;
    }

    public DifficultyInfo getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyInfo difficulty) {
        this.difficulty = difficulty;
    }

    public ComboInfo getCombo() {
        return combo;
    }

    public void setCombo(ComboInfo combo) {
        this.combo = combo;
    }

    public boolean isRetroChallenge() {
        return isRetroChallenge;
    }

    public void setRetroChallenge(boolean retroChallenge) {
        isRetroChallenge = retroChallenge;
    }

    public RetroChallengeInfo getRetroChallenge() {
        return retroChallenge;
    }

    public void setRetroChallenge(RetroChallengeInfo retroChallenge) {
        this.retroChallenge = retroChallenge;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getThemeDisplayName() {
        return themeDisplayName;
    }

    public void setThemeDisplayName(String themeDisplayName) {
        this.themeDisplayName = themeDisplayName;
    }

    public int getHintsRemaining() {
        return hintsRemaining;
    }

    public void setHintsRemaining(int hintsRemaining) {
        this.hintsRemaining = hintsRemaining;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public void setHintsUsed(int hintsUsed) {
        this.hintsUsed = hintsUsed;
    }

    public boolean isRetryRound() {
        return isRetryRound;
    }

    public void setRetryRound(boolean retryRound) {
        isRetryRound = retryRound;
    }

    public static class ItemDto {
        private int index;
        private String content;
        private String type;
        private boolean isFake;

        public ItemDto() {
        }

        public ItemDto(int index, String content, String type) {
            this.index = index;
            this.content = content;
            this.type = type;
            this.isFake = false;
        }

        public ItemDto(int index, String content, String type, boolean isFake) {
            this.index = index;
            this.content = content;
            this.type = type;
            this.isFake = isFake;
        }

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public boolean isFake() {
            return isFake;
        }

        public void setFake(boolean fake) {
            isFake = fake;
        }
    }

    public static class DifficultyInfo {
        private int level;
        private int maxLevel;
        private double progress;
        private Map<String, Object> params;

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

        public Map<String, Object> getParams() {
            return params;
        }

        public void setParams(Map<String, Object> params) {
            this.params = params;
        }
    }

    public static class ComboInfo {
        private int current;
        private int max;
        private int threshold;
        private double multiplier;
        private boolean isActive;

        public ComboInfo() {
        }

        public int getCurrent() {
            return current;
        }

        public void setCurrent(int current) {
            this.current = current;
        }

        public int getMax() {
            return max;
        }

        public void setMax(int max) {
            this.max = max;
        }

        public int getThreshold() {
            return threshold;
        }

        public void setThreshold(int threshold) {
            this.threshold = threshold;
        }

        public double getMultiplier() {
            return multiplier;
        }

        public void setMultiplier(double multiplier) {
            this.multiplier = multiplier;
        }

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }
    }

    public static class RetroChallengeInfo {
        private int referenceRound;
        private List<String> referenceItems;
        private int originalTotalItems;

        public RetroChallengeInfo() {
        }

        public int getReferenceRound() {
            return referenceRound;
        }

        public void setReferenceRound(int referenceRound) {
            this.referenceRound = referenceRound;
        }

        public List<String> getReferenceItems() {
            return referenceItems;
        }

        public void setReferenceItems(List<String> referenceItems) {
            this.referenceItems = referenceItems;
        }

        public int getOriginalTotalItems() {
            return originalTotalItems;
        }

        public void setOriginalTotalItems(int originalTotalItems) {
            this.originalTotalItems = originalTotalItems;
        }
    }
}
