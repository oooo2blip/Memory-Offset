<template>
  <div class="round-result-phase fade-in">
    <div class="game-header text-center mb-6">
      <div class="round-info">
        <span class="round-text">第 {{ roundNumber }} / {{ maxRounds }} 轮</span>
      </div>
      
      <div class="total-score-display">
        <span class="score-label">总分</span>
        <span class="score-value">{{ totalScore }}</span>
      </div>
    </div>

    <div class="combo-alert" v-if="result.comboActivated || result.comboBroken">
      <div v-if="result.comboActivated" class="combo-badge success">
        <span class="combo-icon">🔥</span>
        <span class="combo-text">COMBO 激活！×{{ combo.multiplier }} 加成中</span>
      </div>
      <div v-else-if="result.comboBroken" class="combo-badge broken">
        <span class="combo-icon">💔</span>
        <span class="combo-text">COMBO 中断！连击重置</span>
      </div>
    </div>

    <div class="current-combo-section" v-if="combo.current > 0">
      <div class="combo-display-large" :class="{ 'combo-active': combo.isActive }">
        <span class="combo-label-large">当前连击</span>
        <span class="combo-count-large">{{ combo.current }}</span>
        <span class="combo-max">最高: {{ combo.max }}</span>
      </div>
      <div class="combo-multiplier-info" v-if="combo.isActive">
        已激活 ×{{ combo.multiplier }} 分数加成
      </div>
    </div>

    <div v-if="!isRetroChallenge" class="score-section text-center mb-8">
      <h2 class="mb-4">本轮结果</h2>
      
      <div class="star-rating-section" v-if="useNewGameMode && starRating > 0">
        <div class="star-display">
          <span 
            v-for="i in 3" 
            :key="i" 
            class="star-icon"
            :class="{ 'star-filled': i <= starRating }"
          >
            ★
          </span>
        </div>
        <div class="star-label">{{ getStarLabel(starRating) }}</div>
        <div class="accuracy-info">
          <span class="accuracy-score">准确率: {{ roundAccuracy }}%</span>
          <span v-if="hintsUsed > 0" class="hints-penalty-info">
            使用提示: {{ hintsUsed }}次 (-{{ hintsPenalty }}分)
          </span>
        </div>
      </div>
      
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-value">{{ result.realCorrectCount || 0 }}</div>
          <div class="stat-label">真实内容正确</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ result.realWrongCount || 0 }}</div>
          <div class="stat-label">真实内容错误</div>
        </div>
        <div class="stat-item" v-if="fakeItemsCount > 0">
          <div class="stat-value">{{ result.fakeCorrectCount || 0 }}</div>
          <div class="stat-label">干扰项正确</div>
        </div>
        <div class="stat-item" v-if="fakeItemsCount > 0">
          <div class="stat-value">{{ result.fakeWrongCount || 0 }}</div>
          <div class="stat-label">干扰项错误</div>
        </div>
      </div>

      <div class="score-breakdown mt-6">
        <div class="breakdown-item">
          <span class="breakdown-label">基础分</span>
          <span class="breakdown-value">{{ result.baseScore || 0 }}</span>
        </div>
        <div class="breakdown-item" v-if="result.comboBonusScore > 0">
          <span class="breakdown-label highlight">连击加成</span>
          <span class="breakdown-value highlight">+{{ result.comboBonusScore || 0 }}</span>
        </div>
        <div class="breakdown-divider"></div>
        <div class="breakdown-item total">
          <span class="breakdown-label">本轮得分</span>
          <span class="breakdown-value">{{ result.roundScore || 0 }}</span>
        </div>
      </div>
    </div>

    <div v-else class="retro-result-section text-center mb-8">
      <h2 class="mb-4">回溯挑战结果</h2>
      
      <div class="retro-result-badge" :class="result.retroResult?.isCorrect ? 'correct' : 'wrong'">
        <span class="retro-icon">{{ result.retroResult?.isCorrect ? '✓' : '✗' }}</span>
        <span class="retro-text">
          {{ result.retroResult?.isCorrect ? '判断正确！' : '判断错误' }}
        </span>
      </div>

      <div class="retro-details mt-6">
        <div class="detail-row">
          <span class="detail-label">引用轮次</span>
          <span class="detail-value">第 {{ result.retroResult?.referenceRound }} 轮</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">实际状态</span>
          <span class="detail-value" :class="result.retroResult?.wasModified ? 'modified' : 'unchanged'">
            {{ result.retroResult?.wasModified ? '被修改过' : '没有修改' }}
          </span>
        </div>
        <div class="detail-row">
          <span class="detail-label">你的判断</span>
          <span class="detail-value" :class="result.retroResult?.userAnswer ? 'modified' : 'unchanged'">
            {{ result.retroResult?.userAnswer ? '认为被修改' : '认为没有修改' }}
          </span>
        </div>
      </div>
    </div>

    <div class="detail-section" v-if="result.items && result.items.length > 0">
      <h3 class="section-title text-center mb-4">详细对比</h3>
      <div class="items-list">
        <div
          v-for="item in result.items"
          :key="item.index"
          class="item-result card"
          :class="getItemResultClass(item)"
        >
          <div class="result-header">
            <div class="result-left">
              <span class="item-number">#{{ item.index + 1 }}</span>
              <span class="item-type-badge" v-if="item.isFake" class="badge-fake">
                干扰项
              </span>
              <span class="result-badge" :class="item.isCorrect || item.isFakeCorrect ? 'badge-correct' : 'badge-wrong'">
                {{ getItemCorrectStatus(item) ? '正确' : '错误' }}
              </span>
            </div>
            <div class="result-right">
              <template v-if="!item.isFake">
                <span class="modify-status" :class="item.isModified ? 'modified' : 'unchanged'">
                  实际：{{ item.isModified ? '变了' : '没变' }}
                </span>
                <span class="user-answer">
                  你判断：{{ item.userAnswer === true ? '变了' : '没变' }}
                </span>
              </template>
              <template v-else>
                <span class="modify-status fake-status">
                  实际：不存在（假的）
                </span>
                <span class="user-answer">
                  你判断：{{ item.userFakeAnswer === true ? '不存在' : '存在过' }}
                </span>
              </template>
            </div>
          </div>

          <div class="content-compare">
            <div v-if="item.isModified && !item.isFake" class="compare-row">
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
            <div v-else-if="item.isFake" class="compare-row fake-row">
              <div class="compare-col full">
                <div class="compare-label">干扰项内容</div>
                <div class="compare-content fake-content">{{ item.originalContent }}</div>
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

    <div class="next-round-preview" v-if="!isGameComplete && result.nextRound">
      <div class="next-round-card card">
        <div class="next-round-header">
          <span class="next-round-label">下一轮</span>
          <span class="next-round-number">第 {{ result.nextRound.nextRoundNumber }} 轮</span>
        </div>
        <div class="next-round-info" v-if="result.nextRound.willBeRetroChallenge">
          <span class="retro-warning">⚠ 下一轮将是回溯挑战！</span>
        </div>
      </div>
    </div>

    <div class="game-complete-section" v-if="isGameComplete">
      <h3 class="section-title text-center mb-4">游戏完成！</h3>
      
      <div class="final-score-display">
        <div class="final-score-badge">
          <span class="final-label">最终得分</span>
          <span class="final-value">{{ totalScore }}</span>
        </div>
        <div class="final-stats">
          <div class="stat-item">
            <div class="stat-value">{{ combo.max }}</div>
            <div class="stat-label">最高连击</div>
          </div>
        </div>
      </div>
    </div>

    <div class="leaderboard-section" v-if="isGameComplete && leaderboard.length > 0">
      <h3 class="section-title text-center mb-4">排行榜</h3>
      <div class="leaderboard-list">
        <div v-for="(item, index) in leaderboard" :key="index" class="leaderboard-item card"
             :class="{ 'current-player': item.sessionCode === sessionCode }">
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
      <div class="action-buttons-container" v-if="!isGameComplete">
        <button class="btn btn-secondary btn-lg" @click="retryCurrentRound">
          <span class="btn-icon">🔄</span>
          <span class="btn-text">重开关卡</span>
        </button>
        <button class="btn btn-primary btn-lg" @click="continueGame">
          <span class="btn-icon">▶</span>
          <span class="btn-text">继续下一轮</span>
        </button>
      </div>
      <button v-else class="btn btn-primary btn-lg" @click="playAgain">
        再玩一次
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '../stores/game'

const gameStore = useGameStore()

const sessionCode = computed(() => gameStore.sessionCode)
const roundNumber = computed(() => gameStore.roundNumber)
const maxRounds = computed(() => gameStore.maxRounds)
const totalScore = computed(() => gameStore.totalScore)
const combo = computed(() => gameStore.combo)
const isRetroChallenge = computed(() => gameStore.isRetroChallenge)
const isGameComplete = computed(() => gameStore.isGameComplete)
const fakeItemsCount = computed(() => gameStore.fakeItemsCount)
const leaderboard = computed(() => gameStore.leaderboard)
const result = computed(() => gameStore.result)
const useNewGameMode = computed(() => gameStore.useNewGameMode)
const starRating = computed(() => gameStore.starRating)
const hintsUsed = computed(() => gameStore.hintsUsed)
const hintsPenalty = computed(() => gameStore.hintsPenalty)
const roundAccuracy = computed(() => gameStore.roundAccuracy)

function getItemResultClass(item) {
  if (item.isFake) {
    return item.isFakeCorrect ? 'result-correct' : 'result-wrong'
  }
  return item.isCorrect ? 'result-correct' : 'result-wrong'
}

function getItemCorrectStatus(item) {
  if (item.isFake) {
    return item.isFakeCorrect
  }
  return item.isCorrect
}

function continueGame() {
  gameStore.startNextRound()
}

function playAgain() {
  gameStore.resetGame()
}

function getStarLabel(rating) {
  const labels = {
    1: '继续加油！',
    2: '表现不错！',
    3: '完美！'
  }
  return labels[rating] || ''
}

function retryCurrentRound() {
  gameStore.retryCurrentRound()
}
</script>

<style scoped>
.round-result-phase {
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
  padding-bottom: 40px;
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: var(--radius);
  margin-bottom: 20px;
}

.round-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.round-text {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.total-score-display {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(79, 70, 229, 0.2));
  border-radius: 20px;
}

.score-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.score-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--primary-color);
}

.combo-alert {
  margin-bottom: 20px;
}

.combo-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 16px;
  border-radius: var(--radius);
  animation: slideDown 0.5s ease-out;
}

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}

.combo-badge.success {
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(16, 185, 129, 0.2));
  border: 1px solid var(--success-color);
}

.combo-badge.broken {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.2), rgba(220, 38, 38, 0.2));
  border: 1px solid var(--error-color);
}

.combo-icon {
  font-size: 1.5rem;
}

.combo-text {
  font-weight: 600;
  font-size: 1.1rem;
}

.current-combo-section {
  text-align: center;
  margin-bottom: 24px;
}

.combo-display-large {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 32px;
  background: var(--card-bg);
  border: 2px solid var(--card-border);
  border-radius: var(--radius);
}

.combo-display-large.combo-active {
  border-color: var(--warning-color);
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(249, 115, 22, 0.1));
  animation: comboPulse 1s ease-in-out infinite;
}

@keyframes comboPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.02); }
}

.combo-label-large {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.combo-count-large {
  font-size: 3rem;
  font-weight: 700;
  color: var(--warning-color);
}

.combo-max {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.combo-multiplier-info {
  margin-top: 12px;
  padding: 8px 16px;
  background: rgba(34, 197, 94, 0.2);
  border-radius: 20px;
  color: var(--success-color);
  font-weight: 600;
  display: inline-block;
}

.score-section {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: var(--radius);
  padding: 24px;
  margin-bottom: 24px;
}

.star-rating-section {
  margin-bottom: 24px;
  padding: 16px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.05), rgba(251, 191, 36, 0.05));
  border-radius: var(--radius);
  border: 1px solid rgba(251, 191, 36, 0.3);
}

.star-display {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-bottom: 8px;
}

.star-icon {
  font-size: 3rem;
  color: var(--card-border);
  transition: all 0.3s ease;
}

.star-icon.star-filled {
  color: #fbbf24;
  text-shadow: 0 0 20px rgba(251, 191, 36, 0.6);
  animation: starPop 0.5s ease-out;
}

@keyframes starPop {
  0% { transform: scale(0.5); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.star-label {
  font-size: 1.2rem;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 8px;
}

.accuracy-info {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

.accuracy-score {
  font-size: 14px;
  color: var(--text-secondary);
}

.hints-penalty-info {
  font-size: 14px;
  color: var(--warning-color);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  max-width: 500px;
  margin: 0 auto;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: var(--bg-color);
  border-radius: var(--radius);
  border: 1px solid var(--card-border);
}

.stat-value {
  font-size: 2rem;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.score-breakdown {
  max-width: 300px;
  margin: 0 auto;
  padding: 16px;
  background: var(--bg-color);
  border-radius: var(--radius);
  border: 1px solid var(--card-border);
}

.breakdown-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.breakdown-label {
  color: var(--text-secondary);
}

.breakdown-value {
  font-weight: 600;
  color: var(--text-primary);
}

.breakdown-label.highlight {
  color: var(--success-color);
}

.breakdown-value.highlight {
  color: var(--success-color);
}

.breakdown-divider {
  height: 1px;
  background: var(--card-border);
  margin: 8px 0;
}

.breakdown-item.total {
  padding-top: 8px;
}

.breakdown-item.total .breakdown-label {
  color: var(--text-primary);
  font-weight: 600;
}

.breakdown-item.total .breakdown-value {
  font-size: 1.2rem;
  color: var(--primary-color);
}

.retro-result-section {
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: var(--radius);
  padding: 24px;
  margin-bottom: 24px;
}

.retro-result-badge {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 16px 32px;
  border-radius: var(--radius);
}

.retro-result-badge.correct {
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.2), rgba(16, 185, 129, 0.2));
  border: 1px solid var(--success-color);
}

.retro-result-badge.wrong {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.2), rgba(220, 38, 38, 0.2));
  border: 1px solid var(--error-color);
}

.retro-result-badge .retro-icon {
  font-size: 2rem;
  font-weight: 700;
}

.retro-result-badge.correct .retro-icon {
  color: var(--success-color);
}

.retro-result-badge.wrong .retro-icon {
  color: var(--error-color);
}

.retro-result-badge .retro-text {
  font-weight: 600;
  font-size: 1.2rem;
}

.retro-details {
  max-width: 400px;
  margin: 0 auto;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid var(--card-border);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  color: var(--text-secondary);
}

.detail-value {
  font-weight: 600;
}

.detail-value.modified {
  color: var(--error-color);
}

.detail-value.unchanged {
  color: var(--success-color);
}

.section-title {
  font-size: 1.5rem;
  font-weight: 600;
}

.detail-section,
.leaderboard-section {
  margin-top: 32px;
}

.items-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item-result {
  transition: all 0.3s ease;
}

.result-correct {
  border-color: var(--success-color);
  background: rgba(34, 197, 94, 0.05);
}

.result-wrong {
  border-color: var(--error-color);
  background: rgba(239, 68, 68, 0.05);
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

.item-type-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.badge-fake {
  background: rgba(245, 158, 11, 0.2);
  color: #f59e0b;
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
.user-answer,
.fake-status {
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

.highlight-original {
  color: var(--text-secondary);
}

.highlight-modified {
  color: var(--error-color);
}

.fake-row .compare-col {
  background: rgba(245, 158, 11, 0.1);
  border: 1px dashed rgba(245, 158, 11, 0.3);
}

.fake-content {
  color: #f59e0b;
}

.next-round-preview {
  margin-top: 32px;
}

.next-round-card {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.1), rgba(79, 70, 229, 0.1));
  border: 1px solid var(--primary-color);
}

.next-round-header {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.next-round-label {
  color: var(--text-secondary);
  font-size: 14px;
}

.next-round-number {
  font-weight: 700;
  color: var(--primary-color);
  font-size: 1.2rem;
}

.next-round-info {
  margin-top: 8px;
}

.retro-warning {
  color: var(--warning-color);
  font-weight: 600;
  animation: warningPulse 2s ease-in-out infinite;
}

@keyframes warningPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.game-complete-section {
  margin-top: 32px;
}

.final-score-display {
  text-align: center;
  margin-bottom: 24px;
}

.final-score-badge {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 48px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(79, 70, 229, 0.2));
  border: 2px solid var(--primary-color);
  border-radius: var(--radius);
}

.final-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.final-value {
  font-size: 3.5rem;
  font-weight: 700;
  color: var(--primary-color);
}

.final-stats {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 16px;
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

.action-buttons-container {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

.action-buttons-container .btn-lg {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
