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

  const useNewGameMode = ref(true)

  const roundNumber = ref(1)
  const maxRounds = ref(10)
  const isGameComplete = ref(false)
  const totalScore = ref(0)

  const difficulty = ref({
    level: 1,
    maxLevel: 5,
    progress: 0
  })

  const combo = ref({
    current: 0,
    max: 0,
    threshold: 3,
    multiplier: 1.5,
    isActive: false,
    justActivated: false,
    justBroken: false
  })

  const isRetroChallenge = ref(false)
  const retroChallenge = ref({
    referenceRound: 0,
    referenceItems: [],
    userAnswer: null
  })

  const fakeItemsCount = ref(0)
  const realItemsCount = ref(0)

  const theme = ref(null)
  const themeDisplayName = ref('')
  const isRetryRound = ref(false)

  const hintsRemaining = ref(2)
  const hintsUsed = ref(0)
  const hintModifiedIndex = ref(null)
  const hintUnchangedIndex = ref(null)

  const starRating = ref(0)
  const hintsPenalty = ref(0)
  const roundAccuracy = ref(0)

  const gameProgress = computed(() => {
    return {
      phase: phase.value,
      isStart: phase.value === 'start',
      isMemory: phase.value === 'memory',
      isJudge: phase.value === 'judge',
      isResult: phase.value === 'result',
      isRoundResult: phase.value === 'roundResult'
    }
  })

  const answeredCount = computed(() => {
    return answers.value.filter(a => a.userAnswer !== null).length
  })

  const allAnswered = computed(() => {
    if (isRetroChallenge.value) {
      return retroChallenge.value.userAnswer !== null
    }
    return answers.value.length > 0 && answers.value.every(a => {
      if (a.isFake) {
        return a.userFakeAnswer !== null
      }
      return a.userAnswer !== null
    })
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

  async function startNewRoundGame(name) {
    loading.value = true
    clearError()
    useNewGameMode.value = true
    
    try {
      const response = await gameApi.startNewRoundGame(name)
      sessionCode.value = response.sessionCode
      playerName.value = name || '匿名玩家'
      
      roundNumber.value = response.roundNumber
      maxRounds.value = response.maxRounds
      isGameComplete.value = false
      
      originalItems.value = response.items.map(item => ({
        index: item.index,
        content: item.content,
        type: item.type,
        isFake: item.isFake
      }))
      memoryTimeLeft.value = response.memoryTimeSeconds
      
      theme.value = response.theme || null
      themeDisplayName.value = response.themeDisplayName || ''
      isRetryRound.value = response.isRetryRound || false
      
      hintsRemaining.value = response.hintsRemaining !== undefined ? response.hintsRemaining : 2
      hintsUsed.value = response.hintsUsed || 0
      hintModifiedIndex.value = null
      hintUnchangedIndex.value = null
      
      if (response.difficulty) {
        difficulty.value = {
          level: response.difficulty.level,
          maxLevel: response.difficulty.maxLevel,
          progress: response.difficulty.progress
        }
      }
      
      if (response.combo) {
        combo.value = {
          current: response.combo.current,
          max: response.combo.max,
          threshold: response.combo.threshold,
          multiplier: response.combo.multiplier,
          isActive: response.combo.isActive,
          justActivated: false,
          justBroken: false
        }
      }
      
      isRetroChallenge.value = response.isRetroChallenge || false
      if (response.retroChallenge) {
        retroChallenge.value = {
          referenceRound: response.retroChallenge.referenceRound,
          referenceItems: response.retroChallenge.referenceItems || [],
          userAnswer: null
        }
      }
      
      phase.value = 'memory'
    } catch (err) {
      setError(err, () => startNewRoundGame(name))
    } finally {
      loading.value = false
    }
  }

  async function startNextRound() {
    loading.value = true
    clearError()
    
    try {
      const response = await gameApi.startNextRound(sessionCode.value)
      
      roundNumber.value = response.roundNumber
      
      originalItems.value = response.items.map(item => ({
        index: item.index,
        content: item.content,
        type: item.type,
        isFake: item.isFake
      }))
      memoryTimeLeft.value = response.memoryTimeSeconds
      
      theme.value = response.theme || null
      themeDisplayName.value = response.themeDisplayName || ''
      isRetryRound.value = response.isRetryRound || false
      
      hintsRemaining.value = response.hintsRemaining !== undefined ? response.hintsRemaining : 2
      hintsUsed.value = response.hintsUsed || 0
      hintModifiedIndex.value = null
      hintUnchangedIndex.value = null
      
      if (response.difficulty) {
        difficulty.value = {
          level: response.difficulty.level,
          maxLevel: response.difficulty.maxLevel,
          progress: response.difficulty.progress
        }
      }
      
      isRetroChallenge.value = response.isRetroChallenge || false
      if (response.retroChallenge) {
        retroChallenge.value = {
          referenceRound: response.retroChallenge.referenceRound,
          referenceItems: response.retroChallenge.referenceItems || [],
          userAnswer: null
        }
      }
      
      phase.value = 'memory'
    } catch (err) {
      setError(err, () => startNextRound())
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

  async function enterRoundJudgePhase() {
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
      const response = await gameApi.enterRoundJudgePhase(sessionCode.value)
      
      if (response.isRetroChallenge) {
        isRetroChallenge.value = true
        if (response.retroJudge) {
          retroChallenge.value.referenceRound = response.retroJudge.referenceRound
        }
        answers.value = []
      } else {
        modifiedItems.value = response.items.map(item => ({
          index: item.index,
          content: item.content,
          type: item.type,
          modifyType: item.modifyType,
          isFake: item.fake || false
        }))
        
        fakeItemsCount.value = response.fakeItemsCount || 0
        realItemsCount.value = response.realItemsCount || 0
        
        answers.value = modifiedItems.value.map(item => ({
          index: item.index,
          userAnswer: null,
          userFakeAnswer: null,
          isFake: item.isFake
        }))
      }
      
      if (response.combo) {
        combo.value.current = response.combo.current
        combo.value.max = response.combo.max
        combo.value.isActive = response.combo.isActive
      }
      
      if (response.hintsRemaining !== undefined) {
        hintsRemaining.value = response.hintsRemaining
      }
      if (response.hintsUsed !== undefined) {
        hintsUsed.value = response.hintsUsed
      }
      
      phase.value = 'judge'
    } catch (err) {
      setError(err, () => enterRoundJudgePhase())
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

  function setFakeAnswer(index, userFakeAnswer) {
    const answer = answers.value.find(a => a.index === index)
    if (answer) {
      answer.userFakeAnswer = userFakeAnswer
    }
  }

  function setRetroAnswer(userAnswer) {
    retroChallenge.value.userAnswer = userAnswer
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

  async function submitRoundAnswers() {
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
      const retroAnswer = isRetroChallenge.value ? retroChallenge.value.userAnswer : null
      const response = await gameApi.submitRoundAnswers(
        sessionCode.value, 
        answers.value,
        retroAnswer
      )
      
      result.value = response
      isGameComplete.value = response.isGameComplete
      totalScore.value = response.totalScore
      
      if (response.currentCombo !== undefined) {
        combo.value.current = response.currentCombo
        combo.value.max = response.maxCombo
        combo.value.justActivated = response.comboActivated || false
        combo.value.justBroken = response.comboBroken || false
        combo.value.isActive = combo.value.current >= combo.value.threshold
      }
      
      if (response.starRating !== undefined) {
        starRating.value = response.starRating
      }
      if (response.hintsUsed !== undefined) {
        hintsUsed.value = response.hintsUsed
      }
      if (response.hintsPenalty !== undefined) {
        hintsPenalty.value = response.hintsPenalty
      }
      if (response.roundAccuracy !== undefined) {
        roundAccuracy.value = response.roundAccuracy
      }
      
      phase.value = 'roundResult'
      
      if (isGameComplete.value) {
        await fetchLeaderboard()
      }
    } catch (err) {
      setError(err, () => submitRoundAnswers())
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

  async function useHint(hintType) {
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
      const response = await gameApi.useHint(sessionCode.value, hintType)
      
      if (response.hintsRemaining !== undefined) {
        hintsRemaining.value = response.hintsRemaining
      }
      if (response.hintsUsed !== undefined) {
        hintsUsed.value = response.hintsUsed
      }
      if (response.hintModifiedIndex !== undefined && response.hintModifiedIndex !== null) {
        hintModifiedIndex.value = response.hintModifiedIndex
      }
      if (response.hintUnchangedIndex !== undefined && response.hintUnchangedIndex !== null) {
        hintUnchangedIndex.value = response.hintUnchangedIndex
      }
      
    } catch (err) {
      setError(err, () => useHint(hintType))
    } finally {
      loading.value = false
    }
  }

  async function retryCurrentRound() {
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
      const response = await gameApi.retryCurrentRound(sessionCode.value)
      
      originalItems.value = response.items.map(item => ({
        index: item.index,
        content: item.content,
        type: item.type,
        isFake: item.isFake
      }))
      memoryTimeLeft.value = response.memoryTimeSeconds
      
      theme.value = response.theme || null
      themeDisplayName.value = response.themeDisplayName || ''
      isRetryRound.value = response.isRetryRound || true
      
      hintsRemaining.value = response.hintsRemaining !== undefined ? response.hintsRemaining : 2
      hintsUsed.value = response.hintsUsed || 0
      hintModifiedIndex.value = null
      hintUnchangedIndex.value = null
      
      if (response.difficulty) {
        difficulty.value = {
          level: response.difficulty.level,
          maxLevel: response.difficulty.maxLevel,
          progress: response.difficulty.progress
        }
      }
      
      isRetroChallenge.value = response.isRetroChallenge || false
      if (response.retroChallenge) {
        retroChallenge.value = {
          referenceRound: response.retroChallenge.referenceRound,
          referenceItems: response.retroChallenge.referenceItems || [],
          userAnswer: null
        }
      }
      
      phase.value = 'memory'
    } catch (err) {
      setError(err, () => retryCurrentRound())
    } finally {
      loading.value = false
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
    roundNumber.value = 1
    maxRounds.value = 10
    isGameComplete.value = false
    totalScore.value = 0
    difficulty.value = {
      level: 1,
      maxLevel: 5,
      progress: 0
    }
    combo.value = {
      current: 0,
      max: 0,
      threshold: 3,
      multiplier: 1.5,
      isActive: false,
      justActivated: false,
      justBroken: false
    }
    isRetroChallenge.value = false
    retroChallenge.value = {
      referenceRound: 0,
      referenceItems: [],
      userAnswer: null
    }
    fakeItemsCount.value = 0
    realItemsCount.value = 0
    theme.value = null
    themeDisplayName.value = ''
    isRetryRound.value = false
    hintsRemaining.value = 2
    hintsUsed.value = 0
    hintModifiedIndex.value = null
    hintUnchangedIndex.value = null
    starRating.value = 0
    hintsPenalty.value = 0
    roundAccuracy.value = 0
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
    
    useNewGameMode,
    roundNumber,
    maxRounds,
    isGameComplete,
    totalScore,
    difficulty,
    combo,
    isRetroChallenge,
    retroChallenge,
    fakeItemsCount,
    realItemsCount,
    theme,
    themeDisplayName,
    isRetryRound,
    hintsRemaining,
    hintsUsed,
    hintModifiedIndex,
    hintUnchangedIndex,
    starRating,
    hintsPenalty,
    roundAccuracy,

    setError,
    clearError,
    retryLastAction,
    startGame,
    startNewRoundGame,
    startNextRound,
    enterJudgePhase,
    enterRoundJudgePhase,
    setAnswer,
    setFakeAnswer,
    setRetroAnswer,
    submitAnswers,
    submitRoundAnswers,
    fetchLeaderboard,
    useHint,
    retryCurrentRound,
    resetGame,
    decreaseMemoryTime
  }
})
