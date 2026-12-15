<script setup>
defineProps({
  eyebrow: { type: String, default: '' },
  title: { type: String, required: true },
  accent: { type: String, default: '' },
  description: { type: String, default: '' },
  image: { type: String, default: '' }
})
</script>

<template>
  <section class="page-hero" :style="{ '--page-image': image ? `url(${image})` : 'none' }">
    <div class="container page-hero-inner">
      <span v-if="eyebrow" class="catalog">{{ eyebrow }}</span>
      <h1>
        {{ title }}
        <span v-if="accent" class="accent">{{ accent }}</span>
      </h1>
      <p v-if="description">{{ description }}</p>
      <div v-if="$slots.actions" class="page-hero-actions">
        <slot name="actions" />
      </div>
      <slot />
    </div>
  </section>
</template>
