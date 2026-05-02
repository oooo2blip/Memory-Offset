<template>
  <div class="start-phase fade-in">
    <div class="game-info card text-center">
      <h2 class="mb-4">游戏规则</h2>
      <div class="rules-list">
        <div class="rule-item">
          <span class="rule-number">1</span>
          <span>多轮挑战：共 <strong>10 轮</strong>，难度随轮数递增</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">2</span>
          <span><strong>干扰项机制</strong>：每轮混入 1~3 条从未出现过的伪造内容</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">3</span>
          <span><strong>语义级变化</strong>：同义词替换、轻微数值扰动、单位变化、语序变化</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">4</span>
          <span><strong>连击系统</strong>：连续正确获得 Combo，≥3 连击分数 ×1.5</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">5</span>
          <span><strong>回溯挑战</strong>：每 3 轮显示历史内容，判断那一轮是否被修改过</span>
        </div>
      </div>
    </div>

    <div class="game-modes card text-center">
      <h3 class="mb-4">选择游戏模式</h3>
      <div class="mode-buttons">
        <button 
          class="btn mode-btn" 
          :class="{ 'mode-selected': useNewMode }"
          @click="useNewMode = true"
        >
          <div class="mode-title">新模式</div>
          <div class="mode-desc">多轮挑战 + 干扰项 + 连击</div>
          <div class="mode-tag recommended">推荐</div>
        </button>
        <button 
          class="btn mode-btn"
          :class="{ 'mode-selected': !useNewMode }"
          @click="useNewMode = false"
        >
          <div class="mode-title">经典模式</div>
          <div class="mode-desc">单轮挑战</div>
          <div class="mode-tag classic">经典</div>
        </button>
      </div>
    </div>

    <div class="start-form card text-center">
      <h3 class="mb-4">开始游戏</h3>
      <input
        v-model="playerName"
        type="text"
        class="input mb-4"
        placeholder="输入你的名字（可选）"
        maxlength="20"
      />
      <button class="btn btn-primary btn-lg" @click="startGame" :disabled="loading">
        <span v-if="loading">加载中...</span>
        <span v-else>开始挑战</span>
      </button>
    </div>

    <div class="leaderboard-section" v-if="leaderboard.length > 0">
      <h3 class="text-center mb-4">排行榜</h3>
      <div class="leaderboard-list">
        <div v-for="(item, index) in leaderboard" :key="index" class="leaderboard-item card">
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
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useGameStore } from '../stores/game'

const gameStore = useGameStore()
const playerName = ref('')
const useNewMode = ref(true)
const loading = computed(() => gameStore.loading)
const leaderboard = computed(() => gameStore.leaderboard)

onMounted(async () => {
  await gameStore.fetchLeaderboard()
})

function startGame() {
  if (useNewMode.value) {
    gameStore.startNewRoundGame(playerName.value.trim())
  } else {
    gameStore.startGame(playerName.value.trim())
  }
}
</script>

<style scoped>
.start-phase {
  max-width: 800px;
  margin: 0 auto;
  width: 100%;
}

.game-info {
  margin-bottom: 24px;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  text-align: left;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.rule-number {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.rule-item strong {
  color: var(--text-primary);
}

.game-modes {
  margin-bottom: 24px;
}

.mode-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.mode-btn {
  width: 100%;
  padding: 20px;
  background: var(--card-bg);
  border: 2px solid var(--card-border);
  border-radius: var(--radius);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.mode-btn:hover {
  border-color: var(--primary-color);
  transform: translateY(-2px);
}

.mode-selected {
  border-color: var(--primary-color);
  background: rgba(99, 102, 241, 0.1);
  box-shadow: 0 0 20px rgba(99, 102, 241, 0.2);
}

.mode-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.mode-desc {
  font-size: 0.9rem;
  color: var(--text-secondary);
}

.mode-tag {
  display: inline-block;
  margin-top: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.mode-tag.recommended {
  background: rgba(34, 197, 94, 0.2);
  color: var(--success-color);
}

.mode-tag.classic {
  background: rgba(107, 114, 128, 0.2);
  color: var(--text-secondary);
}

.start-form {
  margin-bottom: 32px;
}

.leaderboard-section {
  margin-top: 32px;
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
</style>
