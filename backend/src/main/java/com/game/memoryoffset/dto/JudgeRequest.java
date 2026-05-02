package com.game.memoryoffset.dto;

import java.util.List;

public class JudgeRequest {
    private String sessionCode;
    private List<ItemJudge> answers;

    public JudgeRequest() {
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }

    public List<ItemJudge> getAnswers() {
        return answers;
    }

    public void setAnswers(List<ItemJudge> answers) {
        this.answers = answers;
    }

    public static class ItemJudge {
        private int index;
        private Boolean userAnswer;

        public ItemJudge() {
        }

        public int getIndex() {
            return index;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public Boolean getUserAnswer() {
            return userAnswer;
        }

        public void setUserAnswer(Boolean userAnswer) {
            this.userAnswer = userAnswer;
        }
    }
}
