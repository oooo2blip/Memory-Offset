package com.game.memoryoffset.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DifficultyService {

    private static final int MAX_DIFFICULTY_LEVEL = 5;

    private static final int[] ITEM_COUNTS_BY_LEVEL = {5, 7, 10, 12, 15};
    
    private static final double[] MODIFY_PERCENTAGE_MIN_BY_LEVEL = {0.25, 0.30, 0.40, 0.50, 0.55};
    private static final double[] MODIFY_PERCENTAGE_MAX_BY_LEVEL = {0.40, 0.50, 0.60, 0.70, 0.75};
    
    private static final int[] MEMORY_TIME_BY_LEVEL = {5, 4, 3, 2, 2};
    
    private static final int[] FAKE_ITEMS_MIN_BY_LEVEL = {1, 1, 2, 2, 3};
    private static final int[] FAKE_ITEMS_MAX_BY_LEVEL = {2, 2, 3, 3, 4};
    
    private static final int DIFFICULTY_INCREASE_ROUNDS = 3;

    public DifficultyParams getDifficultyParams(int roundNumber, int currentDifficultyLevel) {
        int difficultyLevel = calculateDifficultyLevel(roundNumber, currentDifficultyLevel);
        
        DifficultyParams params = new DifficultyParams();
        params.setDifficultyLevel(difficultyLevel);
        params.setItemCount(getItemCount(difficultyLevel, roundNumber));
        params.setModifyPercentageMin(MODIFY_PERCENTAGE_MIN_BY_LEVEL[difficultyLevel - 1]);
        params.setModifyPercentageMax(MODIFY_PERCENTAGE_MAX_BY_LEVEL[difficultyLevel - 1]);
        params.setMemoryTimeSeconds(MEMORY_TIME_BY_LEVEL[difficultyLevel - 1]);
        params.setFakeItemsMin(FAKE_ITEMS_MIN_BY_LEVEL[difficultyLevel - 1]);
        params.setFakeItemsMax(FAKE_ITEMS_MAX_BY_LEVEL[difficultyLevel - 1]);
        params.setDifficultyProgress(calculateProgress(roundNumber));
        
        return params;
    }

    private int calculateDifficultyLevel(int roundNumber, int currentDifficultyLevel) {
        int calculatedLevel = Math.min(
                MAX_DIFFICULTY_LEVEL,
                1 + (roundNumber - 1) / DIFFICULTY_INCREASE_ROUNDS
        );
        return Math.max(currentDifficultyLevel, calculatedLevel);
    }

    private int getItemCount(int difficultyLevel, int roundNumber) {
        int baseCount = ITEM_COUNTS_BY_LEVEL[difficultyLevel - 1];
        int roundInLevel = ((roundNumber - 1) % DIFFICULTY_INCREASE_ROUNDS) + 1;
        int variation = (roundInLevel - 1) / 2;
        return Math.min(15, baseCount + variation);
    }

    private double calculateProgress(int roundNumber) {
        int levelRounds = ((roundNumber - 1) % DIFFICULTY_INCREASE_ROUNDS) + 1;
        return (double) levelRounds / DIFFICULTY_INCREASE_ROUNDS * 100;
    }

    public int getMaxDifficultyLevel() {
        return MAX_DIFFICULTY_LEVEL;
    }

    public static class DifficultyParams {
        private int difficultyLevel;
        private int itemCount;
        private double modifyPercentageMin;
        private double modifyPercentageMax;
        private int memoryTimeSeconds;
        private int fakeItemsMin;
        private int fakeItemsMax;
        private double difficultyProgress;

        public int getDifficultyLevel() {
            return difficultyLevel;
        }

        public void setDifficultyLevel(int difficultyLevel) {
            this.difficultyLevel = difficultyLevel;
        }

        public int getItemCount() {
            return itemCount;
        }

        public void setItemCount(int itemCount) {
            this.itemCount = itemCount;
        }

        public double getModifyPercentageMin() {
            return modifyPercentageMin;
        }

        public void setModifyPercentageMin(double modifyPercentageMin) {
            this.modifyPercentageMin = modifyPercentageMin;
        }

        public double getModifyPercentageMax() {
            return modifyPercentageMax;
        }

        public void setModifyPercentageMax(double modifyPercentageMax) {
            this.modifyPercentageMax = modifyPercentageMax;
        }

        public int getMemoryTimeSeconds() {
            return memoryTimeSeconds;
        }

        public void setMemoryTimeSeconds(int memoryTimeSeconds) {
            this.memoryTimeSeconds = memoryTimeSeconds;
        }

        public int getFakeItemsMin() {
            return fakeItemsMin;
        }

        public void setFakeItemsMin(int fakeItemsMin) {
            this.fakeItemsMin = fakeItemsMin;
        }

        public int getFakeItemsMax() {
            return fakeItemsMax;
        }

        public void setFakeItemsMax(int fakeItemsMax) {
            this.fakeItemsMax = fakeItemsMax;
        }

        public double getDifficultyProgress() {
            return difficultyProgress;
        }

        public void setDifficultyProgress(double difficultyProgress) {
            this.difficultyProgress = difficultyProgress;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("difficultyLevel", difficultyLevel);
            map.put("itemCount", itemCount);
            map.put("modifyPercentageMin", modifyPercentageMin);
            map.put("modifyPercentageMax", modifyPercentageMax);
            map.put("memoryTimeSeconds", memoryTimeSeconds);
            map.put("fakeItemsMin", fakeItemsMin);
            map.put("fakeItemsMax", fakeItemsMax);
            map.put("difficultyProgress", difficultyProgress);
            return map;
        }
    }
}
