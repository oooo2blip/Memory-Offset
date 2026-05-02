<template>
  <div class="result-phase fade-in">
    <div class="score-section text-center mb-8">
      <h2 class="mb-4">游戏结束</h2>
      <div class="score-display" :class="scoreClass">
        <div class="score-value">{{ result.score }}</div>
        <div class="score-label">分</div>
      </div>
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-value">{{ result.correctCount }}</div>
          <div class="stat-label">正确</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ result.wrongCount }}</div>
          <div class="stat-label">错误</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ result.modifiedCount }}</div>
          <div class="stat-label">被修改项</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ result.totalItems }}</div>
          <div class="stat-label">总项数</div>
        </div>
      </div>
      <div class="player-name mt-4">
        玩家: {{ result.playerName }}
      </div>
    </div>

    <div class="detail-section">
      <h3 class="section-title text-center mb-4">详细对比</h3>
      <div class="items-list">
        <div
          v-for="item in result.items"
          :key="item.index"
          class="item-result card"
          :class="item.isCorrect ? 'result-correct' : 'result-wrong'"
        >
          <div class="result-header">
            <div class="result-left">
              <span class="item-number">#{{ item.index + 1 }}</span>
              <span class="result-badge" :class="item.isCorrect ? 'badge-correct' : 'badge-wrong'">
                {{ item.isCorrect ? '正确' : '错误' }}
              </span>
            </div>
            <div class="result-right">
              <span class="modify-status" :class="item.isModified ? 'modified' : 'unchanged'">
                {{ item.isModified ? '实际：变了' : '实际：没变' }}
              </span>
              <span class="user-answer">
                你判断：{{ item.userAnswer === true ? '变了' : '没变' }}
              </span>
            </div>
          </div>

          <div class="content-compare">
            <div v-if="item.isModified" class="compare-row">
              <div class="compare-col">
                <div class="compare-label">原始内容</div>
                <div class="compare-content highlight-original">{{ item.originalContent }}</div>
              </div>
              <div class="compare-arrow">→</div>
              <div class="compare-col">
                <div class="compare-label">修改后</div>
                <div class="compare-content highlight-modified">{{ item.modifiedContent }}</div>
              </div>
            </div>
            <div v-else class="compare-row">
              <div class="compare-col full">
                <div class="compare-label">内容</div>
                <div class="compare-content">{{ item.originalContent }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="leaderboard-section" v-if="leaderboard.length > 0">
      <h3 class="section-title text-center mb-4">排行榜</h3>
      <div class="leaderboard-list">
        <div
          v-for="(item, index) in leaderboard"
          :key="index"
          class="leaderboard-item card"
          :class="{ 'current-player': item.sessionCode === result.sessionCode }"
        >
          <div class="rank" :class="'rank-' + (index + 1)">
            {{ index + 1 }}
          </div>
          <div class="player-info">
            <div class="player-name">{{ item.playerName }}</div>
            <div class="player-stats">
              正确 {{ item.correctCount }}/{{ item.totalItems }}
            </div>
          </div>
          <div class="score">{{ item.score }}分</div>
        </div>
      </div>
    </div>

    <div class="action-section text-center mt-8">
      <button class="btn btn-primary btn-lg" @click="playAgain">
        再玩一次
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '../stores/game'

const gameStore = useGameStore()

const result = computed(() => gameStore.result)
const leaderboard = computed(() => gameStore.leaderboard)

const scoreClass = computed(() => {
  const score = result.value?.score || 0
  if (score >= 80) return 'score-excellent'
  if (score >= 60) return 'score-good'
  if (score >= 40) return 'score-average'
  return 'score-low'
})

function playAgain() {
  gameStore.resetGame()
}
</script>

<style scoped>
.result-phase {
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
  padding-bottom: 40px;
}

.score-display {
  display: inline-flex;
  align-items: baseline;
  padding: 20px 40px;
  border-radius: 20px;
  margin-bottom: 24px;
}

.score-value {
  font-size: 5rem;
  font-weight: 700;
}

.score-label {
  font-size: 1.5rem;
  margin-left: 8px;
}

.score-excellent {
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(16, 185, 129, 0.2));
  color: var(--success-color);
}

.score-good {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.2), rgba(217, 119, 6, 0.2));
  color: var(--warning-color);
}

.score-average {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(79, 70, 229, 0.2));
  color: #818cf8;
}

.score-low {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.2), rgba(220, 38, 38, 0.2));
  color: var(--error-color);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  max-width: 500px;
  margin: 0 auto;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: var(--card-bg);
  border-radius: var(--radius);
  border: 1px solid var(--card-border);
}

.stat-value {
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.player-name {
  font-size: 16px;
  color: var(--text-secondary);
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
}

.detail-section,
.leaderboard-section {
  margin-top: 40px;
}

.items-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item-result {
  transition: all 0.3s ease;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.result-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.result-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.item-number {
  font-weight: 700;
  color: var(--text-secondary);
  font-size: 14px;
}

.result-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.badge-correct {
  background: rgba(34, 197, 94, 0.2);
  color: var(--success-color);
}

.badge-wrong {
  background: rgba(239, 68, 68, 0.2);
  color: var(--error-color);
}

.modify-status,
.user-answer {
  font-size: 13px;
  color: var(--text-secondary);
}

.modify-status.modified {
  color: var(--error-color);
}

.modify-status.unchanged {
  color: var(--success-color);
}

.content-compare {
  margin-top: 12px;
}

.compare-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.compare-col {
  flex: 1;
  padding: 12px;
  background: var(--bg-color);
  border-radius: 8px;
}

.compare-col.full {
  flex: 1;
}

.compare-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.compare-content {
  font-size: 15px;
  line-height: 1.5;
}

.compare-arrow {
  font-size: 24px;
  color: var(--text-secondary);
}

.leaderboard-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.leaderboard-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  transition: all 0.3s ease;
}

.leaderboard-item.current-player {
  border-color: var(--primary-color);
  background: rgba(99, 102, 241, 0.1);
}

.rank {
  width: 36px;
  height: 36px;
  background: var(--card-border);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
}

.rank-1 {
  background: linear-gradient(135deg, #ffd700, #ffaa00);
  color: #1a1a2e;
}

.rank-2 {
  background: linear-gradient(135deg, #c0c0c0, #a0a0a0);
  color: #1a1a2e;
}

.rank-3 {
  background: linear-gradient(135deg, #cd7f32, #b87333);
  color: white;
}

.player-info {
  flex: 1;
}

.player-name {
  font-weight: 600;
  font-size: 16px;
}

.player-stats {
  font-size: 13px;
  color: var(--text-secondary);
}

.score {
  font-weight: 700;
  font-size: 18px;
  color: var(--warning-color);
}

.action-section {
  margin-top: 40px;
}
</style>
