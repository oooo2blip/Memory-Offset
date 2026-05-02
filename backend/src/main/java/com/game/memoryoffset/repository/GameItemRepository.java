package com.game.memoryoffset.repository;

import com.game.memoryoffset.entity.GameItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameItemRepository extends JpaRepository<GameItem, Long> {
    List<GameItem> findByGameSessionIdOrderByItemIndex(Long sessionId);
}
