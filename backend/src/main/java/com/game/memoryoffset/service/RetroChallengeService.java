package com.game.memoryoffset.service;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RetroChallengeService {

    private static final int RETRO_INTERVAL_ROUNDS = 3;
    private static final int MIN_RETRO_ROUND = 1;
    private static final Random RANDOM = new Random();

    public static class RetroChallengeData {
        private final int referenceRound;
        private final List<String> referenceItems;
        private final boolean wasModified;
        private final int originalModifiedCount;
        private final int originalTotalItems;

        public RetroChallengeData(int referenceRound, List<String> referenceItems, 
                                   boolean wasModified, int originalModifiedCount, 
                                   int originalTotalItems) {
            this.referenceRound = referenceRound;
            this.referenceItems = referenceItems;
            this.wasModified = wasModified;
            this.originalModifiedCount = originalModifiedCount;
            this.originalTotalItems = originalTotalItems;
        }

        public int getReferenceRound() {
            return referenceRound;
        }

        public List<String> getReferenceItems() {
            return referenceItems;
        }

        public boolean isWasModified() {
            return wasModified;
        }

        public int getOriginalModifiedCount() {
            return originalModifiedCount;
        }

        public int getOriginalTotalItems() {
            return originalTotalItems;
        }
    }

    public static class RoundHistory {
        private final int roundNumber;
        private final List<GameItem> items;
        private final int modifiedCount;
        private final int totalItems;
        private final boolean hadModifications;

        public RoundHistory(int roundNumber, List<GameItem> items, int modifiedCount, int totalItems) {
            this.roundNumber = roundNumber;
            this.items = new ArrayList<>(items);
            this.modifiedCount = modifiedCount;
            this.totalItems = totalItems;
            this.hadModifications = modifiedCount > 0;
        }

        public int getRoundNumber() {
            return roundNumber;
        }

        public List<GameItem> getItems() {
            return items;
        }

        public int getModifiedCount() {
            return modifiedCount;
        }

        public int getTotalItems() {
            return totalItems;
        }

        public boolean isHadModifications() {
            return hadModifications;
        }
    }

    public boolean shouldTriggerRetroChallenge(int currentRound) {
        return currentRound > MIN_RETRO_ROUND && currentRound % RETRO_INTERVAL_ROUNDS == 0;
    }

    public RetroChallengeData generateRetroChallenge(int currentRound, List<RoundHistory> roundHistories) {
        if (roundHistories == null || roundHistories.isEmpty()) {
            return null;
        }

        int maxAvailableRound = Math.min(currentRound - 1, roundHistories.size());
        if (maxAvailableRound < MIN_RETRO_ROUND) {
            return null;
        }

        int startRound = Math.max(MIN_RETRO_ROUND, maxAvailableRound - 3);
        int referenceRound = startRound + RANDOM.nextInt(maxAvailableRound - startRound + 1);

        RoundHistory targetHistory = null;
        for (RoundHistory history : roundHistories) {
            if (history.getRoundNumber() == referenceRound) {
                targetHistory = history;
                break;
            }
        }

        if (targetHistory == null) {
            targetHistory = roundHistories.get(RANDOM.nextInt(roundHistories.size()));
        }

        List<String> displayItems = prepareDisplayItems(targetHistory);
        boolean wasModified = targetHistory.isHadModifications();

        return new RetroChallengeData(
            targetHistory.getRoundNumber(),
            displayItems,
            wasModified,
            targetHistory.getModifiedCount(),
            targetHistory.getTotalItems()
        );
    }

    private List<String> prepareDisplayItems(RoundHistory history) {
        List<GameItem> items = history.getItems();
        List<String> displayItems = new ArrayList<>();

        for (GameItem item : items) {
            if (item.getIsFake() == null || !item.getIsFake()) {
                String content = item.getOriginalContent();
                displayItems.add(content);
            }
        }

        if (displayItems.size() > 5) {
            Collections.shuffle(displayItems);
            displayItems = displayItems.subList(0, 3 + RANDOM.nextInt(3));
        }

        return displayItems;
    }

    public boolean evaluateRetroAnswer(RetroChallengeData data, Boolean userAnswer) {
        if (userAnswer == null) {
            return false;
        }
        return Objects.equals(data.isWasModified(), userAnswer);
    }

    public static int getRetroIntervalRounds() {
        return RETRO_INTERVAL_ROUNDS;
    }

    public static int getMinRetroRound() {
        return MIN_RETRO_ROUND;
    }
}
