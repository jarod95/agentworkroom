<template>
  <div class="help-page">
    <MdPreview ref="helpMd" :modelValue="help" />
    <div class="help-page-me">
      25⁺年资深开发 wx: jarodZG
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { MdPreview } from 'md-editor-v3'
import axios from 'axios'

const help=ref<any>('')
const helpMd=ref(null)

onMounted( async () => {
  const md=await axios.get('/help/index.md')
  help.value=md.data
  nextTick(()=>{
    const root=helpMd.value?.$el
    if (root) {
      setTimeout(()=>{
        root.querySelectorAll('a').forEach(el=>{
          el.target='_blank'
        })
      },2000)
    }
  })
})

</script>
<style lang="scss" scoped>
.help-page {
  padding: $spacing-lg;
  margin: $spacing-lg;
  background-color: $color-bg-container;
  min-height: calc(100% - $spacing-lg * 2);
  &-me {
    padding-top: $spacing-lg;
    text-align: right;
  }
}

:deep(hr) {
  margin: $spacing-sm 0;
}
:deep(h2) {
  padding-top: $spacing-lg;
}
</style>
