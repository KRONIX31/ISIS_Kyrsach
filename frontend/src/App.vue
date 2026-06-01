<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import {
  ArrowUpDown,
  BarChart3,
  Database,
  FileUp,
  Filter,
  LogOut,
  Pencil,
  PieChart,
  Plus,
  RefreshCcw,
  Save,
  Search,
  Trash2,
  Users,
  X
} from 'lucide-vue-next';
import { api, clearApiCredentials, hasApiCredentials, setApiCredentials } from './api';
import ChartPanel from './components/ChartPanel.vue';
import RegionMap from './components/RegionMap.vue';
import type {
  AnalyticsSummary,
  AnalysisType,
  Customer,
  CustomerAnalysisResult,
  CustomerFilter,
  CustomerPayload,
  Gender,
  SegmentCriterion,
  SegmentResult
} from './types';

type CustomerSortKey =
  | 'id'
  | 'age'
  | 'gender'
  | 'region'
  | 'registrationDate'
  | 'ordersCount'
  | 'averageCheck'
  | 'lastOrderDate'
  | 'monthlyOrdersStdDev';

const emptySummary: AnalyticsSummary = {
  totalCustomers: 0,
  totalOrders: 0,
  averageOrdersPerCustomer: 0,
  averageCheck: 0,
  numericStats: {},
  genderDistribution: [],
  regionDistribution: [],
  ageGroupDistribution: [],
  ordersGroupDistribution: [],
  registrationMonthDistribution: []
};

const filters = reactive<CustomerFilter>({
  gender: '',
  region: '',
  minAge: null,
  maxAge: null,
  registrationFrom: '',
  registrationTo: '',
  minOrders: null,
  maxOrders: null,
  minAverageCheck: null,
  maxAverageCheck: null
});

const form = reactive<CustomerPayload>({
  age: 30,
  gender: 'FEMALE',
  region: 'Москва',
  registrationDate: new Date().toISOString().slice(0, 10),
  ordersCount: 1,
  averageCheck: 2500,
  lastOrderDate: new Date().toISOString().slice(0, 10),
  monthlyOrdersStdDev: 0.2
});

const login = reactive({
  username: 'operator',
  password: 'operator123'
});

const customers = ref<Customer[]>([]);
const summary = ref<AnalyticsSummary>(emptySummary);
const segments = ref<SegmentResult | null>(null);
const customerAnalysis = ref<CustomerAnalysisResult | null>(null);
const selectedCriterion = ref<SegmentCriterion>('REGION');
const selectedAnalysisType = ref<AnalysisType>('ABC');
const loading = ref(false);
const error = ref('');
const info = ref('');
const isAuthenticated = ref(hasApiCredentials());
const editingId = ref<number | null>(null);
const isCustomerModalOpen = ref(false);
const fileInput = ref<HTMLInputElement | null>(null);
const customerSearch = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const sortKey = ref<CustomerSortKey>('id');
const sortDirection = ref<'asc' | 'desc'>('asc');
const segmentSearch = ref('');
const segmentPage = ref(1);
const segmentPageSize = ref(10);

const criterionOptions: Array<{ value: SegmentCriterion; label: string }> = [
  { value: 'REGION', label: 'Регион' },
  { value: 'AGE_GROUP', label: 'Возраст' },
  { value: 'GENDER', label: 'Пол' },
  { value: 'REGISTRATION_PERIOD', label: 'Регистрация' },
  { value: 'ORDERS_COUNT', label: 'Заказы' },
  { value: 'AVERAGE_CHECK', label: 'Средний чек' }
];

const analysisOptions: Array<{ value: AnalysisType; label: string }> = [
  { value: 'ABC', label: 'ABC' },
  { value: 'XYZ', label: 'XYZ' },
  { value: 'RFM', label: 'RFM' },
  { value: 'ABC_XYZ', label: 'ABC + XYZ' }
];

const genderLabels: Record<Gender, string> = {
  MALE: 'Мужчины',
  FEMALE: 'Женщины',
  OTHER: 'Иное'
};

const statsRows = computed(() => Object.values(summary.value.numericStats));

const searchedCustomers = computed(() => {
  const query = customerSearch.value.trim().toLowerCase();
  if (!query) return customers.value;
  return customers.value.filter((customer) =>
    [
      customer.age,
      genderLabels[customer.gender],
      customer.region,
      customer.registrationDate,
      customer.ordersCount,
      customer.averageCheck,
      customer.lastOrderDate,
      customer.monthlyOrdersStdDev
    ]
      .join(' ')
      .toLowerCase()
      .includes(query)
  );
});

const sortedCustomers = computed(() => {
  return [...searchedCustomers.value].sort((left, right) => {
    const leftValue = left[sortKey.value];
    const rightValue = right[sortKey.value];
    const direction = sortDirection.value === 'asc' ? 1 : -1;

    if (typeof leftValue === 'number' && typeof rightValue === 'number') {
      return (leftValue - rightValue) * direction;
    }
    return String(leftValue).localeCompare(String(rightValue), 'ru') * direction;
  });
});

const totalPages = computed(() => Math.max(1, Math.ceil(sortedCustomers.value.length / pageSize.value)));

const paginatedCustomers = computed(() => {
  if (currentPage.value > totalPages.value) currentPage.value = totalPages.value;
  const start = (currentPage.value - 1) * pageSize.value;
  return sortedCustomers.value.slice(start, start + pageSize.value);
});

const visibleRange = computed(() => {
  if (!sortedCustomers.value.length) return '0 из 0';
  const from = (currentPage.value - 1) * pageSize.value + 1;
  const to = Math.min(currentPage.value * pageSize.value, sortedCustomers.value.length);
  return `${from}-${to} из ${sortedCustomers.value.length}`;
});

const filteredSegments = computed(() => {
  const source = segments.value?.segments ?? [];
  const query = segmentSearch.value.trim().toLowerCase();
  if (!query) return source;
  return source.filter((segment) => segment.label.toLowerCase().includes(query));
});

const totalSegmentPages = computed(() => Math.max(1, Math.ceil(filteredSegments.value.length / segmentPageSize.value)));

const paginatedSegments = computed(() => {
  if (segmentPage.value > totalSegmentPages.value) segmentPage.value = totalSegmentPages.value;
  const start = (segmentPage.value - 1) * segmentPageSize.value;
  return filteredSegments.value.slice(start, start + segmentPageSize.value);
});

const segmentVisibleRange = computed(() => {
  if (!filteredSegments.value.length) return '0 из 0';
  const from = (segmentPage.value - 1) * segmentPageSize.value + 1;
  const to = Math.min(segmentPage.value * segmentPageSize.value, filteredSegments.value.length);
  return `${from}-${to} из ${filteredSegments.value.length}`;
});

const analysisChartItems = computed(() =>
  (customerAnalysis.value?.segments ?? []).map((segment) => ({
    label: segment.label,
    count: segment.customersCount,
    percent: segment.percent
  }))
);

const abcXyzRows = computed(() => {
  const cells = customerAnalysis.value?.matrix ?? [];
  return ['A', 'B', 'C'].map((abc) => ({
    abc,
    cells: ['X', 'Y', 'Z'].map((xyz) => cells.find((cell) => cell.abcGroup === abc && cell.xyzGroup === xyz))
  }));
});

function formatNumber(value: number, digits = 1) {
  return new Intl.NumberFormat('ru-RU', { maximumFractionDigits: digits }).format(value || 0);
}

function money(value: number) {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    maximumFractionDigits: 0
  }).format(value || 0);
}

function resetForm() {
  editingId.value = null;
  Object.assign(form, {
    age: 30,
    gender: 'FEMALE',
    region: 'Москва',
    registrationDate: new Date().toISOString().slice(0, 10),
    ordersCount: 1,
    averageCheck: 2500,
    lastOrderDate: new Date().toISOString().slice(0, 10),
    monthlyOrdersStdDev: 0.2
  });
}

function normalizeFilters(): CustomerFilter {
  return { ...filters };
}

async function fetchDashboardData() {
  const activeFilters = normalizeFilters();
  const [customerData, summaryData, segmentData, analysisData] = await Promise.all([
    api.customers(activeFilters),
    api.summary(activeFilters),
    api.segments(activeFilters, selectedCriterion.value),
    api.customerAnalysis(activeFilters, selectedAnalysisType.value)
  ]);
  customers.value = customerData;
  summary.value = summaryData;
  segments.value = segmentData;
  customerAnalysis.value = analysisData;
  currentPage.value = 1;
  segmentPage.value = 1;
}

function handleRequestError(caught: unknown, fallback: string) {
  error.value = caught instanceof Error ? caught.message : fallback;
  if (error.value.includes('Unauthorized') || error.value.includes('401')) {
    isAuthenticated.value = false;
    clearApiCredentials();
    error.value = 'Неверные учетные данные оператора';
  }
}

async function authenticate() {
  setApiCredentials(login.username, login.password);
  loading.value = true;
  error.value = '';
  try {
    await fetchDashboardData();
    isAuthenticated.value = true;
  } catch (caught) {
    clearApiCredentials();
    isAuthenticated.value = false;
    handleRequestError(caught, 'Не удалось выполнить вход');
  } finally {
    loading.value = false;
  }
}

async function loadData() {
  if (!isAuthenticated.value) return;
  loading.value = true;
  error.value = '';
  try {
    await fetchDashboardData();
  } catch (caught) {
    handleRequestError(caught, 'Не удалось загрузить данные');
  } finally {
    loading.value = false;
  }
}

function logout() {
  clearApiCredentials();
  isAuthenticated.value = false;
  customers.value = [];
  summary.value = emptySummary;
  segments.value = null;
  customerAnalysis.value = null;
  info.value = '';
  error.value = '';
}

function openCreateModal() {
  resetForm();
  isCustomerModalOpen.value = true;
}

function editCustomer(customer: Customer) {
  editingId.value = customer.id;
  Object.assign(form, {
    age: customer.age,
    gender: customer.gender,
    region: customer.region,
    registrationDate: customer.registrationDate,
    ordersCount: customer.ordersCount,
    averageCheck: Number(customer.averageCheck),
    lastOrderDate: customer.lastOrderDate,
    monthlyOrdersStdDev: Number(customer.monthlyOrdersStdDev)
  });
  isCustomerModalOpen.value = true;
}

function closeCustomerModal() {
  isCustomerModalOpen.value = false;
  resetForm();
}

async function submitCustomer() {
  error.value = '';
  info.value = '';
  try {
    if (editingId.value) {
      await api.updateCustomer(editingId.value, form);
      info.value = 'Клиент обновлен';
    } else {
      await api.createCustomer(form);
      info.value = 'Клиент добавлен';
    }
    closeCustomerModal();
    await loadData();
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : 'Не удалось сохранить клиента';
  }
}

async function removeCustomer(id: number) {
  if (!confirm('Удалить запись клиента?')) return;
  await api.deleteCustomer(id);
  await loadData();
}

async function clearCustomers() {
  if (!confirm('Удалить все записи клиентов?')) return;
  await api.clearCustomers();
  await loadData();
}

async function importFile() {
  const file = fileInput.value?.files?.[0];
  if (!file) return;
  error.value = '';
  info.value = '';
  try {
    const result = await api.importCustomers(file);
    console.log('Import result:', result);
    info.value = `Импортировано: ${result.imported}. Ошибок: ${result.failed}.`;
    if (result.errors.length) {
      error.value = result.errors.join('\n');
    }
    if (fileInput.value) fileInput.value.value = '';
    await loadData();
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : 'Не удалось импортировать файл';
  }
}

function nextPage() {
  currentPage.value = Math.min(currentPage.value + 1, totalPages.value);
}

function previousPage() {
  currentPage.value = Math.max(currentPage.value - 1, 1);
}

function nextSegmentPage() {
  segmentPage.value = Math.min(segmentPage.value + 1, totalSegmentPages.value);
}

function previousSegmentPage() {
  segmentPage.value = Math.max(segmentPage.value - 1, 1);
}

function resetFilters() {
  Object.assign(filters, {
    gender: '',
    region: '',
    minAge: null,
    maxAge: null,
    registrationFrom: '',
    registrationTo: '',
    minOrders: null,
    maxOrders: null,
    minAverageCheck: null,
    maxAverageCheck: null
  });
  loadData();
}

function sortBy(key: CustomerSortKey) {
  if (sortKey.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc';
  } else {
    sortKey.value = key;
    sortDirection.value = 'asc';
  }
  currentPage.value = 1;
}

function sortLabel(key: CustomerSortKey) {
  if (sortKey.value !== key) return '';
  return sortDirection.value === 'asc' ? ' ↑' : ' ↓';
}

async function changeSegmentCriterion() {
  segmentSearch.value = '';
  segmentPage.value = 1;
  await loadData();
}

async function changeAnalysisType() {
  await loadData();
}

onMounted(loadData);
</script>

<template>
  <main v-if="!isAuthenticated" class="auth-shell">
    <section class="auth-card">
      <div>
        <p class="eyebrow">CRM analytics</p>
        <h1>Вход оператора</h1>
      </div>
      <form class="auth-form" @submit.prevent="authenticate">
        <label>
          Логин
          <input v-model.trim="login.username" autocomplete="username" required />
        </label>
        <label>
          Пароль
          <input v-model="login.password" type="password" autocomplete="current-password" required />
        </label>
        <button class="primary full" type="submit">Войти</button>
      </form>
      <div v-if="error" class="alert error">{{ error }}</div>
    </section>
  </main>

  <main v-else class="app-shell">
    <header class="topbar">
      <div>
        <p class="eyebrow">CRM analytics</p>
        <h1>Анализ клиентской базы интернет-магазина</h1>
      </div>
      <div class="topbar-actions">
        <button class="icon-button" :disabled="loading" title="Обновить данные" @click="loadData">
          <RefreshCcw :size="18" />
        </button>
        <button class="secondary" title="Выйти" @click="logout">
          <LogOut :size="17" /> Выйти
        </button>
      </div>
    </header>

    <section class="summary-grid">
      <div class="metric">
        <Users :size="20" />
        <span>Клиенты</span>
        <strong>{{ formatNumber(summary.totalCustomers, 0) }}</strong>
      </div>
      <div class="metric">
        <Database :size="20" />
        <span>Заказы</span>
        <strong>{{ formatNumber(summary.totalOrders, 0) }}</strong>
      </div>
      <div class="metric">
        <BarChart3 :size="20" />
        <span>Заказов на клиента</span>
        <strong>{{ formatNumber(summary.averageOrdersPerCustomer, 2) }}</strong>
      </div>
      <div class="metric">
        <PieChart :size="20" />
        <span>Средний чек</span>
        <strong>{{ money(summary.averageCheck) }}</strong>
      </div>
    </section>

    <div v-if="error" class="alert error">{{ error }}</div>
    <div v-if="info" class="alert info">{{ info }}</div>

    <section class="workspace">
      <aside class="sidebar">
        <section class="panel">
          <div class="panel-header">
            <h2><Filter :size="17" /> Фильтры анализа</h2>
          </div>
          <div class="form-grid">
            <label>
              Пол
              <select v-model="filters.gender">
                <option value="">Все</option>
                <option value="FEMALE">Женщины</option>
                <option value="MALE">Мужчины</option>
                <option value="OTHER">Иное</option>
              </select>
            </label>
            <label>
              Регион
              <input v-model="filters.region" placeholder="Москва" />
            </label>
            <label>
              Возраст от
              <input v-model.number="filters.minAge" type="number" min="0" max="120" />
            </label>
            <label>
              Возраст до
              <input v-model.number="filters.maxAge" type="number" min="0" max="120" />
            </label>
            <label>
              Регистрация от
              <input v-model="filters.registrationFrom" type="date" />
            </label>
            <label>
              Регистрация до
              <input v-model="filters.registrationTo" type="date" />
            </label>
            <label>
              Заказы от
              <input v-model.number="filters.minOrders" type="number" min="0" />
            </label>
            <label>
              Заказы до
              <input v-model.number="filters.maxOrders" type="number" min="0" />
            </label>
            <label>
              Чек от
              <input v-model.number="filters.minAverageCheck" type="number" min="0" step="0.01" />
            </label>
            <label>
              Чек до
              <input v-model.number="filters.maxAverageCheck" type="number" min="0" step="0.01" />
            </label>
          </div>
          <button class="primary full" :disabled="loading" @click="loadData">
            <Filter :size="17" /> Применить
          </button>
          <button class="secondary full" :disabled="loading" @click="resetFilters">
            Сбросить фильтры
          </button>
        </section>

        <section class="panel">
          <div class="panel-header">
            <h2><FileUp :size="17" /> Импорт CSV</h2>
          </div>
          <input ref="fileInput" class="file-input" type="file" accept=".csv,text/csv" @change="importFile" />
        </section>
      </aside>

      <section class="content">
        <div class="chart-grid">
          <ChartPanel title="Доля по полу" type="pie" :items="summary.genderDistribution" />
          <ChartPanel title="Возрастные группы" type="bar" :items="summary.ageGroupDistribution" />
          <ChartPanel title="Число заказов" type="bar" :items="summary.ordersGroupDistribution" />
          <ChartPanel title="Регистрации по месяцам" type="line" :items="summary.registrationMonthDistribution" />
        </div>

        <RegionMap :regions="summary.regionDistribution" />

        <section class="analysis-grid">
          <section class="panel">
            <div class="panel-header split">
              <h2>ABC / XYZ / RFM анализ</h2>
              <select v-model="selectedAnalysisType" @change="changeAnalysisType">
                <option v-for="option in analysisOptions" :key="option.value" :value="option.value">
                  {{ option.label }}
                </option>
              </select>
            </div>
            <div class="analysis-summary">
              <div>
                <span>Клиентов</span>
                <strong>{{ customerAnalysis?.totalCustomers ?? 0 }}</strong>
              </div>
              <div>
                <span>Выручка сегментов</span>
                <strong>{{ money(Number(customerAnalysis?.totalRevenue ?? 0)) }}</strong>
              </div>
            </div>
            <div class="analysis-segments">
              <article v-for="segment in customerAnalysis?.segments" :key="segment.label" class="analysis-segment">
                <strong>{{ segment.label }}</strong>
                <span>{{ segment.customersCount }} клиентов · {{ segment.percent }}%</span>
                <small>{{ segment.description }}</small>
                <div class="region-bar">
                  <div :style="{ width: `${Math.max(4, segment.revenuePercent)}%` }"></div>
                </div>
                <em>{{ money(Number(segment.revenue)) }} · {{ segment.revenuePercent }}% выручки</em>
              </article>
            </div>
          </section>

          <ChartPanel title="Распределение по выбранному анализу" type="bar" :items="analysisChartItems" />
        </section>

        <section v-if="selectedAnalysisType === 'ABC_XYZ'" class="panel">
          <div class="panel-header split">
            <h2>Матрица ABC / XYZ</h2>
          </div>
          <div class="abcxyz-matrix">
            <div class="matrix-corner"></div>
            <div class="matrix-head">X стабильные</div>
            <div class="matrix-head">Y средняя стабильность</div>
            <div class="matrix-head">Z нестабильные</div>
            <template v-for="row in abcXyzRows" :key="row.abc">
              <div class="matrix-head row-head">{{ row.abc }}</div>
              <article v-for="cell in row.cells" :key="cell?.label" class="matrix-cell">
                <strong>{{ cell?.label }}</strong>
                <span>{{ cell?.customersCount ?? 0 }} клиентов</span>
                <small>{{ cell?.percent ?? 0 }}% базы</small>
                <em>{{ money(Number(cell?.revenue ?? 0)) }}</em>
              </article>
            </template>
          </div>
        </section>

        <section class="panel">
          <div class="panel-header split">
            <h2>Сегментация</h2>
            <select v-model="selectedCriterion" @change="changeSegmentCriterion">
              <option v-for="option in criterionOptions" :key="option.value" :value="option.value">
                {{ option.label }}
              </option>
            </select>
          </div>
          <div class="segment-toolbar">
            <label class="search-field">
              <Search :size="17" />
              <input v-model="segmentSearch" placeholder="Поиск по сегментам" @input="segmentPage = 1" />
            </label>
            <label class="page-size">
              На странице
              <select v-model.number="segmentPageSize">
                <option :value="10">10</option>
                <option :value="20">20</option>
                <option :value="50">50</option>
              </select>
            </label>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Сегмент</th>
                  <th>Клиентов</th>
                  <th>Доля</th>
                  <th>Средний возраст</th>
                  <th>Среднее заказов</th>
                  <th>Средний чек</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="segment in paginatedSegments" :key="segment.label">
                  <td>{{ segment.label }}</td>
                  <td>{{ segment.customersCount }}</td>
                  <td>{{ segment.percent }}%</td>
                  <td>{{ formatNumber(segment.averageAge) }}</td>
                  <td>{{ formatNumber(segment.averageOrders, 2) }}</td>
                  <td>{{ money(segment.averageCheck) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="pagination">
            <span>{{ segmentVisibleRange }}</span>
            <div>
              <button class="secondary" :disabled="segmentPage === 1" @click="previousSegmentPage">Назад</button>
              <button class="secondary" :disabled="segmentPage === totalSegmentPages" @click="nextSegmentPage">Вперед</button>
            </div>
          </div>
        </section>

        <section class="panel">
          <div class="panel-header split">
            <h2>Описательная статистика</h2>
          </div>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Показатель</th>
                  <th>Среднее</th>
                  <th>Медиана</th>
                  <th>Мода</th>
                  <th>Мин.</th>
                  <th>Макс.</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="stat in statsRows" :key="stat.metric">
                  <td>{{ stat.metric }}</td>
                  <td>{{ formatNumber(stat.average, 2) }}</td>
                  <td>{{ formatNumber(stat.median, 2) }}</td>
                  <td>{{ formatNumber(stat.mode, 2) }}</td>
                  <td>{{ formatNumber(stat.min, 2) }}</td>
                  <td>{{ formatNumber(stat.max, 2) }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section class="panel customers-panel">
          <div class="panel-header split">
            <h2>Клиенты</h2>
            <div class="panel-actions">
              <button class="primary" @click="openCreateModal">
                <Plus :size="17" /> Добавить
              </button>
              <button class="danger" :disabled="!customers.length" @click="clearCustomers">
                <Trash2 :size="16" /> Очистить
              </button>
            </div>
          </div>

          <div class="customer-toolbar">
            <label class="search-field">
              <Search :size="17" />
              <input v-model="customerSearch" placeholder="Поиск по клиентам" @input="currentPage = 1" />
            </label>
            <label class="page-size">
              На странице
              <select v-model.number="pageSize">
                <option :value="10">10</option>
                <option :value="25">25</option>
                <option :value="50">50</option>
              </select>
            </label>
          </div>

          <div class="table-wrap customers-table">
            <table>
              <thead>
                <tr>
                  <th>
                    <button class="sort-button" @click="sortBy('id')">
                      ID{{ sortLabel('id') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('age')">
                      Возраст{{ sortLabel('age') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('gender')">
                      Пол{{ sortLabel('gender') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('region')">
                      Регион{{ sortLabel('region') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('registrationDate')">
                      Регистрация{{ sortLabel('registrationDate') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('ordersCount')">
                      Заказы{{ sortLabel('ordersCount') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('averageCheck')">
                      Средний чек{{ sortLabel('averageCheck') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('lastOrderDate')">
                      Последний заказ{{ sortLabel('lastOrderDate') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th>
                    <button class="sort-button" @click="sortBy('monthlyOrdersStdDev')">
                      StdDev{{ sortLabel('monthlyOrdersStdDev') }} <ArrowUpDown :size="13" />
                    </button>
                  </th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="customer in paginatedCustomers" :key="customer.id">
                  <td class="muted">#{{ customer.id }}</td>
                  <td>{{ customer.age }}</td>
                  <td>{{ genderLabels[customer.gender] }}</td>
                  <td>{{ customer.region }}</td>
                  <td>{{ customer.registrationDate }}</td>
                  <td>{{ customer.ordersCount }}</td>
                  <td>{{ money(Number(customer.averageCheck)) }}</td>
                  <td>{{ customer.lastOrderDate }}</td>
                  <td>{{ formatNumber(Number(customer.monthlyOrdersStdDev), 2) }}</td>
                  <td class="row-actions">
                    <button class="icon-button" title="Редактировать" @click="editCustomer(customer)">
                      <Pencil :size="15" />
                    </button>
                    <button class="icon-button danger-icon" title="Удалить" @click="removeCustomer(customer.id)">
                      <Trash2 :size="15" />
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div class="pagination">
            <span>{{ visibleRange }}</span>
            <div>
              <button class="secondary" :disabled="currentPage === 1" @click="previousPage">Назад</button>
              <button class="secondary" :disabled="currentPage === totalPages" @click="nextPage">Вперед</button>
            </div>
          </div>
        </section>
      </section>
    </section>

    <div v-if="isCustomerModalOpen" class="modal-backdrop" @mousedown.self="closeCustomerModal">
      <section class="modal">
        <div class="panel-header split">
          <h2>{{ editingId ? 'Редактирование клиента' : 'Новый клиент' }}</h2>
          <button class="icon-button" title="Закрыть" @click="closeCustomerModal">
            <X :size="18" />
          </button>
        </div>
        <form class="form-grid modal-form" @submit.prevent="submitCustomer">
          <label>
            Возраст
            <input v-model.number="form.age" type="number" min="0" max="120" required />
          </label>
          <label>
            Пол
            <select v-model="form.gender" required>
              <option value="FEMALE">Женский</option>
              <option value="MALE">Мужской</option>
              <option value="OTHER">Иное</option>
            </select>
          </label>
          <label class="wide">
            Регион
            <input v-model.trim="form.region" required />
          </label>
          <label>
            Дата регистрации
            <input v-model="form.registrationDate" type="date" required />
          </label>
          <label>
            Количество заказов
            <input v-model.number="form.ordersCount" type="number" min="0" required />
          </label>
          <label class="wide">
            Средний чек
            <input v-model.number="form.averageCheck" type="number" min="0" step="0.01" required />
          </label>
          <label>
            Дата последнего заказа
            <input v-model="form.lastOrderDate" type="date" required />
          </label>
          <label>
            StdDev заказов в месяц
            <input v-model.number="form.monthlyOrdersStdDev" type="number" min="0" step="0.01" required />
          </label>
          <div class="modal-actions">
            <button class="secondary" type="button" @click="closeCustomerModal">Отмена</button>
            <button class="primary" type="submit">
              <Save :size="17" /> Сохранить
            </button>
          </div>
        </form>
      </section>
    </div>
  </main>
</template>
