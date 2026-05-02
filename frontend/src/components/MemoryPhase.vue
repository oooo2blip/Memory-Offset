<template>
  <div class="memory-phase fade-in">
    <div class="timer-section text-center mb-8">
      <h2 class="mb-4">记忆阶段</h2>
      
      <template v-if="!isTransitioning">
        <p class="subtitle mb-4">请记住以下内容，倒计时结束后进入判断阶段</p>
        <div class="timer" :class="{ 'timer-danger': timeLeft <= 2 }">
          {{ timeLeft }}
        </div>
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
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

const showDialog = computed(() => {
  return showErrorDialog.value && gameStore.gameProgress.isMemory
})

const progressPercent = computed(() => {
  return (timeLeft.value / 5) * 100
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
    await gameStore.enterJudgePhase()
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
</style>
