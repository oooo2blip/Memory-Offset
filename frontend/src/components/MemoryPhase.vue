<template>
  <div class="memory-phase fade-in">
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
      
      <div class="combo-display" v-if="useNewGameMode && combo.current > 0">
        <div class="combo-badge" :class="{ 'combo-active': combo.isActive }">
          <span class="combo-label">COMBO</span>
          <span class="combo-count">{{ combo.current }}</span>
          <span class="combo-multiplier" v-if="combo.isActive">×{{ combo.multiplier }}</span>
        </div>
      </div>
    </div>

    <div class="retro-banner" v-if="isRetroChallenge">
      <div class="retro-icon">⏪</div>
      <div class="retro-text">
        <span class="retro-title">回溯挑战</span>
        <span class="retro-desc">这是第 {{ retroChallenge.referenceRound }} 轮的内容</span>
      </div>
      <div class="retro-icon">⏪</div>
    </div>

    <div class="timer-section text-center mb-8">
      <h2 class="mb-4">
        <span v-if="isRetroChallenge">回溯记忆阶段</span>
        <span v-else>记忆阶段</span>
      </h2>
      
      <template v-if="!isTransitioning">
        <p class="subtitle mb-4" v-if="!isRetroChallenge">
          请记住以下内容，倒计时结束后进入判断阶段
        </p>
        <p class="subtitle mb-4" v-else>
          请回忆：第 {{ retroChallenge.referenceRound }} 轮是否被修改过？
        </p>
        <div class="timer" :class="{ 'timer-danger': timeLeft <= 2 }">
          {{ timeLeft }}
        </div>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
        </div>
        
        <div class="difficulty-progress" v-if="useNewGameMode && difficulty">
          <span class="diff-progress-label">难度提升进度</span>
          <div class="diff-progress-bar">
            <div class="diff-progress-fill" :style="{ width: difficulty.progress + '%' }"></div>
          </div>
        </div>
      </template>
      
      <template v-else>
        <p class="subtitle mb-4">正在准备判断阶段...</p>
        <div class="loading-spinner">
          <div class="spinner"></div>
        </div>
        <p class="loading-text">请稍候，正在加载中...</p>
      </template>
    </div>

    <div class="items-grid" :class="{ 'items-disabled': isTransitioning }">
      <div
        v-for="item in items"
        :key="item.index"
        class="item-card card card-hover"
        :style="{ animationDelay: (item.index * 0.1) + 's' }"
      >
        <div class="item-header">
          <span class="item-number">#{{ item.index + 1 }}</span>
          <span class="tag" :class="'tag-' + item.type">
            {{ getTypeLabel(item.type) }}
          </span>
        </div>
        <div class="item-content">{{ item.content }}</div>
      </div>
    </div>

    <ErrorDialog
      :visible="showDialog"
      :error="errorInfo"
      :loading="loading"
      @retry="handleRetry"
      @restart="handleRestart"
      @close="handleCloseDialog"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useGameStore } from '../stores/game'
import ErrorDialog from './ErrorDialog.vue'

const gameStore = useGameStore()
const timeLeft = ref(5)
const timerRef = ref(null)
const isTransitioning = ref(false)

const items = computed(() => gameStore.originalItems)
const loading = computed(() => gameStore.loading)
const showErrorDialog = computed(() => gameStore.showErrorDialog)
const errorInfo = computed(() => gameStore.error)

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

function getThemeIcon(themeValue) {
  const icons = {
    DAILY_LIFE: '🏠',
    ANIMALS: '🐾',
    NUMBER_PATTERNS: '🔢',
    ITEM_LIST: '📋'
  }
  return icons[themeValue] || '🎯'
}

const showDialog = computed(() => {
  return showErrorDialog.value && gameStore.gameProgress.isMemory
})

const progressPercent = computed(() => {
  const baseTime = gameStore.memoryTimeLeft > 0 ? gameStore.memoryTimeLeft : 5
  return (timeLeft.value / baseTime) * 100
})

onMounted(() => {
  timeLeft.value = gameStore.memoryTimeLeft
  startTimer()
})

onUnmounted(() => {
  if (timerRef.value) {
    clearInterval(timerRef.value)
  }
})

function startTimer() {
  timerRef.value = setInterval(() => {
    if (isTransitioning.value) {
      return
    }
    
    timeLeft.value--
    gameStore.decreaseMemoryTime()
    
    if (timeLeft.value <= 0) {
      clearInterval(timerRef.value)
      enterJudgePhaseSafe()
    }
  }, 1000)
}

async function enterJudgePhaseSafe() {
  isTransitioning.value = true
  
  try {
    if (useNewGameMode.value) {
      await gameStore.enterRoundJudgePhase()
    } else {
      await gameStore.enterJudgePhase()
    }
  } catch (err) {
    isTransitioning.value = false
    restartTimer()
  }
}

function restartTimer() {
  timeLeft.value = 3
  startTimer()
}

function handleRetry() {
  gameStore.retryLastAction()
}

function handleRestart() {
  if (timerRef.value) {
    clearInterval(timerRef.value)
  }
  isTransitioning.value = false
  gameStore.resetGame()
}

function handleCloseDialog() {
  gameStore.clearError()
}

function getTypeLabel(type) {
  const labels = {
    number: '数字',
    fact: '事实',
    text: '文本'
  }
  return labels[type] || type
}
</script>

<style scoped>
.memory-phase {
  max-width: 1000px;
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

@keyframes comboPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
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
  animation: slideInLeft 0.5s ease;
}

@keyframes slideInLeft {
  from { opacity: 0; transform: translateX(-20px); }
  to { opacity: 1; transform: translateX(0); }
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

.timer-section {
  position: sticky;
  top: 0;
  background: linear-gradient(180deg, var(--bg-color) 0%, transparent 100%);
  padding: 10px 0 20px;
  z-index: 10;
}

.timer {
  font-size: 4rem;
  margin-bottom: 16px;
}

.progress-bar {
  width: 200px;
  height: 6px;
  background: var(--card-border);
  border-radius: 3px;
  margin: 0 auto;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--warning-color), var(--error-color));
  border-radius: 3px;
  transition: width 1s linear;
}

.difficulty-progress {
  max-width: 300px;
  margin: 16px auto 0;
}

.diff-progress-label {
  display: block;
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 6px;
}

.diff-progress-bar {
  height: 4px;
  background: var(--card-border);
  border-radius: 2px;
  overflow: hidden;
}

.diff-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--success-color));
  border-radius: 2px;
  transition: width 0.3s ease;
}

.loading-spinner {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 20px 0;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid var(--card-border);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.loading-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-top: 20px;
  transition: opacity 0.3s ease;
}

.items-disabled {
  opacity: 0.6;
  pointer-events: none;
}

.item-card {
  animation: fadeInUp 0.5s ease forwards;
  opacity: 0;
  transform: translateY(20px);
}

@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.item-number {
  font-weight: 700;
  color: var(--text-secondary);
  font-size: 14px;
}

.item-content {
  font-size: 16px;
  line-height: 1.6;
  color: var(--text-primary);
}

.timer-danger {
  color: var(--error-color);
  animation: timerPulse 0.5s ease-in-out infinite;
}

@keyframes timerPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}
</style>
