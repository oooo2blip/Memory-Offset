package com.game.memoryoffset.dto;

import java.util.List;

public class JudgeResponse {
    private String sessionCode;
    private int roundNumber;
    private List<ItemDto> items;
    private int totalItems;
    private int realItemsCount;
    private int fakeItemsCount;
    private ComboInfo combo;
    private DifficultyInfo difficulty;
    private boolean isRetroChallenge;
    private RetroJudgeInfo retroJudge;
    private int hintsRemaining;
    private int hintsUsed;
    private Integer hintModifiedIndex;
    private Integer hintUnchangedIndex;

    public JudgeResponse() {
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

    public ComboInfo getCombo() {
        return combo;
    }

    public void setCombo(ComboInfo combo) {
        this.combo = combo;
    }

    public DifficultyInfo getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyInfo difficulty) {
        this.difficulty = difficulty;
    }

    public boolean isRetroChallenge() {
        return isRetroChallenge;
    }

    public void setRetroChallenge(boolean retroChallenge) {
        isRetroChallenge = retroChallenge;
    }

    public RetroJudgeInfo getRetroJudge() {
        return retroJudge;
    }

    public void setRetroJudge(RetroJudgeInfo retroJudge) {
        this.retroJudge = retroJudge;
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

    public static class ItemDto {
        private int index;
        private String content;
        private String type;
        private String modifyType;
        private boolean fake;

        public ItemDto() {
        }

        public ItemDto(int index, String content, String type) {
            this.index = index;
            this.content = content;
            this.type = type;
        }

        public ItemDto(int index, String content, String type, String modifyType) {
            this.index = index;
            this.content = content;
            this.type = type;
            this.modifyType = modifyType;
        }

        public ItemDto(int index, String content, String type, String modifyType, boolean fake) {
            this.index = index;
            this.content = content;
            this.type = type;
            this.modifyType = modifyType;
            this.fake = fake;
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

        public String getModifyType() {
            return modifyType;
        }

        public void setModifyType(String modifyType) {
            this.modifyType = modifyType;
        }

        public boolean isFake() {
            return fake;
        }

        public void setFake(boolean fake) {
            this.fake = fake;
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

    public static class DifficultyInfo {
        private int level;
        private int maxLevel;
        private double progress;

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
    }

    public static class RetroJudgeInfo {
        private int referenceRound;
        private List<String> referenceItems;

        public RetroJudgeInfo() {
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
    }
}
