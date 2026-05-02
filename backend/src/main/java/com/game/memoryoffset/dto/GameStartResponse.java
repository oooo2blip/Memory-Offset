package com.game.memoryoffset.dto;

import java.util.List;

public class GameStartResponse {
    private String sessionCode;
    private List<ItemDto> items;
    private int totalItems;
    private int memoryTimeSeconds;

    public GameStartResponse() {
    }

    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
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

    public static class ItemDto {
        private int index;
        private String content;
        private String type;

        public ItemDto() {
        }

        public ItemDto(int index, String content, String type) {
            this.index = index;
            this.content = content;
            this.type = type;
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
    }
}
