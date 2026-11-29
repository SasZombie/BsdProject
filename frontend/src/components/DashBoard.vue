<script setup lang="ts">

import Expenses from './ExpensesPannel.vue'
import Payments from './PaymentsPannel.vue'
import Admin from './AdminPannel.vue'
import { useRoles } from '../composables/useRoles.ts'
import { currentUser, useAuth } from '../composables/useAuth'
import BaseNavigation from './BaseNavigation.vue'
import type { Tab } from '../types/index.ts'
import { onMounted, onUnmounted, ref } from 'vue'
import BaseButton from './BaseButton.vue'
import ThemeSelector from './ThemeSelector.vue'

const renderLogic = useRoles(currentUser.value!.role)

const currentTabs: Tab[] = [
    {
        id: 'expenses',
        label: 'Expenses',
        show: true
    },
    {
        id: 'payments',
        label: 'Payments',
        show: renderLogic.renderPayments
    },
    {
        id: 'admin',
        label: 'Admin',
        show: renderLogic.renderAdmin
    }
].filter((elem) => elem.show === true)

const activeTab = ref('expenses')

const { logOut, refreshToken }  = useAuth()

const INTERVAL_MS = 15 * 60 * 1000 
let timerId: number | null = null

onMounted(() =>
{
    timerId = setInterval(refreshToken, INTERVAL_MS)
})

onUnmounted(() => {
  if (timerId) {
    clearInterval(timerId)
  }
})

</script>

<template>

    <ThemeSelector />
    <div
        class="pointer-events-none fixed top-0 -left-20 h-full w-72 bg-gradient-to-r from-nuxtGreen/10 to-transparent blur-2xl">
    </div>

    <div
        class="pointer-events-none fixed top-0 -right-20 h-full w-72 bg-gradient-to-l from-nuxtGreen/10 to-transparent blur-2xl">
    </div>

    <div class="flex items-center justify-between px-4 py-4">
        <h3 class="text-2xl font-semibold text-textColor">Dashboard Overview</h3>
        <BaseButton @click="logOut" text="Log Out"/>
    </div>


    <div class="h-px w-full bg-gradient-to-r from-transparent via-nuxtGreen/50 to-transparent"></div>

    <div v-if="currentUser" class="w-full space-y-6 px-4 py-5">

        <BaseNavigation v-model:active-tab="activeTab" :tabs="currentTabs" />
        <div class="h-px w-full bg-gradient-to-r from-transparent via-nuxtGreen/50 to-transparent"></div>
        
        <!-- Expenses -->
        <KeepAlive>
            <Expenses v-if="activeTab === 'expenses'" :current-user="currentUser" :extra-options="true" />
        </KeepAlive>

        <!-- Payments -->
        <KeepAlive>
            <Payments v-if="activeTab === 'payments'" :current-user="currentUser!!"
                :extra-options="true" />
        </KeepAlive>

        <!-- Admin Options -->
        <KeepAlive>
            <Admin v-if="activeTab === 'admin'" :current-user="currentUser!!"
                :extra-options="true" />
        </KeepAlive>

    </div>


</template>