<template>
  <div class="judge-phase fade-in">
    <div class="game-header text-center mb-6">
      <div class="round-info" v-if="useNewGameMode">
        <span class="round-text">第 {{ roundNumber }} / {{ maxRounds }} 轮</span>
        <div class="theme-badge" v-if="themeDisplayName">
          <span class="theme-icon">{{ getThemeIcon(theme) }}</span>
          <span class="theme-name">{{ themeDisplayName }}</span>
        </div>
        <div class="retry-badge" v-if="isRetryRound">
          <span class="retry-icon">🔄</span>
          <span class="retry-text">重开关卡</span>
        </div>
        <div class="difficulty-badge" v-if="difficulty">
          <span class="difficulty-label">难度</span>
          <span class="difficulty-stars">
            <span v-for="i in difficulty.maxLevel" :key="i" 
                  :class="{ 'star-filled': i <= difficulty.level }">★</span>
          </span>
        </div>
      </div>
      
      <div class="combo-display" v-if="useNewGameMode">
        <div class="combo-badge" :class="{ 'combo-active': combo.isActive, 'combo-new': combo.justActivated, 'combo-broken': combo.justBroken }">
          <span class="combo-label">COMBO</span>
          <span class="combo-count">{{ combo.current }}</span>
          <span class="combo-multiplier" v-if="combo.isActive">×{{ combo.multiplier }}</span>
        </div>
      </div>
    </div>

    <div v-if="!isRetroChallenge">
      <div class="header-section text-center mb-8">
        <h2 class="mb-4">判断阶段</h2>
        <p class="subtitle mb-4">
          请判断每条内容：<br>
          <span class="instruction"><strong>真实内容</strong>：是否被<strong>修改</strong>过？</span><br>
          <span class="instruction fake-instruction"><strong>干扰项</strong>：是否<strong>存在过</strong>？</span>
        </p>
        
        <div class="hints-section" v-if="useNewGameMode">
          <div class="hints-info">
            <span class="hints-label">提示次数:</span>
            <span class="hints-count">
              <span v-for="i in 2" :key="i" 
                    :class="{ 'hint-used': i <= hintsUsed, 'hint-remaining': i > hintsUsed }">
                💡
              </span>
            </span>
            <span class="hints-penalty">(每次使用扣10分)</span>
          </div>
          <div class="hints-buttons" v-if="hintsRemaining > 0">
            <button 
              class="btn btn-info hint-btn"
              :disabled="loading || hintsRemaining < 1 || hintModifiedIndex !== null"
              @click="useHintModified"
            >
              <span class="hint-btn-icon">⚠️</span>
              <span class="hint-btn-text">标记可能被修改</span>
            </button>
            <button 
              class="btn btn-success hint-btn"
              :disabled="loading || hintsRemaining < 1 || hintUnchangedIndex !== null"
              @click="useHintUnchanged"
            >
              <span class="hint-btn-icon">✅</span>
              <span class="hint-btn-text">排除一条确定未变</span>
            </button>
          </div>
          <div class="hints-used-info" v-if="hintsUsed > 0">
            <div class="hint-used-item" v-if="hintModifiedIndex !== null">
              <span class="hint-used-icon">⚠️</span>
              <span>提示: 第 {{ hintModifiedIndex + 1 }} 项可能被修改</span>
            </div>
            <div class="hint-used-item" v-if="hintUnchangedIndex !== null">
              <span class="hint-used-icon">✅</span>
              <span>提示: 第 {{ hintUnchangedIndex + 1 }} 项确定未变</span>
            </div>
          </div>
        </div>
        
        <div class="progress-info">
          <span class="progress-text">已回答: {{ answeredCount }}/{{ totalItems }}</span>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
        </div>
      </div>

      <div class="items-grid">
        <div
          v-for="item in items"
          :key="item.index"
          class="item-card card"
          :class="{ 
            'card-answered': isAnswered(item.index),
            'card-fake': getItemIsFake(item.index),
            'card-hint-modified': hintModifiedIndex === item.index,
            'card-hint-unchanged': hintUnchangedIndex === item.index
          }"
        >
          <div v-if="hintModifiedIndex === item.index" class="hint-badge hint-modified">
            <span class="hint-badge-icon">⚠️</span>
            <span class="hint-badge-text">可能被修改</span>
          </div>
          <div v-if="hintUnchangedIndex === item.index" class="hint-badge hint-unchanged">
            <span class="hint-badge-icon">✅</span>
            <span class="hint-badge-text">确定未变</span>
          </div>
          <div class="item-header">
            <span class="item-number">#{{ item.index + 1 }}</span>
            <div class="item-tags">
              <span class="tag" :class="'tag-' + item.type">
                {{ getTypeLabel(item.type) }}
              </span>
              <span v-if="getItemIsFake(item.index)" class="tag tag-fake">
                ⚠ 干扰项
              </span>
            </div>
          </div>
          <div class="item-content">{{ item.content }}</div>
          
          <div class="judge-section">
            <div class="judge-title" v-if="getItemIsFake(item.index)">
              这是<span class="highlight-fake">干扰项</span>，判断：是否存在过？
            </div>
            <div class="judge-title" v-else>
              这是<span class="highlight-real">真实内容</span>，判断：是否被修改过？
            </div>
            
            <div class="action-buttons">
              <template v-if="getItemIsFake(item.index)">
                <button
                  class="btn btn-info"
                  :class="{ 'btn-selected': getUserFakeAnswer(item.index) === true }"
                  @click="setFakeAnswer(item.index, true)"
                >
                  不存在（假的）
                </button>
                <button
                  class="btn btn-success"
                  :class="{ 'btn-selected': getUserFakeAnswer(item.index) === false }"
                  @click="setFakeAnswer(item.index, false)"
                >
                  存在过（真的）
                </button>
              </template>
              <template v-else>
                <button
                  class="btn btn-error"
                  :class="{ 'btn-selected': getUserAnswer(item.index) === true }"
                  @click="setAnswer(item.index, true)"
                >
                  变了
                </button>
                <button
                  class="btn btn-success"
                  :class="{ 'btn-selected': getUserAnswer(item.index) === false }"
                  @click="setAnswer(item.index, false)"
                >
                  没变
                </button>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="retro-judge-section">
      <div class="retro-banner">
        <div class="retro-icon">⏪</div>
        <div class="retro-text">
          <span class="retro-title">回溯挑战</span>
          <span class="retro-desc">请回忆：第 {{ retroChallenge.referenceRound }} 轮</span>
        </div>
        <div class="retro-icon">⏪</div>
      </div>

      <div class="header-section text-center mb-8">
        <h2 class="mb-4">判断阶段</h2>
        <p class="subtitle mb-4">
          请判断：第 <strong>{{ retroChallenge.referenceRound }}</strong> 轮的内容<br>
          在当时的<strong>判断阶段</strong>是否被<strong>修改过</strong>？
        </p>
      </div>

      <div class="retro-items-preview">
        <h3 class="preview-title">回忆一下第 {{ retroChallenge.referenceRound }} 轮的内容</h3>
        <div class="preview-grid">
          <div
            v-for="(content, index) in retroChallenge.referenceItems"
            :key="index"
            class="preview-item card"
          >
            <span class="preview-number">#{{ index + 1 }}</span>
            <span class="preview-content">{{ content }}</span>
          </div>
        </div>
      </div>

      <div class="retro-judge-buttons">
        <button
          class="btn btn-error btn-lg"
          :class="{ 'btn-selected': retroChallenge.userAnswer === true }"
          @click="setRetroAnswer(true)"
        >
          <span class="btn-icon">✗</span>
          <span class="btn-text">被修改过</span>
        </button>
        <button
          class="btn btn-success btn-lg"
          :class="{ 'btn-selected': retroChallenge.userAnswer === false }"
          @click="setRetroAnswer(false)"
        >
          <span class="btn-icon">✓</span>
          <span class="btn-text">没有修改</span>
        </button>
      </div>
    </div>

    <div class="submit-section text-center mt-8">
      <button
        class="btn btn-primary btn-lg"
        :disabled="!allAnswered || loading"
        @click="submitAnswers"
      >
        <span v-if="loading">提交中...</span>
        <span v-else v-if="isRetroChallenge">提交判断</span>
        <span v-else>查看结果</span>
      </button>
      <p v-if="!allAnswered" class="hint">请回答所有问题后提交</p>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '../stores/game'

const gameStore = useGameStore()

const items = computed(() => gameStore.modifiedItems)
const answers = computed(() => gameStore.answers)
const totalItems = computed(() => {
  if (gameStore.isRetroChallenge) return 1
  return gameStore.modifiedItems.length
})
const answeredCount = computed(() => {
  if (gameStore.isRetroChallenge) {
    return gameStore.retroChallenge.userAnswer !== null ? 1 : 0
  }
  return gameStore.answeredCount
})
const allAnswered = computed(() => gameStore.allAnswered)
const loading = computed(() => gameStore.loading)

const useNewGameMode = computed(() => gameStore.useNewGameMode)
const roundNumber = computed(() => gameStore.roundNumber)
const maxRounds = computed(() => gameStore.maxRounds)
const difficulty = computed(() => gameStore.difficulty)
const combo = computed(() => gameStore.combo)
const isRetroChallenge = computed(() => gameStore.isRetroChallenge)
const retroChallenge = computed(() => gameStore.retroChallenge)
const theme = computed(() => gameStore.theme)
const themeDisplayName = computed(() => gameStore.themeDisplayName)
const isRetryRound = computed(() => gameStore.isRetryRound)
const hintsRemaining = computed(() => gameStore.hintsRemaining)
const hintsUsed = computed(() => gameStore.hintsUsed)
const hintModifiedIndex = computed(() => gameStore.hintModifiedIndex)
const hintUnchangedIndex = computed(() => gameStore.hintUnchangedIndex)

const progressPercent = computed(() => {
  return (answeredCount.value / totalItems.value) * 100
})

function isAnswered(index) {
  const answer = answers.value.find(a => a.index === index)
  if (!answer) return false
  if (answer.isFake) {
    return answer.userFakeAnswer !== null
  }
  return answer.userAnswer !== null
}

function getUserAnswer(index) {
  const answer = answers.value.find(a => a.index === index)
  return answer ? answer.userAnswer : null
}

function getUserFakeAnswer(index) {
  const answer = answers.value.find(a => a.index === index)
  return answer ? answer.userFakeAnswer : null
}

function getItemIsFake(index) {
  const answer = answers.value.find(a => a.index === index)
  return answer ? answer.isFake : false
}

function setAnswer(index, userAnswer) {
  gameStore.setAnswer(index, userAnswer)
}

function setFakeAnswer(index, userFakeAnswer) {
  gameStore.setFakeAnswer(index, userFakeAnswer)
}

function setRetroAnswer(userAnswer) {
  gameStore.setRetroAnswer(userAnswer)
}

function submitAnswers() {
  if (useNewGameMode.value) {
    gameStore.submitRoundAnswers()
  } else {
    gameStore.submitAnswers()
  }
}

function getTypeLabel(type) {
  const labels = {
    number: '数字',
    fact: '事实',
    text: '文本'
  }
  return labels[type] || type
}

function getThemeIcon(themeValue) {
  const icons = {
    DAILY_LIFE: '🏠',
    ANIMALS: '🐾',
    NUMBER_PATTERNS: '🔢',
    ITEM_LIST: '📋'
  }
  return icons[themeValue] || '🎯'
}

async function useHintModified() {
  if (hintsRemaining.value < 1 || hintModifiedIndex.value !== null) return
  await gameStore.useHint('modified')
}

async function useHintUnchanged() {
  if (hintsRemaining.value < 1 || hintUnchangedIndex.value !== null) return
  await gameStore.useHint('unchanged')
}
</script>

<style scoped>
.judge-phase {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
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
  gap: 12px;
  flex-wrap: wrap;
}

.round-text {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
}

.theme-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.15), rgba(139, 92, 246, 0.15));
  border-radius: 20px;
  border: 1px solid rgba(99, 102, 241, 0.3);
}

.theme-icon {
  font-size: 16px;
}

.theme-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary-color);
}

.retry-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(34, 197, 94, 0.1);
  border-radius: 20px;
  border: 1px solid rgba(34, 197, 94, 0.3);
}

.retry-icon {
  font-size: 14px;
}

.retry-text {
  font-size: 13px;
  font-weight: 600;
  color: var(--success-color);
}

.difficulty-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  background: rgba(99, 102, 241, 0.1);
  border-radius: 20px;
}

.difficulty-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.difficulty-stars {
  display: flex;
  gap: 2px;
}

.difficulty-stars span {
  font-size: 16px;
  color: var(--card-border);
  transition: color 0.3s ease;
}

.difficulty-stars .star-filled {
  color: #fbbf24;
  text-shadow: 0 0 10px rgba(251, 191, 36, 0.5);
}

.combo-display {
  display: flex;
  align-items: center;
}

.combo-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(107, 114, 128, 0.2);
  border-radius: 20px;
  transition: all 0.3s ease;
}

.combo-badge.combo-active {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.2), rgba(249, 115, 22, 0.2));
  border: 1px solid var(--warning-color);
  animation: comboPulse 1s ease-in-out infinite;
}

.combo-badge.combo-new {
  animation: comboAppear 0.5s ease-out;
}

.combo-badge.combo-broken {
  animation: comboShake 0.5s ease-out;
  background: rgba(239, 68, 68, 0.2);
  border: 1px solid var(--error-color);
}

@keyframes comboPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes comboAppear {
  0% { transform: scale(0.8); opacity: 0; }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

@keyframes comboShake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.combo-label {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 600;
}

.combo-count {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--warning-color);
}

.combo-multiplier {
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--success-color);
  background: rgba(34, 197, 94, 0.2);
  padding: 2px 8px;
  border-radius: 12px;
}

.header-section {
  position: sticky;
  top: 0;
  background: linear-gradient(180deg, var(--bg-color) 0%, transparent 100%);
  padding: 10px 0 20px;
  z-index: 10;
}

.instruction {
  color: var(--text-secondary);
}

.instruction.fake-instruction {
  color: #f59e0b;
}

.highlight-fake {
  color: var(--warning-color);
}

.highlight-real {
  color: var(--primary-color);
}

.progress-info {
  max-width: 300px;
  margin: 0 auto;
}

.progress-text {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.progress-bar {
  height: 8px;
  background: var(--card-border);
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--success-color), var(--primary-color));
  border-radius: 4px;
  transition: width 0.3s ease;
}

.hints-section {
  max-width: 600px;
  margin: 16px auto;
  padding: 16px;
  background: var(--card-bg);
  border: 1px solid var(--card-border);
  border-radius: var(--radius);
}

.hints-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 12px;
}

.hints-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.hints-count {
  display: flex;
  gap: 4px;
}

.hints-count span {
  font-size: 20px;
  opacity: 0.4;
  transition: opacity 0.3s ease;
}

.hints-count .hint-used {
  opacity: 1;
  filter: grayscale(1);
}

.hints-count .hint-remaining {
  opacity: 1;
}

.hints-penalty {
  font-size: 12px;
  color: var(--warning-color);
}

.hints-buttons {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hint-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  font-size: 14px;
}

.hint-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.hint-btn-icon {
  font-size: 16px;
}

.hints-used-info {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hint-used-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(99, 102, 241, 0.1);
  border-radius: 8px;
  font-size: 14px;
  color: var(--primary-color);
}

.hint-used-icon {
  font-size: 16px;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
  margin-top: 20px;
}

.item-card {
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
}

.card-answered {
  border-color: var(--primary-color);
  box-shadow: 0 0 20px rgba(99, 102, 241, 0.2);
}

.card-fake {
  border: 2px dashed rgba(245, 158, 11, 0.5);
  background: rgba(245, 158, 11, 0.05);
}

.card-hint-modified {
  border: 2px solid var(--warning-color);
  background: rgba(245, 158, 11, 0.05);
  animation: hintPulse 2s ease-in-out infinite;
}

.card-hint-unchanged {
  border: 2px solid var(--success-color);
  background: rgba(34, 197, 94, 0.05);
  animation: hintPulse 2s ease-in-out infinite;
}

@keyframes hintPulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(99, 102, 241, 0.3); }
  50% { box-shadow: 0 0 20px 5px rgba(99, 102, 241, 0.2); }
}

.hint-badge {
  position: absolute;
  top: -10px;
  right: 10px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  z-index: 10;
}

.hint-badge.hint-modified {
  background: var(--warning-color);
  color: #1a1a2e;
}

.hint-badge.hint-unchanged {
  background: var(--success-color);
  color: white;
}

.hint-badge-icon {
  font-size: 14px;
}

.item-card {
  position: relative;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.item-tags {
  display: flex;
  gap: 8px;
}

.tag-fake {
  background: rgba(245, 158, 11, 0.2);
  color: #f59e0b;
  animation: fakePulse 2s ease-in-out infinite;
}

@keyframes fakePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.item-number {
  font-weight: 700;
  color: var(--text-secondary);
  font-size: 14px;
}

.item-content {
  flex: 1;
  font-size: 16px;
  line-height: 1.6;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.judge-section {
  border-top: 1px solid var(--card-border);
  padding-top: 16px;
}

.judge-title {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 12px;
  text-align: center;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-buttons .btn {
  flex: 1;
  padding: 10px 16px;
  font-size: 14px;
}

.btn-selected {
  transform: scale(1.05);
  box-shadow: 0 0 15px rgba(255, 255, 255, 0.2);
}

.submit-section {
  position: sticky;
  bottom: 20px;
  padding-top: 20px;
}

.hint {
  margin-top: 12px;
  font-size: 14px;
  color: var(--text-secondary);
}

.retro-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  padding: 16px 24px;
  background: linear-gradient(135deg, rgba(168, 85, 247, 0.2), rgba(139, 92, 246, 0.2));
  border: 1px solid var(--primary-color);
  border-radius: var(--radius);
  margin-bottom: 20px;
}

.retro-icon {
  font-size: 1.5rem;
}

.retro-text {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.retro-title {
  font-size: 1.2rem;
  font-weight: 700;
  color: var(--primary-color);
}

.retro-desc {
  font-size: 0.9rem;
  color: var(--text-secondary);
  margin-top: 4px;
}

.retro-judge-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.retro-items-preview {
  width: 100%;
  max-width: 800px;
  margin: 20px 0;
}

.preview-title {
  text-align: center;
  font-size: 1rem;
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
}

.preview-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 16px;
  opacity: 0.7;
}

.preview-number {
  font-weight: 700;
  color: var(--text-secondary);
  font-size: 14px;
  flex-shrink: 0;
}

.preview-content {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.5;
}

.retro-judge-buttons {
  display: flex;
  gap: 24px;
  margin-top: 24px;
}

.retro-judge-buttons .btn-lg {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 40px;
  min-width: 160px;
}

.btn-icon {
  font-size: 2rem;
}

.btn-text {
  font-size: 1rem;
  font-weight: 600;
}
</style>
