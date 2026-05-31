<script setup lang="ts">
import { computed } from 'vue';
import type { FrequencyItem } from '../types';

const props = defineProps<{
  regions: FrequencyItem[];
}>();

const sortedRegions = computed(() => [...props.regions].sort((a, b) => b.count - a.count));
const maxCount = computed(() => Math.max(1, ...props.regions.map((region) => region.count)));
const total = computed(() => props.regions.reduce((sum, region) => sum + region.count, 0));
const topRegion = computed(() => sortedRegions.value[0]);

function width(region: FrequencyItem) {
  return `${Math.max(4, Math.round((region.count / maxCount.value) * 100))}%`;
}
</script>

<template>
  <section class="panel region-panel">
    <div class="panel-header">
      <h2>Региональная структура</h2>
    </div>

    <div v-if="sortedRegions.length" class="region-layout">
      <div class="region-summary">
        <div>
          <span>Регионов</span>
          <strong>{{ sortedRegions.length }}</strong>
        </div>
        <div>
          <span>Всего клиентов</span>
          <strong>{{ total }}</strong>
        </div>
        <div>
          <span>Лидер</span>
          <strong>{{ topRegion?.label }}</strong>
          <small>{{ topRegion?.percent }}% базы</small>
        </div>
      </div>

      <div class="region-list">
        <article v-for="(region, index) in sortedRegions" :key="region.label" class="region-row">
          <div class="region-rank">{{ index + 1 }}</div>
          <div class="region-main">
            <div class="region-title">
              <strong>{{ region.label }}</strong>
              <span>{{ region.count }} клиентов · {{ region.percent }}%</span>
            </div>
            <div class="region-bar">
              <div :style="{ width: width(region) }"></div>
            </div>
          </div>
        </article>
      </div>
    </div>

    <div v-else class="empty-state">Нет региональных данных</div>
  </section>
</template>
