import axios from 'axios'

const API_BASE_URL = '/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const gameApi = {
  async startGame(playerName) {
    const response = await api.post('/game/start', { playerName })
    return response.data
  },

  async enterJudgePhase(sessionCode) {
    const response = await api.post(`/game/judge-phase/${sessionCode}`)
    return response.data
  },

  async submitAnswers(sessionCode, answers) {
    const response = await api.post('/game/submit', {
      sessionCode,
      answers: answers.map(answer => ({
        index: answer.index,
        userAnswer: answer.userAnswer
      }))
    })
    return response.data
  },

  async getLeaderboard(limit = 10) {
    const response = await api.get(`/leaderboard?limit=${limit}`)
    return response.data
  }
}

export default gameApi
