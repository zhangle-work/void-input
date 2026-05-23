<template>
  <div class="audio-panel">
    <h2>Real-time Transcription</h2>
    <div class="controls">
      <button @click="startRecording" :disabled="isRecording">Start</button>
      <button @click="stopRecording" :disabled="!isRecording">Stop</button>
    </div>
    
    <!-- Canvas for Waveform -->
    <canvas ref="canvasRef" width="600" height="100" class="waveform"></canvas>
    
    <div class="transcript-box">
      <p v-for="(text, index) in transcripts" :key="index">{{ text }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onUnmounted } from 'vue'

const isRecording = ref(false)
const transcripts = ref<string[]>([])
const canvasRef = ref<HTMLCanvasElement | null>(null)

let mediaRecorder: MediaRecorder | null = null
let socket: WebSocket | null = null
let audioContext: AudioContext | null = null
let analyser: AnalyserNode | null = null
let animationFrameId: number

const drawWaveform = () => {
  if (!analyser || !canvasRef.value) return
  const canvas = canvasRef.value
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const bufferLength = analyser.frequencyBinCount
  const dataArray = new Uint8Array(bufferLength)

  const draw = () => {
    animationFrameId = requestAnimationFrame(draw)
    analyser!.getByteTimeDomainData(dataArray)

    ctx.fillStyle = 'rgb(245, 246, 250)'
    ctx.fillRect(0, 0, canvas.width, canvas.height)
    ctx.lineWidth = 2
    ctx.strokeStyle = 'rgb(0, 123, 255)'
    ctx.beginPath()

    const sliceWidth = canvas.width * 1.0 / bufferLength
    let x = 0

    for (let i = 0; i < bufferLength; i++) {
      const v = dataArray[i] / 128.0
      const y = v * canvas.height / 2

      if (i === 0) {
        ctx.moveTo(x, y)
      } else {
        ctx.lineTo(x, y)
      }
      x += sliceWidth
    }
    ctx.lineTo(canvas.width, canvas.height / 2)
    ctx.stroke()
  }
  draw()
}

const startRecording = async () => {
  if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
    alert("getUserMedia is not supported by your browser")
    return
  }

  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    
    // Setup Audio Context for Web Audio API (Waveform)
    audioContext = new window.AudioContext()
    analyser = audioContext.createAnalyser()
    const source = audioContext.createMediaStreamSource(stream)
    source.connect(analyser)
    drawWaveform()

    socket = new WebSocket('ws://localhost:8080/ws/audio')
    socket.onopen = () => {
      isRecording.value = true
      
      const options = { mimeType: 'audio/webm' };
      mediaRecorder = new MediaRecorder(stream, options)
      
      mediaRecorder.ondataavailable = (e) => {
        if (e.data.size > 0 && socket?.readyState === WebSocket.OPEN) {
          socket.send(e.data)
        }
      }
      
      mediaRecorder.start(250) // Adjust timeslice as needed
    }

    socket.onmessage = (event) => {
      const response = JSON.parse(event.data)
      if (response.text && response.text.trim().length > 0) {
        transcripts.value.push(response.text)
      }
    }
    
  } catch (err) {
    console.error("Error accessing microphone:", err)
  }
}

const stopRecording = () => {
  isRecording.value = false
  if (mediaRecorder) {
    mediaRecorder.stop()
    mediaRecorder.stream.getTracks().forEach(track => track.stop())
  }
  if (socket) {
    socket.close()
  }
  if (audioContext) {
    audioContext.close()
  }
  if (animationFrameId) {
    cancelAnimationFrame(animationFrameId)
  }
}

onUnmounted(() => {
  stopRecording()
})
</script>

<style scoped>
.audio-panel {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
}
.controls {
  margin-bottom: 20px;
}
button {
  padding: 10px 20px;
  margin-right: 10px;
  border: none;
  background-color: #007bff;
  color: white;
  border-radius: 4px;
  cursor: pointer;
}
button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
.waveform {
  width: 100%;
  height: 100px;
  background-color: #f8f9fa;
  border: 1px solid #e9ecef;
  margin-bottom: 20px;
  border-radius: 4px;
}
.transcript-box {
  min-height: 150px;
  background-color: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 4px;
  padding: 10px;
  max-height: 300px;
  overflow-y: auto;
}
.transcript-box p {
  margin: 0 0 10px 0;
  border-bottom: 1px dashed #ccc;
  padding-bottom: 5px;
}
</style>
