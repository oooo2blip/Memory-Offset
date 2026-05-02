<template>
  <div class="memory-phase fade-in">
    <div class="timer-section text-center mb-8">
      <h2 class="mb-4">记忆阶段</h2>
      <p class="subtitle mb-4">请记住以下内容，倒计时结束后进入判断阶段</p>
      <div class="timer" :class="{ 'timer-danger': timeLeft <= 2 }">
        {{ timeLeft }}
      </div>
      <div class="progress-bar">
        <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
      </div>
    </div>

    <div class="items-grid">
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useGameStore } from '../stores/game'

const gameStore = useGameStore()
const timeLeft = ref(5)
const timerRef = ref(null)

const items = computed(() => gameStore.originalItems)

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
    timeLeft.value--
    gameStore.decreaseMemoryTime()
    
    if (timeLeft.value <= 0) {
      clearInterval(timerRef.value)
      gameStore.enterJudgePhase()
    }
  }, 1000)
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

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-top: 20px;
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
