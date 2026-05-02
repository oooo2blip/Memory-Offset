import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { gameApi } from '../api/game'

export const useGameStore = defineStore('game', () => {
  const phase = ref('start')
  const sessionCode = ref('')
  const playerName = ref('')
  const originalItems = ref([])
  const modifiedItems = ref([])
  const answers = ref([])
  const result = ref(null)
  const leaderboard = ref([])
  const memoryTimeLeft = ref(5)
  const loading = ref(false)
  const error = ref('')

  const gameProgress = computed(() => {
    return {
      phase: phase.value,
      isStart: phase.value === 'start',
      isMemory: phase.value === 'memory',
      isJudge: phase.value === 'judge',
      isResult: phase.value === 'result'
    }
  })

  const answeredCount = computed(() => {
    return answers.value.filter(a => a.userAnswer !== null).length
  })

  const allAnswered = computed(() => {
    return answers.value.length > 0 && answers.value.every(a => a.userAnswer !== null)
  })

  async function startGame(name) {
    loading.value = true
    error.value = ''
    try {
      const response = await gameApi.startGame(name)
      sessionCode.value = response.sessionCode
      playerName.value = name || '匿名玩家'
      originalItems.value = response.items.map(item => ({
        index: item.index,
        content: item.content,
        type: item.type
      }))
      memoryTimeLeft.value = response.memoryTimeSeconds
      phase.value = 'memory'
    } catch (err) {
      error.value = err.response?.data?.message || '开始游戏失败'
    } finally {
      loading.value = false
    }
  }

  async function enterJudgePhase() {
    loading.value = true
    error.value = ''
    try {
      const response = await gameApi.enterJudgePhase(sessionCode.value)
      modifiedItems.value = response.items.map(item => ({
        index: item.index,
        content: item.content,
        type: item.type
      }))
      answers.value = modifiedItems.value.map(item => ({
        index: item.index,
        userAnswer: null
      }))
      phase.value = 'judge'
    } catch (err) {
      error.value = err.response?.data?.message || '进入判断阶段失败'
    } finally {
      loading.value = false
    }
  }

  function setAnswer(index, userAnswer) {
    const answer = answers.value.find(a => a.index === index)
    if (answer) {
      answer.userAnswer = userAnswer
    }
  }

  async function submitAnswers() {
    loading.value = true
    error.value = ''
    try {
      const response = await gameApi.submitAnswers(sessionCode.value, answers.value)
      result.value = response
      phase.value = 'result'
      await fetchLeaderboard()
    } catch (err) {
      error.value = err.response?.data?.message || '提交答案失败'
    } finally {
      loading.value = false
    }
  }

  async function fetchLeaderboard() {
    try {
      leaderboard.value = await gameApi.getLeaderboard(10)
    } catch (err) {
      console.error('获取排行榜失败:', err)
    }
  }

  function resetGame() {
    phase.value = 'start'
    sessionCode.value = ''
    originalItems.value = []
    modifiedItems.value = []
    answers.value = []
    result.value = null
    memoryTimeLeft.value = 5
    error.value = ''
  }

  function decreaseMemoryTime() {
    if (memoryTimeLeft.value > 0) {
      memoryTimeLeft.value--
    }
  }

  return {
    phase,
    sessionCode,
    playerName,
    originalItems,
    modifiedItems,
    answers,
    result,
    leaderboard,
    memoryTimeLeft,
    loading,
    error,
    gameProgress,
    answeredCount,
    allAnswered,
    startGame,
    enterJudgePhase,
    setAnswer,
    submitAnswers,
    fetchLeaderboard,
    resetGame,
    decreaseMemoryTime
  }
})
