package com.game.memoryoffset.service;

import org.springframework.stereotype.Service;

@Service
public class ComboScorerService {

    private static final int COMBO_THRESHOLD = 3;
    private static final double COMBO_MULTIPLIER = 1.5;
    private static final int BASE_SCORE_PER_CORRECT = 10;

    public static class ComboResult {
        private final int newCombo;
        private final int maxCombo;
        private final int baseScore;
        private final int comboBonus;
        private final int totalScore;
        private final boolean comboActivated;
        private final boolean comboBroken;

        public ComboResult(int newCombo, int maxCombo, int baseScore, 
                           int comboBonus, int totalScore, 
                           boolean comboActivated, boolean comboBroken) {
            this.newCombo = newCombo;
            this.maxCombo = maxCombo;
            this.baseScore = baseScore;
            this.comboBonus = comboBonus;
            this.totalScore = totalScore;
            this.comboActivated = comboActivated;
            this.comboBroken = comboBroken;
        }

        public int getNewCombo() {
            return newCombo;
        }

        public int getMaxCombo() {
            return maxCombo;
        }

        public int getBaseScore() {
            return baseScore;
        }

        public int getComboBonus() {
            return comboBonus;
        }

        public int getTotalScore() {
            return totalScore;
        }

        public boolean isComboActivated() {
            return comboActivated;
        }

        public boolean isComboBroken() {
            return comboBroken;
        }
    }

    public ComboResult processAnswer(boolean isCorrect, int currentCombo, int currentMaxCombo, 
                                      int accumulatedBaseScore, int accumulatedComboBonus) {
        int newCombo = currentCombo;
        int newMaxCombo = currentMaxCombo;
        int baseScore = accumulatedBaseScore;
        int comboBonus = accumulatedComboBonus;
        boolean comboActivated = false;
        boolean comboBroken = false;

        if (isCorrect) {
            newCombo = currentCombo + 1;
            newMaxCombo = Math.max(newCombo, currentMaxCombo);
            
            int itemBaseScore = BASE_SCORE_PER_CORRECT;
            baseScore += itemBaseScore;
            
            if (newCombo >= COMBO_THRESHOLD) {
                int bonus = (int) Math.round(itemBaseScore * (COMBO_MULTIPLIER - 1.0));
                comboBonus += bonus;
                comboActivated = true;
            }
        } else {
            if (currentCombo > 0) {
                comboBroken = true;
            }
            newCombo = 0;
        }

        int totalScore = baseScore + comboBonus;

        return new ComboResult(newCombo, newMaxCombo, baseScore, comboBonus, totalScore, 
                               comboActivated, comboBroken);
    }

    public ComboResult calculateFinalScore(int correctCount, int totalItems, int maxCombo) {
        int baseScore = correctCount * BASE_SCORE_PER_CORRECT;
        
        int comboBonus = 0;
        if (maxCombo >= COMBO_THRESHOLD) {
            int comboRounds = maxCombo - COMBO_THRESHOLD + 1;
            comboBonus = (int) Math.round(BASE_SCORE_PER_CORRECT * comboRounds * (COMBO_MULTIPLIER - 1.0));
        }
        
        double accuracy = totalItems > 0 ? (double) correctCount / totalItems : 0.0;
        int accuracyBonus = (int) (accuracy * 50);
        
        int totalScore = baseScore + comboBonus + accuracyBonus;
        
        return new ComboResult(0, maxCombo, baseScore, comboBonus, totalScore, false, false);
    }

    public static int getComboThreshold() {
        return COMBO_THRESHOLD;
    }

    public static double getComboMultiplier() {
        return COMBO_MULTIPLIER;
    }

    public static int getBaseScorePerCorrect() {
        return BASE_SCORE_PER_CORRECT;
    }

    public static class ScoreBreakdown {
        private final int baseScore;
        private final int comboBonus;
        private final int accuracyBonus;
        private final int totalScore;
        private final int maxCombo;
        private final double accuracy;

        public ScoreBreakdown(int baseScore, int comboBonus, int accuracyBonus, 
                              int totalScore, int maxCombo, double accuracy) {
            this.baseScore = baseScore;
            this.comboBonus = comboBonus;
            this.accuracyBonus = accuracyBonus;
            this.totalScore = totalScore;
            this.maxCombo = maxCombo;
            this.accuracy = accuracy;
        }

        public int getBaseScore() {
            return baseScore;
        }

        public int getComboBonus() {
            return comboBonus;
        }

        public int getAccuracyBonus() {
            return accuracyBonus;
        }

        public int getTotalScore() {
            return totalScore;
        }

        public int getMaxCombo() {
            return maxCombo;
        }

        public double getAccuracy() {
            return accuracy;
        }
    }
}
