<script setup lang="ts">
import BaseButton from './BaseButton.vue';
import { useTheme } from '../composables/useTheme.ts'

const { toggleTheme, theme } = useTheme()

</script>

<template>
    
    <BaseButton
    @click="toggleTheme"
    class="fixed bottom-6 right-6 z-50 rounded-full border border-nuxtGreen/30 bg-nuxtBlack px-4 py-2 text-xs font-semibold text-nuxtGreen shadow-lg transition hover:scale-105 active:scale-95"
    :text="theme === 'light' ? '🌙 Dark' : '☀️ Light'"
    />

</template>