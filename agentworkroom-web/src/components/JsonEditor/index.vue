<template>
  <div class="json-editor" ref="containerRef"></div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { EditorState } from '@codemirror/state'
import { EditorView, keymap, lineNumbers, highlightActiveLine, highlightActiveLineGutter } from '@codemirror/view'
import { json } from '@codemirror/lang-json'
import { indentOnInput, bracketMatching, foldGutter, syntaxHighlighting, defaultHighlightStyle } from '@codemirror/language'
import { defaultKeymap, history, historyKeymap } from '@codemirror/commands'
import { linter, type Diagnostic } from '@codemirror/lint'

const props = withDefaults(
  defineProps<{
    modelValue: string
    height?: string
    readOnly?: boolean
  }>(),
  {
    height: '200px',
    readOnly: false,
  }
)

const emit = defineEmits<{
  'update:modelValue': [val: string]
}>()

const containerRef = ref<HTMLElement>()
let editorView: EditorView | null = null

/** JSON 语法校验 linter */
const jsonLinter = linter(
  (view) => {
    const text = view.state.doc.toString()
    if (!text.trim()) return []
    try {
      JSON.parse(text)
      return []
    } catch (e: any) {
      if (!(e instanceof SyntaxError)) return []
      const match = e.message.match(/position (\d+)/)
      const pos = match ? parseInt(match[1]) : 0
      const diagnostic: Diagnostic = {
        from: pos,
        to: pos,
        message: e.message,
        severity: 'error',
      }
      return [diagnostic]
    }
  },
  { delay: 500 }
)

const baseTheme = EditorView.theme({
  '&': {
    height: '100%',
    fontSize: '13px',
  },
  '.cm-scroller': {
    fontFamily: "'JetBrains Mono', 'Fira Code', 'Consolas', monospace",
    lineHeight: '1.6',
  },
  '.cm-content': {
    padding: '8px 0',
  },
  '.cm-gutters': {
    borderRight: '1px solid #ebeef5',
    backgroundColor: '#fafafa',
  },
  '.cm-activeLine': {
    backgroundColor: 'rgba(64, 158, 255, 0.06)',
  },
  '.cm-activeLineGutter': {
    backgroundColor: 'rgba(64, 158, 255, 0.1)',
  },
})

const createEditor = () => {
  if (!containerRef.value) return

  const state = EditorState.create({
    doc: props.modelValue || '',
    extensions: [
      lineNumbers(),
      highlightActiveLine(),
      highlightActiveLineGutter(),
      history(),
      foldGutter(),
      indentOnInput(),
      bracketMatching(),
      json(),
      jsonLinter,
      syntaxHighlighting(defaultHighlightStyle),
      keymap.of([...defaultKeymap, ...historyKeymap]),
      baseTheme,
      EditorView.lineWrapping,
      props.readOnly
        ? EditorState.readOnly.of(true)
        : EditorView.updateListener.of((update) => {
            if (update.docChanged) {
              emit('update:modelValue', update.state.doc.toString())
            }
          }),
    ],
  })

  editorView = new EditorView({
    state,
    parent: containerRef.value,
  })
}

// 外部值变化时同步到编辑器（避免循环触发）
watch(
  () => props.modelValue,
  (val) => {
    if (editorView && editorView.state.doc.toString() !== (val ?? '')) {
      editorView.dispatch({
        changes: { from: 0, to: editorView.state.doc.length, insert: val ?? '' },
      })
    }
  }
)

onMounted(() => {
  createEditor()
})

onBeforeUnmount(() => {
  editorView?.destroy()
  editorView = null
})
</script>

<style lang="scss" scoped>
.json-editor {
  width: 100%;
  height: 200px;
  border: 1px solid $color-border-base;
  border-radius: $border-radius-md;
  overflow: hidden;
  transition: border-color 0.2s;

  &:focus-within {
    border-color: $color-primary;
  }
}
</style>
