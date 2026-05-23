<template>
  <div class="container">
    <header>
      <h1>Voice Analytics Platform</h1>
    </header>
    <main>
      <AudioWaveform />
    </main>
  </div>
</template>

<script setup lang="ts">
import AudioWaveform from './components/AudioWaveform.vue'
</script>

<style>
body {
  font-family: Arial, sans-serif;
  margin: 0;
  background-color: #f5f6fa;
}
.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}
header {
  text-align: center;
  margin-bottom: 2rem;
}
</style>
