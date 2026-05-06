import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useLearningStore = defineStore('learning', () => {
  const currentWordBookRef = uni.getStorageSync('currentWordBook')
  const currentWordBook = ref(currentWordBookRef ? JSON.parse(currentWordBookRef) : null)
  const learningSettingsRef = uni.getStorageSync('learningSettings')
  const learningSettings = ref(learningSettingsRef ? JSON.parse(learningSettingsRef) : {
    dailyNewWords: 20,
    groupSize: 10,
    reviewStrategy: 'wrong',
    learningTypes: [1, 2, 3, 4],
    reviewTypes: [2, 3, 4],
    reminderEnabled: false,
    reminderTime: '09:00',
    autoPlayAudio: false,
    preferredAccent: 'us'
  })

  function setCurrentWordBook(wordBook) {
    currentWordBook.value = wordBook
    if (wordBook) {
      uni.setStorageSync('currentWordBook', JSON.stringify(wordBook))
    } else {
      uni.removeStorageSync('currentWordBook')
    }
  }

  function updateSettings(settings) {
    learningSettings.value = { ...learningSettings.value, ...settings }
    uni.setStorageSync('learningSettings', JSON.stringify(learningSettings.value))
  }

  return {
    currentWordBook,
    learningSettings,
    setCurrentWordBook,
    updateSettings
  }
})
