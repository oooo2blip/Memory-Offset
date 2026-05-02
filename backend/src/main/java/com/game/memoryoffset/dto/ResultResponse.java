package com.game.memoryoffset.dto;

import java.util.List;

public class ResultResponse {
    private String sessionCode;
    private String playerName;
    private int totalItems;
    private int correctCount;
    private int wrongCount;
    private int modifiedCount;
    private int score;
    private List<ItemResult> items;

    public ResultResponse() {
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

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(int wrongCount) {
        this.wrongCount = wrongCount;
    }

    public int getModifiedCount() {
        return modifiedCount;
    }

    public void setModifiedCount(int modifiedCount) {
        this.modifiedCount = modifiedCount;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<ItemResult> getItems() {
        return items;
    }

    public void setItems(List<ItemResult> items) {
        this.items = items;
    }

    public static class ItemResult {
        private int index;
        private String originalContent;
        private String modifiedContent;
        private Boolean isModified;
        private Boolean userAnswer;
        private Boolean isCorrect;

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

        public Boolean getIsModified() {
            return isModified;
        }

        public void setIsModified(Boolean isModified) {
            this.isModified = isModified;
        }

        public Boolean getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(Boolean userAnswer) {
            this.userAnswer = userAnswer;
        }

        public Boolean getIsCorrect() {
            return isCorrect;
        }

        public void setIsCorrect(Boolean isCorrect) {
            this.isCorrect = isCorrect;
        }
    }
}
