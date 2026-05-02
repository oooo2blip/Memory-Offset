import axios from 'axios'

const API_BASE_URL = '/api'

export class GameApiError extends Error {
  constructor(message, type, details = null) {
    super(message)
    this.name = 'GameApiError'
    this.type = type
    this.details = details
  }
}

export const ErrorType = {
  NETWORK_ERROR: 'NETWORK_ERROR',
  SERVER_ERROR: 'SERVER_ERROR',
  SESSION_INVALID: 'SESSION_INVALID',
  UNKNOWN_ERROR: 'UNKNOWN_ERROR'
}

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

function handleApiError(error) {
  if (error.code === 'ECONNABORTED' || error.code === 'ERR_NETWORK' || !error.response) {
    return new GameApiError(
      '请检查网络连接',
      ErrorType.NETWORK_ERROR,
      { originalError: error.message }
    )
  }

  if (error.response) {
    const data = error.response.data
    const status = error.response.status
    
    if (status === 400 || status === 404) {
      const message = data?.message || data || '请求参数错误'
      if (message.includes('会话不存在') || message.includes('session') || message.includes('无效')) {
        return new GameApiError(
          '游戏会话已失效，请重新开始',
          ErrorType.SESSION_INVALID,
          { status, details: message }
        )
      }
      return new GameApiError(
        message,
        ErrorType.SERVER_ERROR,
        { status, details: data }
      )
    }

    if (status >= 500) {
      const message = data?.message || '服务器内部错误'
      return new GameApiError(
        message,
        ErrorType.SERVER_ERROR,
        { status, details: data }
      )
    }

    return new GameApiError(
      data?.message || '请求失败',
      ErrorType.SERVER_ERROR,
      { status, details: data }
    )
  }

  return new GameApiError(
    '未知错误',
    ErrorType.UNKNOWN_ERROR,
    { originalError: error.message }
  )
}

export const gameApi = {
  async startGame(playerName) {
    try {
      const response = await api.post('/game/start', { playerName })
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async enterJudgePhase(sessionCode) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post(`/game/judge-phase/${sessionCode}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async submitAnswers(sessionCode, answers) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post('/game/submit', {
        sessionCode,
        answers: answers.map(answer => ({
          index: answer.index,
          userAnswer: answer.userAnswer
        }))
      })
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async getLeaderboard(limit = 10) {
    try {
      const response = await api.get(`/leaderboard?limit=${limit}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async startNewRoundGame(playerName) {
    try {
      const response = await api.post('/game/round/start', { playerName })
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async startNextRound(sessionCode) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post(`/game/round/next/${sessionCode}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async enterRoundJudgePhase(sessionCode) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post(`/game/round/judge-phase/${sessionCode}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async submitRoundAnswers(sessionCode, answers, retroUserAnswer = null) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post('/game/round/submit', {
        sessionCode,
        answers: answers.map(answer => ({
          index: answer.index,
          userAnswer: answer.userAnswer,
          userFakeAnswer: answer.userFakeAnswer
        })),
        retroUserAnswer
      })
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async useHint(sessionCode, hintType) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post(`/game/round/hint/${sessionCode}?hintType=${hintType}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  },

  async retryCurrentRound(sessionCode) {
    if (!sessionCode || sessionCode.trim() === '') {
      throw new GameApiError(
        '游戏会话已失效，请重新开始',
        ErrorType.SESSION_INVALID
      )
    }

    try {
      const response = await api.post(`/game/round/retry/${sessionCode}`)
      return response.data
    } catch (error) {
      throw handleApiError(error)
    }
  }
}

export default gameApi
