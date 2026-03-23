<script setup lang="ts">
defineProps<{
  title: string
  open: boolean
  width?: string
}>()

const emit = defineEmits<{ (event: 'close'): void }>()
</script>

<template>
  <div v-if="open" class="modal-mask">
    <div class="modal" :style="{ width: width || 'min(420px, 92vw)' }">
      <div class="modal-header">
        <h3>{{ title }}</h3>
        <button class="ghost" type="button" @click="emit('close')">关闭</button>
      </div>
      <div class="modal-body">
        <slot />
      </div>
      <div class="modal-footer">
        <slot name="footer" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.4);
  display: grid;
  place-items: center;
  z-index: 10;
}

.modal {
  background: #ffffff;
  padding: 20px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 90vh;
  overflow: auto;
}

@media (max-width: 600px) {
  .modal-mask {
    align-items: stretch;
  }

  .modal {
    width: 100% !important;
    height: 100vh;
    max-height: 100vh;
    border-radius: 0;
    padding: 20px 18px 28px;
  }

  .modal-header {
    position: sticky;
    top: 0;
    background: #ffffff;
    padding-bottom: 12px;
    z-index: 1;
  }

  .modal-footer {
    position: sticky;
    bottom: 0;
    background: #ffffff;
    padding-top: 12px;
    z-index: 1;
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-body {
  display: grid;
  gap: 12px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.ghost {
  background: transparent;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 6px 12px;
  cursor: pointer;
}
</style>
