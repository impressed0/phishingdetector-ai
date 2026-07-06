<script setup lang="ts">
import { ref } from 'vue'
import axios from 'axios'
import { Shield, Link2, Mail, ShieldAlert, Loader } from 'lucide-vue-next'

const emit = defineEmits<{
  (e: 'scan-started'): void
  (e: 'scan-completed', result: any): void
  (e: 'scan-error', message: string): void
}>()

const activeTab = ref<'url' | 'email'>('url')
const inputContent = ref('')
const isLoading = ref(false)
const progress = ref(0)
let progressInterval: number | undefined

const startProgress = () => {
  progress.value = 0
  progressInterval = window.setInterval(() => {
    if (progress.value < 90) {
      progress.value += Math.floor(Math.random() * 15) + 5
    }
  }, 150)
}

const stopProgress = () => {
  if (progressInterval) {
    clearInterval(progressInterval)
  }
  progress.value = 100
}

const handleScan = async () => {
  if (!inputContent.value.trim()) return

  isLoading.value = true
  emit('scan-started')
  startProgress()

  try {
    // API endpoint is proxied via Vite config in dev mode
    const response = await axios.post('/api/scan', {
      content: inputContent.value,
      type: activeTab.value.toUpperCase()
    })

    stopProgress()
    // Small delay to let progress reach 100% and look nice
    setTimeout(() => {
      emit('scan-completed', response.data)
      isLoading.value = false
    }, 300)

  } catch (error: any) {
    stopProgress()
    isLoading.value = false
    const errMsg = error.response?.data?.message || 'Error occurred while contacting the detection backend.'
    emit('scan-error', errMsg)
  }
}

const switchTab = (tab: 'url' | 'email') => {
  if (isLoading.value) return
  activeTab.value = tab
  inputContent.value = ''
}
</script>

<template>
  <div class="glass-card scan-form-container">
    <div class="tabs-header">
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'url' }" 
        @click="switchTab('url')"
      >
        <Link2 :size="18" />
        Analyze URL
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'email' }" 
        @click="switchTab('email')"
      >
        <Mail :size="18" />
        Analyze Email Text
      </button>
    </div>

    <form @submit.prevent="handleScan" class="scan-form">
      <div class="form-group">
        <label class="form-label">
          <span v-if="activeTab === 'url'">Paste link or domain name to inspect:</span>
          <span v-else>Paste the raw email header & body text to inspect:</span>
        </label>
        
        <div class="input-wrapper">
          <textarea
            v-if="activeTab === 'email'"
            v-model="inputContent"
            class="form-control text-area-input"
            rows="6"
            placeholder="Subject: Urgent account verification required!..."
            required
            :disabled="isLoading"
          ></textarea>
          
          <input
            v-else
            v-model="inputContent"
            type="text"
            class="form-control text-input"
            placeholder="e.g. http://paypal-security-signin.com/update"
            required
            :disabled="isLoading"
          />
        </div>
      </div>

      <button 
        type="submit" 
        class="btn btn-primary submit-btn" 
        :disabled="isLoading || !inputContent.trim()"
      >
        <Loader v-if="isLoading" class="spinner" :size="20" />
        <Shield v-else :size="20" />
        <span>{{ isLoading ? 'Analyzing Threats...' : 'Scan for Phishing' }}</span>
      </button>

      <!-- Progress bar visual effect -->
      <div v-if="isLoading" class="progress-bar-container">
        <div class="progress-bar" :style="{ width: progress + '%' }"></div>
        <div class="progress-status">Running heuristic audit & ML analysis ({{ progress }}%)</div>
      </div>
    </form>
  </div>
</template>

<style scoped>
.scan-form-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tabs-header {
  display: flex;
  background-color: hsla(223, 47%, 5%, 0.6);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  padding: 4px;
}

.tab-btn {
  flex: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border-radius: 8px;
  border: none;
  background: transparent;
  color: var(--color-text-secondary);
  font-family: var(--font-sans);
  font-weight: 600;
  font-size: 0.95rem;
  cursor: pointer;
  transition: var(--transition-smooth);
}

.tab-btn:hover:not(.active) {
  color: var(--color-text-primary);
  background-color: hsla(223, 47%, 12%, 0.4);
}

.tab-btn.active {
  color: var(--color-text-primary);
  background-color: var(--bg-card);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  border: 1px solid var(--color-border);
}

.scan-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.text-area-input {
  resize: vertical;
  min-height: 120px;
  font-family: monospace;
  font-size: 0.9rem;
}

.text-input {
  font-size: 1.05rem;
}

.submit-btn {
  width: 100%;
  padding: 14px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.progress-bar-container {
  margin-top: 8px;
  background: hsla(223, 47%, 5%, 0.8);
  border-radius: 6px;
  height: 24px;
  position: relative;
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.progress-bar {
  background: linear-gradient(90deg, var(--color-primary), #60a5fa);
  height: 100%;
  transition: width 0.2s ease-out;
}

.progress-status {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 600;
  color: var(--color-text-primary);
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.8);
}
</style>
