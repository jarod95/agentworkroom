<template>
  <div class="help-page">
    <MdPreview :modelValue="help" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { MdPreview } from 'md-editor-v3'
import axios from 'axios'

const help=ref<any>('')

onMounted( async () => {
  const md=await axios.get('/help/index.md')
  help.value=md.data
})

</script>
<style lang="scss" scoped>
.help-page {
  padding: $spacing-lg;
  margin: $spacing-lg;
  background-color: $color-bg-container;
}
li {
  line-height: 1.7;
}
</style>
