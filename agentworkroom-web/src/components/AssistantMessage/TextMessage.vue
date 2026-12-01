<template>
  <MdPreview v-if="textContent" :modelValue="textContent" />
  <span v-else> Task Done. </span>
</template>

<script setup lang="ts">
import { MdPreview } from 'md-editor-v3';

const props = defineProps<{
  textContent: string
}>()
</script>
