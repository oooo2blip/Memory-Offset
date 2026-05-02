package com.game.memoryoffset.dto;

import java.util.List;

public class JudgeRequest {
    private String sessionCode;
    private List<ItemJudge> answers;
    private Boolean retroUserAnswer;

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

    public Boolean getRetroUserAnswer() {
        return retroUserAnswer;
    }

    public void setRetroUserAnswer(Boolean retroUserAnswer) {
        this.retroUserAnswer = retroUserAnswer;
    }

    public static class ItemJudge {
        private int index;
        private Boolean userAnswer;
        private Boolean userFakeAnswer;

        public ItemJudge() {
        }

        public ItemJudge(int index, Boolean userAnswer) {
            this.index = index;
            this.userAnswer = userAnswer;
            this.userFakeAnswer = null;
        }

        public ItemJudge(int index, Boolean userAnswer, Boolean userFakeAnswer) {
            this.index = index;
            this.userAnswer = userAnswer;
            this.userFakeAnswer = userFakeAnswer;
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

        public Boolean getUserFakeAnswer() {
            return userFakeAnswer;
        }

        public void setUserFakeAnswer(Boolean userFakeAnswer) {
            this.userFakeAnswer = userFakeAnswer;
        }
    }
}
