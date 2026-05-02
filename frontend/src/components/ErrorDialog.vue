<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="visible" class="error-dialog-overlay" @click="handleOverlayClick">
        <div class="error-dialog card" @click.stop>
          <div class="error-icon">
            <svg v-if="isNetworkError" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M23 6l-9.5 9.5-5-5L1 18"/>
              <path d="M17 6h6v6"/>
            </svg>
            <svg v-else-if="isSessionInvalid" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
          </div>
          
          <h3 class="error-title">{{ title }}</h3>
          
          <p class="error-message">{{ error?.message || '发生未知错误' }}</p>
          
          <div v-if="error?.details && showDetails" class="error-details">
            <details>
              <summary>详细信息</summary>
              <pre>{{ formatDetails(error.details) }}</pre>
            </details>
          </div>
          
          <div class="error-actions">
            <button 
              v-if="error?.canRetry"
              class="btn btn-primary"
              @click="handleRetry"
              :disabled="loading"
            >
              <span v-if="loading">重试中...</span>
              <span v-else>重试</span>
            </button>
            <button 
              class="btn"
              :class="error?.canRetry ? '' : 'btn-primary'"
              @click="handleRestart"
            >
              重新开始
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '../stores/game'
import { ErrorType } from '../api/game'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  error: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  },
  showDetails: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['retry', 'restart', 'close'])

const gameStore = useGameStore()

const isNetworkError = computed(() => {
  return props.error?.type === ErrorType.NETWORK_ERROR
})

const isSessionInvalid = computed(() => {
  return props.error?.type === ErrorType.SESSION_INVALID
})

const title = computed(() => {
  if (isNetworkError.value) {
    return '网络连接失败'
  }
  if (isSessionInvalid.value) {
    return '会话已失效'
  }
  return '出错了'
})

function formatDetails(details) {
  if (!details) return ''
  if (typeof details === 'string') return details
  try {
    return JSON.stringify(details, null, 2)
  } catch {
    return String(details)
  }
}

function handleOverlayClick() {
}

function handleRetry() {
  emit('retry')
}

function handleRestart() {
  emit('restart')
  emit('close')
}
</script>

<style scoped>
.error-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.error-dialog {
  max-width: 450px;
  width: 100%;
  text-align: center;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.error-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.1);
  color: var(--error-color);
}

.error-icon svg {
  width: 32px;
  height: 32px;
}

.error-title {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.error-message {
  font-size: 1rem;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 20px;
}

.error-details {
  text-align: left;
  margin-bottom: 20px;
}

.error-details details {
  background: var(--bg-color);
  border-radius: 8px;
  padding: 12px;
}

.error-details summary {
  cursor: pointer;
  color: var(--text-secondary);
  font-size: 14px;
  user-select: none;
}

.error-details summary:hover {
  color: var(--text-primary);
}

.error-details pre {
  margin-top: 12px;
  padding: 12px;
  background: var(--card-bg);
  border-radius: 6px;
  font-size: 12px;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-all;
  color: var(--text-secondary);
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.error-actions .btn {
  min-width: 120px;
}

.error-actions .btn:not(.btn-primary) {
  background: var(--card-border);
  color: var(--text-primary);
}

.error-actions .btn:not(.btn-primary):hover {
  background: #475569;
}
</style>
