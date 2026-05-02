<template>
  <div class="judge-phase fade-in">
    <div class="game-header text-center mb-6">
      <div class="round-info" v-if="useNewGameMode">
        <span class="round-text">第 {{ roundNumber }} / {{ maxRounds }} 轮</span>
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
            'card-fake': getItemIsFake(item.index)
          }"
        >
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
  gap: 16px;
}

.round-text {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 1.1rem;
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
