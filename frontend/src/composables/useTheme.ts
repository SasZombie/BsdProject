import { ref, watch } from "vue";

export const theme = ref<"light" | "dark">("light");
watch(
  theme,
  (newTheme) => {
    if (typeof document !== 'undefined') {
      document.documentElement.setAttribute('data-theme', newTheme)
    }
  },
  { immediate: true }
)

export const useTheme = () => {

  const toggleTheme = () => {
    theme.value = theme.value === "light" ? "dark" : "light";
  };
  return {
    theme,
    toggleTheme
  };
};
