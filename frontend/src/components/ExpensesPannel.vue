<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useExpenses } from '../composables/useExpenses';
import type { Status, Tab, UserProps } from '../types';
import BaseInput from './BaseInput.vue';
import BaseButton from './BaseButton.vue';
import BaseNavigation from './BaseNavigation.vue';
import BasePlainTable from './BasePlainTable.vue';
import BaseExtenedTable from './BaseExtenedTable.vue';
import BaseConfirmBox from './BaseConfirmBox.vue';

import { currentUser } from '../composables/useAuth.ts';
import { useRoles } from '../composables/useRoles.ts';

const props = defineProps<UserProps>()


const reason = ref('I want money cuz I can');
const ammountDollars = ref(67);

const {
  postExpense,
  decideExpense,
  vetoExpense,
  error,
  loading,
  getPersonalExpenses,
  getExpensesDecisions,
  activePersonalExpenses,
  pastPersonalExpenses,
  expensesToDecide,
  expensesDecided,
  getAllExpenses,
  allExpenses
} = useExpenses();

const renderLogic = useRoles(currentUser.value!.role)


const currentTabs: Tab[] = [
  {
    id: 'activePersonal',
    label: 'Active Personal Expenses',
    show: true,
    refresh: () => getPersonalExpenses(props.currentUser.token)
  },
  {
    id: 'pastPersonal',
    label: 'Past Personal Expenses',
    show: true
  },
  {
    id: 'toDecide',
    label: 'Active Expenses to Decide',
    show: renderLogic.renderExpenseExtra,
    refresh: () => getExpensesDecisions(props.currentUser.token)

  },
  {
    id: 'pastToDecide',
    label: 'Past expenses Decided',
    show: renderLogic.renderExpenseExtra
  },
  {
    id: 'allExpenses',
    label: 'All expenses done',
    show: renderLogic.renderAll,
    refresh: () => getAllExpenses(props.currentUser.token),

  }
].filter((elem) => elem.show === true)

const refresh = async () => {
  const refreshPromises = currentTabs
    .map((tab) => tab.refresh?.())
    .filter(Boolean)

  await Promise.all(refreshPromises)
}

const activeTab = ref('activePersonal')

const onAction = async (expense: number, decision: Status) => {

  const saved = [...expensesToDecide.value]
  expensesToDecide.value = expensesToDecide.value.filter((num) => num.id !== expense)

  await decideExpense(currentUser.value!!.token, expense, decision)

  if (error.value !== null) {
    expensesToDecide.value = saved
  }
}

const onAllExpenses = async (expense: number) => {

  await vetoExpense(currentUser.value!!.token, expense)
}

const showButton = ref(false)
const buttonText = ref("Add New Expense")

const handleShowButton = () => {
  showButton.value = !showButton.value

  if (showButton.value) {
    buttonText.value = "Close New Expense"
  }
  else {
    buttonText.value = "Add New Expense"
  }
}

interface PendingAction {
  expId: number;
  decision: Status;
  type: number
}

const pendingAction = ref<PendingAction | null>(null)

const cancelAction = () => {
  pendingAction.value = null
}

const onDecision = (index: number, decision: Status, type: number) => {

  let expId = 0

  if (type === 1) {
    expId = expensesToDecide.value[index].id

  } else if (type === 2) {
    expId = allExpenses.value[index].id
  }

  pendingAction.value = { expId, decision, type }
}

const handleSentAction = () => {
  if (pendingAction.value?.type === 1) {
    onAction(pendingAction.value.expId, pendingAction.value.decision)
  } else {
    onAllExpenses(pendingAction.value!!.expId)
  }

  pendingAction.value = null
}

onMounted(async () => {
  await refresh()
})
</script>

<template>

  <div class="flex items-center justify-between">
    <BaseButton @click="handleShowButton" :text="buttonText" />

    <BaseButton @click="refresh" text="Refresh" />

  </div>
  <div v-show="showButton">
    <form @submit.prevent="postExpense(ammountDollars, reason, currentUser!!.token)"
      class="flex flex-wrap items-center gap-2.5 max-w-2xl">
      <div class="px-1 py-2">
        <h3 class="text-base font-semibold text-textColor tracking-wide">
          New Expense
        </h3>

      </div>
      <div class="flex-1 min-w-[180px]">
        <BaseInput v-model="reason" type="text" placeholder="Reason" />
      </div>

      <div class="w-33">
        <BaseInput v-model="ammountDollars" type="number" placeholder="Amount ($)" />
      </div>

      <div class="">
        <BaseButton text="Submit Request" :disabled="loading" type="submit" />
      </div>

      <p v-if="error" class="w-full text-xs text-red-400 mt-1">{{ error }}</p>
    </form>
  </div>


  <BaseNavigation v-model:active-tab="activeTab" :tabs="currentTabs" />

  <div class="h-px w-full bg-gradient-to-r from-transparent via-nuxtGreen/50 to-transparent"></div>

  <BasePlainTable v-if="activeTab === 'activePersonal'" :data="activePersonalExpenses" />

  <BasePlainTable v-if="activeTab === 'pastPersonal'" :data="pastPersonalExpenses" />

  <BaseExtenedTable @action="onDecision" v-if="activeTab === 'toDecide'" :data="expensesToDecide" />

  <BaseExtenedTable v-if="activeTab === 'pastToDecide'" :data="expensesDecided" :extra="true" />

  <BaseExtenedTable @action="onDecision" v-if="activeTab === 'allExpenses'" :data="allExpenses" :extra="true" />

  <BaseConfirmBox @submit="handleSentAction" @cancel="cancelAction" :pendingAction="pendingAction" />

</template>