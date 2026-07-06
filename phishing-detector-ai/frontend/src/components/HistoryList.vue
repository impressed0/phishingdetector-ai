<script setup lang="ts">
import { ref, computed } from 'vue'
import { Search, ShieldAlert, AlertTriangle, CheckCircle, Clock, Link2, Mail, ExternalLink } from 'lucide-vue-next'

const props = defineProps<{
  history: Array<{
    id: number
    inputType: string
    inputContent: string
    riskScore: number
    riskLevel: string
    suspiciousWords: string
    domainName: string | null
    domainRisk: string | null
    reasons: string
    createdAt: string
  }>
}>()

const emit = defineEmits<{
  (e: 'select-record', record: any): void
}>()

const searchQuery = ref('')
const typeFilter = ref<string>('ALL')
const riskFilter = ref<string>('ALL')

const filteredHistory = computed(() => {
  return props.history.filter(item => {
    // 1. Search Query
    const matchesSearch = item.inputContent.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      (item.domainName && item.domainName.toLowerCase().includes(searchQuery.value.toLowerCase()))

    // 2. Type Filter
    const matchesType = typeFilter.value === 'ALL' || item.inputType === typeFilter.value

    // 3. Risk Filter
    const matchesRisk = riskFilter.value === 'ALL' || item.riskLevel === riskFilter.value

    return matchesSearch && matchesType && matchesRisk
  })
})

const getRiskIcon = (level: string) => {
  if (level === 'HIGH') return ShieldAlert
  if (level === 'MEDIUM') return AlertTriangle
  return CheckCircle
}

const getRiskClass = (level: string) => {
  return 'text-' + level.toLowerCase()
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

const truncateContent = (text: string) => {
  if (text.length > 50) {
    return text.substring(0, 47) + '...'
  }
  return text
}
</script>

<template>
  <div class="glass-card history-container">
    <div class="history-header">
      <h3>Audit Logs</h3>
      <span class="count-badge">{{ filteredHistory.length }} Records</span>
    </div>

    <!-- Filters Block -->
    <div class="filters-block">
      <div class="search-wrapper">
        <Search class="search-icon" :size="16" />
        <input 
          v-model="searchQuery" 
          type="text" 
          class="form-control search-input" 
          placeholder="Search logs..." 
        />
      </div>

      <div class="selects-row">
        <select v-model="typeFilter" class="form-control filter-select">
          <option value="ALL">All Types</option>
          <option value="URL">URL Only</option>
          <option value="EMAIL">Email Only</option>
        </select>

        <select v-model="riskFilter" class="form-control filter-select">
          <option value="ALL">All Risks</option>
          <option value="HIGH">High Risk</option>
          <option value="MEDIUM">Medium Risk</option>
          <option value="LOW">Low Risk</option>
        </select>
      </div>
    </div>

    <!-- List -->
    <div class="logs-list-wrapper">
      <ul class="logs-list" v-if="filteredHistory.length > 0">
        <li 
          v-for="item in filteredHistory" 
          :key="item.id" 
          class="log-item"
          @click="emit('select-record', item)"
        >
          <div class="log-item-left">
            <span class="type-icon-wrapper" :class="item.inputType.toLowerCase()">
              <Link2 v-if="item.inputType === 'URL'" :size="14" />
              <Mail v-else :size="14" />
            </span>
            <div class="log-details">
              <span class="log-preview font-mono">{{ truncateContent(item.inputContent) }}</span>
              <div class="log-meta">
                <Clock :size="11" />
                <span>{{ formatDate(item.createdAt) }}</span>
              </div>
            </div>
          </div>

          <div class="log-item-right">
            <span class="score-display" :class="getRiskClass(item.riskLevel)">
              {{ item.riskScore }}%
            </span>
            <span class="badge" :class="'badge-' + item.riskLevel.toLowerCase()">
              {{ item.riskLevel }}
            </span>
          </div>
        </li>
      </ul>

      <div v-else class="empty-logs">
        <Clock :size="32" class="empty-icon" />
        <p>No matching scan records found.</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.history-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid var(--color-border);
  padding-bottom: 12px;
}

.history-header h3 {
  font-size: 1.1rem;
}

.count-badge {
  font-size: 0.75rem;
  font-weight: 600;
  padding: 2px 8px;
  background-color: hsla(217, 91%, 60%, 0.1);
  color: var(--color-primary);
  border: 1px solid var(--color-border);
  border-radius: 20px;
}

.filters-block {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.search-wrapper {
  position: relative;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-secondary);
}

.search-input {
  padding-left: 36px;
  font-size: 0.88rem;
  padding-top: 10px;
  padding-bottom: 10px;
}

.selects-row {
  display: flex;
  gap: 10px;
}

.filter-select {
  flex: 1;
  font-size: 0.82rem;
  padding: 8px 10px;
  background-image: none; /* remove default arrow styling if custom needed */
}

.logs-list-wrapper {
  overflow-y: auto;
  max-height: 400px;
  flex-grow: 1;
}

.logs-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.log-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background-color: hsla(223, 47%, 6%, 0.4);
  border: 1px solid var(--color-border);
  border-radius: 10px;
  cursor: pointer;
  transition: var(--transition-smooth);
}

.log-item:hover {
  background-color: var(--bg-card-hover);
  border-color: var(--color-primary);
  transform: translateX(4px);
}

.log-item-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  flex-grow: 1;
}

.type-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  flex-shrink: 0;
}

.type-icon-wrapper.url {
  background-color: hsla(217, 91%, 60%, 0.15);
  color: var(--color-primary);
}

.type-icon-wrapper.email {
  background-color: hsla(271, 91%, 65%, 0.15);
  color: #a78bfa;
}

.log-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.log-preview {
  font-size: 0.82rem;
  font-weight: 500;
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.log-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 0.72rem;
  color: var(--color-text-secondary);
}

.log-item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
  margin-left: 12px;
}

.score-display {
  font-size: 0.95rem;
  font-weight: 700;
}

.text-low { color: var(--risk-low); }
.text-medium { color: var(--risk-medium); }
.text-high { color: var(--risk-high); }

.empty-logs {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
  color: var(--color-text-secondary);
  gap: 8px;
}

.empty-icon {
  opacity: 0.3;
}

.empty-logs p {
  font-size: 0.88rem;
}
</style>
