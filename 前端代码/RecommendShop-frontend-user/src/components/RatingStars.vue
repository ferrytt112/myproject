<template>
  <div class="rating-stars">
    <div class="stars-container">
      <span v-for="(star, index) in 5" :key="index" class="star" :class="{ active: index < fullStars, half: index === fullStars && hasHalfStar }">
        <svg viewBox="0 0 24 24" :fill="index < fullStars ? 'currentColor' : (index === fullStars && hasHalfStar ? 'url(#halfGrad)' : 'none')" stroke="currentColor" stroke-width="1.5">
          <defs v-if="index === fullStars && hasHalfStar">
            <linearGradient id="halfGrad">
              <stop offset="50%" stop-color="currentColor"/>
              <stop offset="50%" stop-color="transparent"/>
            </linearGradient>
          </defs>
          <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
        </svg>
      </span>
    </div>
    <span v-if="showScore" class="score">{{ rating.toFixed(1) }}</span>
    <span v-if="showCount && count > 0" class="count">({{ count }})</span>
  </div>
</template>

<script setup>
import { computed } from "vue"

const props = defineProps({
  rating: { type: Number, default: 0 },
  showScore: { type: Boolean, default: false },
  showCount: { type: Boolean, default: false },
  count: { type: Number, default: 0 },
  size: { type: String, default: "md" },
})

const fullStars = computed(() => Math.floor(props.rating))
const hasHalfStar = computed(() => props.rating % 1 >= 0.5)
</script>

<style scoped>
.rating-stars {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.stars-container {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.star {
  color: var(--color-border);
  display: flex;
  transition: color var(--transition-fast);
}

.star svg {
  width: 16px;
  height: 16px;
}

.star.active {
  color: #f59e0b;
}

.star.half {
  color: #f59e0b;
}

.score {
  font-size: 13px;
  font-weight: 600;
  color: #f59e0b;
}

.count {
  font-size: 12px;
  color: var(--color-muted);
}

/* Size variants */
.rating-stars.sm .star svg {
  width: 14px;
  height: 14px;
}

.rating-stars.sm .score {
  font-size: 12px;
}

.rating-stars.lg .star svg {
  width: 20px;
  height: 20px;
}

.rating-stars.lg .score {
  font-size: 15px;
}
</style>
