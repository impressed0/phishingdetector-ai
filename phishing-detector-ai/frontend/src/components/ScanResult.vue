<script setup lang="ts">
import { computed } from 'vue'
import { AlertTriangle, CheckCircle, ShieldAlert, Globe, ListFilter, HelpCircle } from 'lucide-vue-next'

const props = defineProps<{
  result: {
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
  }
}>()

const riskColorClass = computed(() => {
  if (props.result.riskLevel === 'HIGH') return 'risk-high'
  if (props.result.riskLevel === 'MEDIUM') return 'risk-medium'
  return 'risk-low'
})

const alertIcon = computed(() => {
  if (props.result.riskLevel === 'HIGH') return ShieldAlert
  if (props.result.riskLevel === 'MEDIUM') return AlertTriangle
  return CheckCircle
})

// Highlight suspicious words in the input text/url
const highlightedContent = computed(() => {
  const content = props.result.inputContent
  if (!props.result.suspiciousWords) return content

  const words = props.result.suspiciousWords.split(',').map(w => w.trim()).filter(Boolean)
  if (words.length === 0) return content

  // Escape special regex chars
  const escapedWords = words.map(w => w.replace(/[-\/\\^$*+?.()|[\]{}]/g, '\\$&'))
  const regex = new RegExp(`\\b(${escapedWords.join('|')})\\b`, 'gi')
  
  return content.replace(regex, '<mark class="highlighted-word">$1</mark>')
})

// Parse the reasons separated by semicolon
const parsedReasons = computed(() => {
  if (!props.result.reasons) return []
  return props.result.reasons.split(';').map(r => r.trim()).filter(Boolean)
})

// Gauge properties
const strokeDashoffset = computed(() => {
  const radius = 50
  const circumference = 2 * Math.PI * radius // ~314.16
  const scorePercent = props.result.riskScore / 100
  return circumference - (scorePercent * circumference)
})
</script>

<template>
  <div class="glass-card result-container">
    <div class="result-header">
      <div class="header-title">
        <h3>Audit Summary</h3>
        <p>Analysis compiled at {{ new Date(result.createdAt).toLocaleTimeString() }}</p>
      </div>
      <span class="badge" :class="'badge-' + result.riskLevel.toLowerCase()">
        <component :is="alertIcon" :size="14" />
        {{ result.riskLevel }} RISK
      </span>
    </div>

    <div class="result-content-layout">
      <!-- Risk Dial Gauge -->
      <div class="dial-column">
        <div class="gauge-wrapper">
          <svg class="gauge" viewBox="0 0 120 120">
            <!-- Background circle -->
            <circle class="gauge-bg" cx="60" cy="60" r="50" />
            <!-- Glowing foreground path -->
            <circle 
              class="gauge-val" 
              :class="riskColorClass" 
              cx="60" 
              cy="60" 
              r="50" 
              :stroke-dasharray="314.16" 
              :stroke-dashoffset="strokeDashoffset" 
            />
          </svg>
          <div class="gauge-text">
            <span class="gauge-num" :class="riskColorClass">{{ result.riskScore }}%</span>
            <span class="gauge-label">RISK SCORE</span>
          </div>
        </div>
      </div>

      <!-- Findings Breakdown -->
      <div class="findings-column">
        <div class="findings-section" v-if="result.inputType === 'URL'">
          <h4 class="section-title">
            <Globe :size="16" />
            Domain Reputation
          </h4>
          <div class="domain-info-card">
            <div class="domain-row">
              <span class="label">Target Domain:</span>
              <span class="value font-mono">{{ result.domainName }}</span>
            </div>
            <div class="domain-row">
              <span class="label">Security Rating:</span>
              <span class="badge" :class="'badge-' + (result.domainRisk === 'SAFE' ? 'low' : result.domainRisk === 'SUSPICIOUS' ? 'medium' : 'high')">
                {{ result.domainRisk }}
              </span>
            </div>
          </div>
        </div>

        <div class="findings-section">
          <h4 class="section-title">
            <ListFilter :size="16" />
            Threat Diagnostics
          </h4>
          <ul class="reasons-list" v-if="parsedReasons.length > 0">
            <li v-for="(reason, index) in parsedReasons" :key="index" class="reason-item">
              <span class="bullet" :class="riskColorClass"></span>
              <span>{{ reason }}</span>
            </li>
          </ul>
          <p v-else class="empty-state">No critical threat indicators detected.</p>
        </div>

        <div class="findings-section" v-if="result.suspiciousWords">
          <h4 class="section-title">
            <AlertTriangle :size="16" />
            Suspicious Keywords Match
          </h4>
          <div class="keywords-list">
            <span v-for="word in result.suspiciousWords.split(',')" :key="word" class="keyword-pill">
              {{ word.trim() }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <!-- Highlighted Text Section -->
    <div class="source-code-section">
      <h4 class="section-title">Inspected Source (Highlighted Warnings)</h4>
      <div class="inspected-content font-mono" v-html="highlightedContent"></div>
    </div>
  </div>
</template>

<style scoped>
.result-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  position: relative;
  overflow: hidden;
}

.result-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
}

.result-container:has(.risk-high)::before {
  background: var(--risk-high);
  box-shadow: 0 0 10px var(--risk-high);
}

.result-container:has(.risk-medium)::before {
  background: var(--risk-medium);
  box-shadow: 0 0 10px var(--risk-medium);
}

.result-container:has(.risk-low)::before {
  background: var(--risk-low);
  box-shadow: 0 0 10px var(--risk-low);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  border-bottom: 1px solid var(--color-border);
  padding-bottom: 16px;
}

.header-title h3 {
  font-size: 1.25rem;
  margin-bottom: 4px;
}

.result-content-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  align-items: center;
}

@media (min-width: 640px) {
  .result-content-layout {
    grid-template-columns: 180px 1fr;
  }
}

/* Dial Gauge Styling */
.dial-column {
  display: flex;
  justify-content: center;
}

.gauge-wrapper {
  position: relative;
  width: 140px;
  height: 140px;
}

.gauge {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.gauge-bg {
  fill: none;
  stroke: hsla(223, 47%, 14%, 0.6);
  stroke-width: 8;
}

.gauge-val {
  fill: none;
  stroke-width: 8;
  stroke-linecap: round;
  transition: stroke-dashoffset 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.gauge-val.risk-low {
  stroke: var(--risk-low);
  filter: drop-shadow(0 0 3px var(--risk-low));
}

.gauge-val.risk-medium {
  stroke: var(--risk-medium);
  filter: drop-shadow(0 0 3px var(--risk-medium));
}

.gauge-val.risk-high {
  stroke: var(--risk-high);
  filter: drop-shadow(0 0 3px var(--risk-high));
}

.gauge-text {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.gauge-num {
  font-size: 1.6rem;
  font-weight: 800;
}

.gauge-label {
  font-size: 0.65rem;
  font-weight: 700;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

/* Color definitions for text */
.risk-low { color: var(--risk-low); }
.risk-medium { color: var(--risk-medium); }
.risk-high { color: var(--risk-high); }

/* Findings Column */
.findings-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.findings-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.section-title {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--color-text-secondary);
}

.domain-info-card {
  background-color: hsla(223, 47%, 5%, 0.4);
  border: 1px solid var(--color-border);
  border-radius: 10px;
  padding: 10px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.domain-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.85rem;
}

.domain-row .label {
  color: var(--color-text-secondary);
}

.font-mono {
  font-family: monospace;
}

.reasons-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.reason-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 0.88rem;
  line-height: 1.4;
}

.bullet {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

.bullet.risk-low { background-color: var(--risk-low); }
.bullet.risk-medium { background-color: var(--risk-medium); }
.bullet.risk-high { background-color: var(--risk-high); }

.empty-state {
  font-size: 0.85rem;
  font-style: italic;
}

.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.keyword-pill {
  background: hsla(350, 89%, 60%, 0.1);
  color: var(--risk-high);
  border: 1px solid hsla(350, 89%, 60%, 0.25);
  font-size: 0.75rem;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
  text-transform: lowercase;
}

/* Source Code Section */
.source-code-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  border-top: 1px solid var(--color-border);
  padding-top: 16px;
}

.inspected-content {
  background-color: hsla(223, 47%, 4%, 0.8);
  border: 1px solid var(--color-border);
  border-radius: 10px;
  padding: 14px;
  font-size: 0.85rem;
  max-height: 200px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
  line-height: 1.5;
}

:deep(.highlighted-word) {
  background-color: var(--risk-high-bg);
  color: var(--risk-high);
  border-bottom: 2px solid var(--risk-high);
  padding: 0 2px;
  border-radius: 2px;
  font-weight: 600;
}
</style>
