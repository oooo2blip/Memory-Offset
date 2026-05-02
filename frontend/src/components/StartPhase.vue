<template>
  <div class="start-phase fade-in">
    <div class="game-info card text-center">
      <h2 class="mb-4">游戏规则</h2>
      <div class="rules-list">
        <div class="rule-item">
          <span class="rule-number">1</span>
          <span>系统将展示 5~8 条混合信息（文本、数字、事实）</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">2</span>
          <span>你有 <strong>5 秒</strong> 时间记忆这些内容</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">3</span>
          <span>系统会修改 30%~60% 的内容后重新展示</span>
        </div>
        <div class="rule-item">
          <span class="rule-number">4</span>
          <span>逐条判断每条内容：<strong>没变</strong> 或 <strong>变了</strong></span>
        </div>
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
const loading = computed(() => gameStore.loading)
const leaderboard = computed(() => gameStore.leaderboard)

onMounted(async () => {
  await gameStore.fetchLeaderboard()
})

function startGame() {
  gameStore.startGame(playerName.value.trim())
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
