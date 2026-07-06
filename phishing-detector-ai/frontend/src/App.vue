<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { Shield, Eye, ShieldAlert, AlertTriangle, KeyRound, Wrench, Menu, X } from 'lucide-vue-next'
import ScanForm from './components/ScanForm.vue'
import ScanResult from './components/ScanResult.vue'
import HistoryList from './components/HistoryList.vue'
import AdminPanel from './components/AdminPanel.vue'

const activeView = ref<'scanner' | 'admin'>('scanner')
const history = ref<any[]>([])
const activeScanResult = ref<any | null>(null)
const errorToast = ref<string | null>(null)
const isMobileMenuOpen = ref(false)

const fetchHistory = async () => {
  try {
    const response = await axios.get('/api/scan/history')
    history.value = response.data
  } catch (error) {
    console.error('Failed to retrieve history logs', error)
  }
}

const showToast = (message: string) => {
  errorToast.value = message
  setTimeout(() => {
    errorToast.value = null
  }, 4000)
}

const handleScanCompleted = (result: any) => {
  activeScanResult.value = result
  fetchHistory() // Reload history to include new scan
}

const handleScanError = (message: string) => {
  showToast(message)
}

const handleSelectRecord = (record: any) => {
  activeScanResult.value = record
  activeView.value = 'scanner' // Switch to scanner view to show result
}

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

const setView = (view: 'scanner' | 'admin') => {
  activeView.value = view
  isMobileMenuOpen.value = false
}

onMounted(() => {
  fetchHistory()
})
</script>

<template>
  <!-- Error Toast -->
  <div v-if="errorToast" class="toast-error">
    <ShieldAlert :size="18" />
    <span>{{ errorToast }}</span>
  </div>

  <!-- Header Navigation -->
  <header class="navbar">
    <div class="container nav-container">
      <div class="logo" @click="setView('scanner')">
        <Shield class="logo-icon" :size="24" />
        <h2>PHISHING<span>DETECTOR</span><span class="ai-badge">AI</span></h2>
      </div>

      <nav class="nav-links" :class="{ open: isMobileMenuOpen }">
        <button 
          class="nav-link" 
          :class="{ active: activeView === 'scanner' }" 
          @click="setView('scanner')"
        >
          <Eye :size="16" />
          Audit Scanner
        </button>
        <button 
          class="nav-link" 
          :class="{ active: activeView === 'admin' }" 
          @click="setView('admin')"
        >
          <Wrench :size="16" />
          Admin Panel
        </button>
      </nav>

      <button class="mobile-menu-btn" @click="toggleMobileMenu">
        <Menu v-if="!isMobileMenuOpen" :size="20" />
        <X v-else :size="20" />
      </button>
    </div>
  </header>

  <!-- Main Workspace -->
  <main class="main-content">
    <div class="container">
      
      <!-- SCANNER WORKSPACE -->
      <div v-if="activeView === 'scanner'" class="scanner-layout">
        <div class="form-result-column">
          <ScanForm 
            @scan-started="activeScanResult = null"
            @scan-completed="handleScanCompleted"
            @scan-error="handleScanError"
          />

          <!-- Active Scan Result details -->
          <div v-if="activeScanResult" class="result-mount-point animate-fade-in">
            <ScanResult :result="activeScanResult" />
          </div>
        </div>

        <div class="history-column">
          <HistoryList 
            :history="history" 
            @select-record="handleSelectRecord" 
          />
        </div>
      </div>

      <!-- ADMIN DASHBOARD WORKSPACE -->
      <div v-else-if="activeView === 'admin'" class="admin-layout animate-fade-in">
        <div class="admin-header-row">
          <div>
            <h3>Security System Dashboard</h3>
            <p>Real-time threat intelligence counters and infrastructure health.</p>
          </div>
        </div>
        <AdminPanel />
      </div>

    </div>
  </main>

  <!-- System Footer -->
  <footer class="footer">
    <div class="container footer-container">
      <p>© 2026 Phishing Detector AI. Engineered for Academic Diploma Defense.</p>
      <div class="footer-status">
        <span class="status-dot"></span>
        <span>Threat intelligence nodes operational</span>
      </div>
    </div>
  </footer>
</template>

<style>
/* Reset and Nav bar styling */
.navbar {
  background-color: hsla(224, 71%, 4%, 0.8);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
}

.nav-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.logo-icon {
  color: var(--color-primary);
  filter: drop-shadow(0 0 8px var(--color-primary-glow));
}

.logo h2 {
  font-size: 1.15rem;
  font-weight: 800;
  letter-spacing: -0.01em;
}

.logo h2 span:first-of-type {
  color: var(--color-text-secondary);
  font-weight: 400;
}

.ai-badge {
  font-size: 0.65rem;
  font-weight: 800;
  background-color: var(--color-primary);
  color: white;
  padding: 1px 4px;
  border-radius: 4px;
  margin-left: 6px;
  vertical-align: middle;
}

.nav-links {
  display: flex;
  gap: 16px;
}

.nav-link {
  background: transparent;
  border: none;
  font-family: var(--font-sans);
  color: var(--color-text-secondary);
  font-weight: 600;
  font-size: 0.9rem;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: var(--transition-smooth);
}

.nav-link:hover {
  color: var(--color-text-primary);
  background-color: hsla(223, 47%, 12%, 0.4);
}

.nav-link.active {
  color: var(--color-primary);
  background-color: hsla(217, 91%, 60%, 0.1);
  border: 1px solid var(--color-border);
}

.mobile-menu-btn {
  display: none;
  background: transparent;
  border: none;
  color: var(--color-text-primary);
  cursor: pointer;
}

/* Main content workspace */
.main-content {
  flex-grow: 1;
  padding: 40px 0;
}

.scanner-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  align-items: start;
}

@media (min-width: 992px) {
  .scanner-layout {
    grid-template-columns: 1.4fr 1fr;
  }
}

.form-result-column {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.admin-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.admin-header-row {
  margin-bottom: 8px;
}

.admin-header-row h3 {
  font-size: 1.3rem;
}

/* Error Toast Alert */
.toast-error {
  position: fixed;
  top: 80px;
  right: 20px;
  z-index: 1000;
  background-color: var(--risk-high-bg);
  border: 1px solid var(--risk-high);
  color: var(--risk-high);
  padding: 12px 20px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.4);
  font-weight: 600;
  font-size: 0.9rem;
  backdrop-filter: blur(8px);
  animation: slideIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes slideIn {
  from { transform: translateX(120%); }
  to { transform: translateX(0); }
}

/* Footer style */
.footer {
  border-top: 1px solid var(--color-border);
  padding: 20px 0;
  background-color: var(--bg-secondary);
}

.footer-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  text-align: center;
}

@media (min-width: 640px) {
  .footer-container {
    flex-direction: row;
    justify-content: space-between;
    text-align: left;
  }
}

.footer p {
  font-size: 0.8rem;
}

.footer-status {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 0.78rem;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.status-dot {
  width: 8px;
  height: 8px;
  background-color: var(--risk-low);
  border-radius: 50%;
  box-shadow: 0 0 8px var(--risk-low);
}

/* Transitions helper */
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive Navigation menu */
@media (max-width: 768px) {
  .mobile-menu-btn {
    display: block;
  }

  .nav-links {
    display: none;
    position: absolute;
    top: 64px;
    left: 0;
    right: 0;
    background-color: var(--bg-secondary);
    border-bottom: 1px solid var(--color-border);
    flex-direction: column;
    padding: 16px;
    gap: 12px;
  }

  .nav-links.open {
    display: flex;
  }
}
</style>
