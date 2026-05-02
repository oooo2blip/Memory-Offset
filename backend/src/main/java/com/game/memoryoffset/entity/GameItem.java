package com.game.memoryoffset.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "game_items")
public class GameItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_session_id")
    private GameSession gameSession;

    @Column(name = "item_index", nullable = false)
    private Integer itemIndex;

    @Column(name = "original_content", columnDefinition = "TEXT", nullable = false)
    private String originalContent;

    @Column(name = "modified_content", columnDefinition = "TEXT")
    private String modifiedContent;

    @Column(name = "item_type", length = 50)
    private String itemType;

    @Column(name = "is_modified")
    private Boolean isModified = false;

    @Column(name = "modify_type", length = 50)
    private String modifyType;

    @Column(name = "is_fake")
    private Boolean isFake = false;

    @Column(name = "user_answer")
    private Boolean userAnswer;

    @Column(name = "user_fake_answer")
    private Boolean userFakeAnswer;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "is_fake_correct")
    private Boolean isFakeCorrect;

    public GameItem() {
    }

    public GameItem(Integer itemIndex, String originalContent, String itemType) {
        this.itemIndex = itemIndex;
        this.originalContent = originalContent;
        this.modifiedContent = originalContent;
        this.itemType = itemType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GameSession getGameSession() {
        return gameSession;
    }

    public void setGameSession(GameSession gameSession) {
        this.gameSession = gameSession;
    }

    public Integer getItemIndex() {
        return itemIndex;
    }

    public void setItemIndex(Integer itemIndex) {
        this.itemIndex = itemIndex;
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

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public Boolean getIsModified() {
        return isModified;
    }

    public void setIsModified(Boolean isModified) {
        this.isModified = isModified;
    }

    public String getModifyType() {
        return modifyType;
    }

    public void setModifyType(String modifyType) {
        this.modifyType = modifyType;
    }

    public Boolean getIsFake() {
        return isFake;
    }

    public void setIsFake(Boolean isFake) {
        this.isFake = isFake;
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

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public Boolean getIsFakeCorrect() {
        return isFakeCorrect;
    }

    public void setIsFakeCorrect(Boolean isFakeCorrect) {
        this.isFakeCorrect = isFakeCorrect;
    }
}
