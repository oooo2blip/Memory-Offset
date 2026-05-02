<template>
  <div class="app-container">
    <header class="header">
      <h1 class="title">记忆错位</h1>
      <p class="subtitle">测试你的记忆力，找出被修改的内容</p>
    </header>

    <div class="phase-indicator" v-if="!gameProgress.isStart">
      <div class="phase-dot" :class="{ active: gameProgress.isMemory, completed: gameProgress.isJudge || gameProgress.isResult }"></div>
      <div class="phase-dot" :class="{ active: gameProgress.isJudge, completed: gameProgress.isResult }"></div>
      <div class="phase-dot" :class="{ active: gameProgress.isResult }"></div>
    </div>

    <main class="main-content">
      <StartPhase v-if="gameProgress.isStart" />
      <MemoryPhase v-if="gameProgress.isMemory" />
      <JudgePhase v-if="gameProgress.isJudge" />
      <ResultPhase v-if="gameProgress.isResult" />
    </main>

    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from './stores/game'
import StartPhase from './components/StartPhase.vue'
import MemoryPhase from './components/MemoryPhase.vue'
import JudgePhase from './components/JudgePhase.vue'
import ResultPhase from './components/ResultPhase.vue'

const gameStore = useGameStore()
const gameProgress = computed(() => gameStore.gameProgress)
const error = computed(() => gameStore.error)
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 20px;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.error-message {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: var(--error-color);
  color: white;
  padding: 12px 24px;
  border-radius: var(--radius);
  font-weight: 600;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}
</style>
