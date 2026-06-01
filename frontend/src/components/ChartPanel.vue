<script setup lang="ts">
import * as echarts from 'echarts';
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue';
import type { FrequencyItem } from '../types';

const props = defineProps<{
  title: string;
  type: 'bar' | 'pie' | 'line';
  items: FrequencyItem[];
}>();

const chartEl = ref<HTMLDivElement | null>(null);
let chart: echarts.ECharts | null = null;

const visibleItems = computed(() => {
  if (props.type === 'line') {
    return [...props.items].sort((a, b) => a.label.localeCompare(b.label));
  }
  return [...props.items].sort((a, b) => b.count - a.count).slice(0, 12);
});

function renderChart() {
  if (!chartEl.value) return;
  chart = echarts.getInstanceByDom(chartEl.value) ?? echarts.init(chartEl.value);

  if (!props.items.length) {
    chart.clear();
    return;
  }

  const labels = visibleItems.value.map((item) => item.label);
  const counts = visibleItems.value.map((item) => item.count);

  const option =
    props.type === 'pie'
      ? {
          tooltip: { trigger: 'item', formatter: '{b}<br />{c} клиентов ({d}%)' },
          legend: {
            type: 'scroll',
            bottom: 0,
            left: 0,
            right: 0,
            itemWidth: 10,
            itemHeight: 10
          },
          series: [
            {
              type: 'pie',
              radius: ['38%', '64%'],
              center: ['50%', '43%'],
              minAngle: 6,
              avoidLabelOverlap: true,
              label: {
                formatter: '{b}\n{d}%',
                color: '#172033',
                fontSize: 12
              },
              itemStyle: { borderRadius: 5, borderColor: '#fff', borderWidth: 2 },
              data: visibleItems.value.map((item) => ({ name: item.label, value: item.count }))
            }
          ]
        }
      : props.type === 'bar'
        ? {
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { left: 118, right: 30, bottom: 24, top: 12 },
            xAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf0f4' } } },
            yAxis: {
              type: 'category',
              data: labels.reverse(),
              axisLabel: {
                width: 108,
                overflow: 'truncate',
                color: '#334155'
              }
            },
            series: [
              {
                type: 'bar',
                data: counts.reverse(),
                barMaxWidth: 22,
                itemStyle: { color: '#2563eb', borderRadius: [0, 4, 4, 0] },
                label: {
                  show: true,
                  position: 'right',
                  color: '#334155'
                }
              }
            ]
          }
        : {
            tooltip: { trigger: 'axis' },
            grid: { left: 42, right: 20, bottom: 46, top: 18 },
            xAxis: {
              type: 'category',
              data: labels,
              axisLabel: {
                interval: 'auto',
                hideOverlap: true,
                color: '#334155'
              }
            },
            yAxis: { type: 'value', splitLine: { lineStyle: { color: '#edf0f4' } } },
            series: [
              {
                type: 'line',
                data: counts,
                smooth: true,
                symbolSize: 7,
                areaStyle: { opacity: 0.12 },
                lineStyle: { width: 3, color: '#2563eb' },
                itemStyle: { color: '#2563eb' }
              }
            ]
          };

  chart.setOption(option, true);
}

async function scheduleRender() {
  await nextTick();
  renderChart();
  chart?.resize();
}

function resize() {
  chart?.resize();
}

onMounted(() => {
  scheduleRender();
  window.addEventListener('resize', resize);
});

watch(() => [props.items, props.type], scheduleRender, { deep: true });

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize);
  chart?.dispose();
});
</script>

<template>
  <section class="panel chart-panel">
    <div class="panel-header">
      <h2>{{ title }}</h2>
    </div>
    <div v-if="items.length" ref="chartEl" class="chart" :class="{ 'chart-hidden': !items.length }"></div>
    <div v-else class="empty-state">Нет данных для отображения</div>
  </section>
</template>
