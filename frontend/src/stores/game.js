import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { gameApi, ErrorType } from '../api/game'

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
  
  const error = ref(null)
  const showErrorDialog = ref(false)
  const pendingAction = ref(null)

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

  const isSessionValid = computed(() => {
    return sessionCode.value && sessionCode.value.trim() !== ''
  })

  function setError(err, action = null) {
    error.value = {
      message: err.message || '发生未知错误',
      type: err.type || ErrorType.UNKNOWN_ERROR,
      details: err.details || null,
      canRetry: err.type !== ErrorType.SESSION_INVALID
    }
    pendingAction.value = action
    showErrorDialog.value = true
  }

  function clearError() {
    error.value = null
    showErrorDialog.value = false
    pendingAction.value = null
  }

  async function retryLastAction() {
    if (!pendingAction.value) return
    
    clearError()
    
    try {
      await pendingAction.value()
    } catch (err) {
      setError(err, pendingAction.value)
    }
  }

  async function startGame(name) {
    loading.value = true
    clearError()
    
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
      setError(err, () => startGame(name))
    } finally {
      loading.value = false
    }
  }

  async function enterJudgePhase() {
    loading.value = true
    clearError()
    
    if (!isSessionValid.value) {
      setError({
        message: '游戏会话已失效，请重新开始',
        type: ErrorType.SESSION_INVALID
      }, null)
      loading.value = false
      return
    }
    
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
      setError(err, () => enterJudgePhase())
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
    clearError()
    
    if (!isSessionValid.value) {
      setError({
        message: '游戏会话已失效，请重新开始',
        type: ErrorType.SESSION_INVALID
      }, null)
      loading.value = false
      return
    }
    
    try {
      const response = await gameApi.submitAnswers(sessionCode.value, answers.value)
      result.value = response
      phase.value = 'result'
      await fetchLeaderboard()
    } catch (err) {
      setError(err, () => submitAnswers())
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
    playerName.value = ''
    originalItems.value = []
    modifiedItems.value = []
    answers.value = []
    result.value = null
    memoryTimeLeft.value = 5
    clearError()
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
    showErrorDialog,
    isSessionValid,
    gameProgress,
    answeredCount,
    allAnswered,
    startGame,
    enterJudgePhase,
    setAnswer,
    submitAnswers,
    fetchLeaderboard,
    resetGame,
    decreaseMemoryTime,
    setError,
    clearError,
    retryLastAction
  }
})
