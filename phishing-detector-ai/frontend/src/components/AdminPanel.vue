<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ShieldCheck, ShieldAlert, BarChart3, Database, Cpu, Trash2, RefreshCw, KeyRound, Check, X } from 'lucide-vue-next'

const stats = ref({
  totalScans: 0,
  totalThreats: 0,
  urlScansCount: 0,
  emailScansCount: 0,
  averageRiskScore: 0,
  threatDetectionRate: 0
})

const health = ref({
  database: 'LOADING',
  aiService: 'LOADING',
  aiServiceUrl: '',
  databaseError: '',
  aiServiceError: ''
})

const isLoading = ref(false)
const isClearing = ref(false)
const notification = ref<{ text: string, type: 'success' | 'error' } | null>(null)

const fetchAdminData = async () => {
  isLoading.value = true
  try {
    const [statsRes, healthRes] = await Promise.all([
      axios.get('/api/scan/stats'),
      axios.get('/api/admin/health')
    ])
    stats.value = statsRes.data
    health.value = healthRes.data
  } catch (error) {
    console.error('Failed to load admin panel details', error)
    notification.value = { text: 'Failed to synchronize administration services.', type: 'error' }
  } finally {
    isLoading.value = false
  }
}

const handleClearHistory = async () => {
  if (!confirm('Are you absolutely sure you want to purge all security audit records? This action is irreversible.')) {
    return
  }

  isClearing.value = true
  try {
    await axios.delete('/api/admin/history/clear')
    notification.value = { text: 'Security log history has been successfully purged.', type: 'success' }
    await fetchAdminData()
  } catch (error) {
    console.error(error)
    notification.value = { text: 'Purge operation failed.', type: 'error' }
  } finally {
    isClearing.value = false
  }
}

onMounted(() => {
  fetchAdminData()
})
</script>

<template>
  <div class="admin-panel-layout">
    <!-- Success/Error Notifications -->
    <div v-if="notification" class="notification-alert" :class="notification.type">
      <span>{{ notification.text }}</span>
      <button @click="notification = null" class="close-alert-btn">
        <X :size="14" />
      </button>
    </div>

    <!-- Top KPI Cards -->
    <div class="kpi-grid">
      <div class="glass-card kpi-card">
        <div class="kpi-icon total">
          <BarChart3 :size="20" />
        </div>
        <div class="kpi-details">
          <span class="label">Total Scans Audited</span>
          <h3 class="value">{{ stats.totalScans }}</h3>
        </div>
      </div>

      <div class="glass-card kpi-card">
        <div class="kpi-icon threats">
          <ShieldAlert :size="20" />
        </div>
        <div class="kpi-details">
          <span class="label">Threats Logged</span>
          <h3 class="value text-high">{{ stats.totalThreats }}</h3>
        </div>
      </div>

      <div class="glass-card kpi-card">
        <div class="kpi-icon rate">
          <ShieldCheck :size="20" />
        </div>
        <div class="kpi-details">
          <span class="label">Detection Ratio</span>
          <h3 class="value text-primary">{{ stats.threatDetectionRate }}%</h3>
        </div>
      </div>
    </div>

    <!-- Split view for metrics and health -->
    <div class="admin-grid">
      <!-- System Health Diagnostics -->
      <div class="glass-card system-health-card">
        <div class="section-title-row">
          <h4>System Health Audit</h4>
          <button @click="fetchAdminData" class="refresh-btn" :disabled="isLoading">
            <RefreshCw :size="14" :class="{ spinning: isLoading }" />
          </button>
        </div>

        <div class="health-indicators">
          <!-- Database -->
          <div class="health-row">
            <div class="health-info">
              <Database :size="18" />
              <div>
                <span class="node-name">PostgreSQL Database</span>
                <span class="node-sub">Scan Logging & Analytics Store</span>
              </div>
            </div>
            <span class="health-status" :class="health.database.toLowerCase()">
              <Check v-if="health.database === 'UP'" :size="14" />
              <X v-else :size="14" />
              {{ health.database }}
            </span>
          </div>

          <!-- AI Model -->
          <div class="health-row">
            <div class="health-info">
              <Cpu :size="18" />
              <div>
                <span class="node-name">AI Inference Engine (Python)</span>
                <span class="node-sub">{{ health.aiServiceUrl || 'ai-service:8000' }}</span>
              </div>
            </div>
            <span class="health-status" :class="health.aiService.toLowerCase()">
              <Check v-if="health.aiService === 'UP'" :size="14" />
              <X v-else :size="14" />
              {{ health.aiService }}
            </span>
          </div>
        </div>

        <div class="actions-section">
          <h5>Database Maintenance</h5>
          <button 
            @click="handleClearHistory" 
            class="btn btn-danger clear-btn"
            :disabled="isClearing || stats.totalScans === 0"
          >
            <Trash2 :size="16" />
            Purge Analysis Logs
          </button>
        </div>
      </div>

      <!-- Scan Statistics Visual -->
      <div class="glass-card statistics-card">
        <h4>Scan Type Breakdown</h4>
        <div class="breakdown-wrapper">
          <div class="breakdown-bars" v-if="stats.totalScans > 0">
            <!-- URL scans percentage bar -->
            <div class="bar-group">
              <div class="bar-labels">
                <span>URL Analyses</span>
                <span>{{ stats.urlScansCount }} ({{ Math.round((stats.urlScansCount/stats.totalScans)*100) }}%)</span>
              </div>
              <div class="bar-track">
                <div class="bar-fill url-fill" :style="{ width: ((stats.urlScansCount/stats.totalScans)*100) + '%' }"></div>
              </div>
            </div>

            <!-- Email text scans percentage bar -->
            <div class="bar-group">
              <div class="bar-labels">
                <span>Email Text Analyses</span>
                <span>{{ stats.emailScansCount }} ({{ Math.round((stats.emailScansCount/stats.totalScans)*100) }}%)</span>
              </div>
              <div class="bar-track">
                <div class="bar-fill email-fill" :style="{ width: ((stats.emailScansCount/stats.totalScans)*100) + '%' }"></div>
              </div>
            </div>

            <div class="stat-indicator">
              <span class="label">Average Risk Index</span>
              <div class="average-gauge-bar">
                <div class="gauge-marker" :style="{ left: stats.averageRiskScore + '%' }"></div>
                <div class="gauge-scale"></div>
              </div>
              <div class="scale-labels">
                <span>LOW (0%)</span>
                <span>AVG: {{ stats.averageRiskScore }}%</span>
                <span>HIGH (100%)</span>
              </div>
            </div>
          </div>

          <div v-else class="empty-stats">
            <BarChart3 :size="32" class="empty-icon" />
            <p>Perform a scan analysis to populate graphical audit charts.</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-panel-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.notification-alert {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 0.9rem;
  font-weight: 500;
  animation: fadeIn 0.3s ease;
}

.notification-alert.success {
  background-color: var(--risk-low-bg);
  border: 1px solid var(--risk-low);
  color: var(--risk-low);
}

.notification-alert.error {
  background-color: var(--risk-high-bg);
  border: 1px solid var(--risk-high);
  color: var(--risk-high);
}

.close-alert-btn {
  background: transparent;
  border: none;
  color: inherit;
  cursor: pointer;
  display: flex;
  align-items: center;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.kpi-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

@media (min-width: 640px) {
  .kpi-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

.kpi-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.kpi-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 10px;
}

.kpi-icon.total {
  background-color: hsla(217, 91%, 60%, 0.15);
  color: var(--color-primary);
}

.kpi-icon.threats {
  background-color: hsla(350, 89%, 60%, 0.15);
  color: var(--risk-high);
}

.kpi-icon.rate {
  background-color: hsla(142, 76%, 45%, 0.15);
  color: var(--risk-low);
}

.kpi-details .label {
  font-size: 0.8rem;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.kpi-details .value {
  font-size: 1.6rem;
  font-weight: 800;
  margin-top: 2px;
}

.admin-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

@media (min-width: 768px) {
  .admin-grid {
    grid-template-columns: 1.2fr 1fr;
  }
}

.section-title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.refresh-btn {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: var(--transition-smooth);
}

.refresh-btn:hover {
  background-color: var(--bg-card-hover);
  color: var(--color-text-primary);
}

.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.health-indicators {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.health-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  background-color: hsla(223, 47%, 6%, 0.4);
  border: 1px solid var(--color-border);
  border-radius: 10px;
}

.health-info {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--color-text-secondary);
}

.node-name {
  display: block;
  font-size: 0.88rem;
  font-weight: 600;
  color: var(--color-text-primary);
}

.node-sub {
  font-size: 0.72rem;
  color: var(--color-text-secondary);
  font-family: monospace;
}

.health-status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 0.75rem;
  font-weight: 700;
  padding: 4px 8px;
  border-radius: 6px;
}

.health-status.up {
  background-color: var(--risk-low-bg);
  color: var(--risk-low);
}

.health-status.down {
  background-color: var(--risk-high-bg);
  color: var(--risk-high);
}

.health-status.loading {
  background-color: hsla(223, 47%, 14%, 0.6);
  color: var(--color-text-secondary);
}

.actions-section {
  margin-top: 24px;
  border-top: 1px solid var(--color-border);
  padding-top: 16px;
}

.actions-section h5 {
  font-size: 0.85rem;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
}

.clear-btn {
  font-size: 0.85rem;
  padding: 10px 16px;
}

/* Statistics Visuals */
.statistics-card h4 {
  margin-bottom: 20px;
}

.breakdown-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.breakdown-bars {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.bar-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.bar-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.bar-labels span:first-child {
  color: var(--color-text-primary);
  font-weight: 600;
}

.bar-track {
  height: 8px;
  background-color: hsla(223, 47%, 5%, 0.8);
  border-radius: 4px;
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.8s ease-in-out;
}

.url-fill {
  background: linear-gradient(90deg, var(--color-primary), #60a5fa);
}

.email-fill {
  background: linear-gradient(90deg, #a78bfa, #c084fc);
}

/* Average Risk index marker bar */
.stat-indicator {
  margin-top: 12px;
  border-top: 1px solid var(--color-border);
  padding-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-indicator .label {
  font-size: 0.85rem;
  font-weight: 600;
}

.average-gauge-bar {
  position: relative;
  height: 8px;
  margin-top: 8px;
}

.gauge-scale {
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, var(--risk-low), var(--risk-medium), var(--risk-high));
  border-radius: 4px;
}

.gauge-marker {
  position: absolute;
  top: -6px;
  width: 4px;
  height: 20px;
  background-color: white;
  border-radius: 2px;
  box-shadow: 0 0 8px rgba(255, 255, 255, 0.8);
  transition: left 0.8s ease-in-out;
}

.scale-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.72rem;
  color: var(--color-text-secondary);
  font-weight: 600;
}

.empty-stats {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: var(--color-text-secondary);
  gap: 8px;
  flex-grow: 1;
}

.empty-icon {
  opacity: 0.3;
}

.empty-stats p {
  font-size: 0.88rem;
}
</style>
