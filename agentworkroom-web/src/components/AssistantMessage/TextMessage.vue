<template>
  <MdPreview :modelValue="textContent" />
</template>

<script setup lang="ts">
import { MdPreview } from 'md-editor-v3';

const props = defineProps<{
  textContent: string
}>()
</script>
