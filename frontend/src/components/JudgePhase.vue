<template>
  <div class="judge-phase fade-in">
    <div class="header-section text-center mb-8">
      <h2 class="mb-4">判断阶段</h2>
      <p class="subtitle mb-4">请判断每条内容与你记忆的相比：<strong>没变</strong> 还是 <strong>变了</strong></p>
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
        :class="{ 'card-answered': isAnswered(item.index) }"
      >
        <div class="item-header">
          <span class="item-number">#{{ item.index + 1 }}</span>
          <span class="tag" :class="'tag-' + item.type">
            {{ getTypeLabel(item.type) }}
          </span>
        </div>
        <div class="item-content">{{ item.content }}</div>
        <div class="action-buttons">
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
        </div>
      </div>
    </div>

    <div class="submit-section text-center mt-8">
      <button
        class="btn btn-primary btn-lg"
        :disabled="!allAnswered || loading"
        @click="submitAnswers"
      >
        <span v-if="loading">提交中...</span>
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
const totalItems = computed(() => gameStore.modifiedItems.length)
const answeredCount = computed(() => gameStore.answeredCount)
const allAnswered = computed(() => gameStore.allAnswered)
const loading = computed(() => gameStore.loading)

const progressPercent = computed(() => {
  return (answeredCount.value / totalItems.value) * 100
})

function isAnswered(index) {
  const answer = answers.value.find(a => a.index === index)
  return answer && answer.userAnswer !== null
}

function getUserAnswer(index) {
  const answer = answers.value.find(a => a.index === index)
  return answer ? answer.userAnswer : null
}

function setAnswer(index, userAnswer) {
  gameStore.setAnswer(index, userAnswer)
}

function submitAnswers() {
  gameStore.submitAnswers()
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

.header-section {
  position: sticky;
  top: 0;
  background: linear-gradient(180deg, var(--bg-color) 0%, transparent 100%);
  padding: 10px 0 20px;
  z-index: 10;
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
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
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
  flex: 1;
  font-size: 16px;
  line-height: 1.6;
  color: var(--text-primary);
  margin-bottom: 16px;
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
</style>
