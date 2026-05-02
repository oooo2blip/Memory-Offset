<template>
  <div class="app-container">
    <header class="header">
      <h1 class="title">记忆错位</h1>
      <p class="subtitle">测试你的记忆力，找出被修改的内容</p>
    </header>

    <div class="phase-indicator" v-if="!gameProgress.isStart">
      <div class="phase-dot" :class="{ active: gameProgress.isMemory, completed: gameProgress.isJudge || gameProgress.isResult || gameProgress.isRoundResult }"></div>
      <div class="phase-dot" :class="{ active: gameProgress.isJudge, completed: gameProgress.isResult || gameProgress.isRoundResult }"></div>
      <div class="phase-dot" :class="{ active: gameProgress.isResult || gameProgress.isRoundResult }"></div>
    </div>

    <main class="main-content">
      <StartPhase v-if="gameProgress.isStart" />
      <MemoryPhase v-if="gameProgress.isMemory" />
      <JudgePhase v-if="gameProgress.isJudge" />
      <ResultPhase v-if="gameProgress.isResult" />
      <RoundResultPhase v-if="gameProgress.isRoundResult" />
    </main>

    <ErrorDialog
      v-if="!gameProgress.isMemory"
      :visible="showErrorDialog"
      :error="errorInfo"
      :loading="loading"
      @retry="handleRetry"
      @restart="handleRestart"
      @close="handleCloseDialog"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from './stores/game'
import StartPhase from './components/StartPhase.vue'
import MemoryPhase from './components/MemoryPhase.vue'
import JudgePhase from './components/JudgePhase.vue'
import ResultPhase from './components/ResultPhase.vue'
import RoundResultPhase from './components/RoundResultPhase.vue'
import ErrorDialog from './components/ErrorDialog.vue'

const gameStore = useGameStore()
const gameProgress = computed(() => gameStore.gameProgress)
const showErrorDialog = computed(() => gameStore.showErrorDialog)
const errorInfo = computed(() => gameStore.error)
const loading = computed(() => gameStore.loading)

function handleRetry() {
  gameStore.retryLastAction()
}

function handleRestart() {
  gameStore.resetGame()
}

function handleCloseDialog() {
  gameStore.clearError()
}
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
</style>
