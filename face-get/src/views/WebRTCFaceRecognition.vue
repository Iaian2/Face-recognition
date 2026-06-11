<template>
  <div class="face-app">
    <!-- 顶部标题栏 -->
    <header class="app-header">
      <h1 class="app-title">人脸识别系统</h1>
      <span class="app-subtitle">Face Recognition</span>
    </header>

    <!-- 主体：视频区居中 -->
    <div class="main-container">
      <!-- 识别结果提示条 -->
      <div class="result-bar" :class="{ matched: isMatched }">
        <span v-if="isMatched">{{ resultText }}</span>
        <span v-else>{{ resultText }}</span>
      </div>

      <!-- 视频预览区 -->
      <div class="video-wrapper">
        <video
          id="myVideo"
          muted
          loop
          playsinline
          @loadedmetadata="fnRun"
        ></video>
        <canvas id="myCanvas" />
        <canvas id="saveFace" />

        <!-- 未启动时的占位提示 -->
        <div v-if="!cameraOn" class="video-placeholder">
          <div class="placeholder-icon">📷</div>
          <p>点击下方按钮启动摄像头</p>
        </div>
      </div>

      <!-- 控制面板 -->
      <div class="control-panel">
        <div class="control-group">
          <button class="btn btn-primary" @click="fnOpen" :disabled="cameraOn">
            <span class="btn-icon">▶</span> 启动摄像头
          </button>
          <button class="btn btn-danger" @click="fnClose" :disabled="!cameraOn">
            <span class="btn-icon">⏹</span> 关闭摄像头
          </button>
        </div>

        <div class="control-group register-group">
          <input
            v-model="regName"
            placeholder="请输入姓名"
            class="name-input"
            :disabled="!cameraOn"
          />
          <button class="btn btn-success" @click="fnRegisterFace" :disabled="!cameraOn">
            <span class="btn-icon">✓</span> 注册人脸
          </button>
        </div>
      </div>
    </div>

    <!-- 底部信息 -->
    <footer class="app-footer">
      <p>基于 face-api.js · 纯浏览器端人脸检测 · 数据安全无忧</p>
    </footer>
  </div>
</template>

<script>
import * as faceapi from "face-api.js";
import axios from 'axios'

export default {
  name: "WebRTCFaceRecognition",
  data() {
    return {
      username: "123",
      regName: "",
      regDescriptor: null,
      nets: "tinyFaceDetector",
      options: null,
      withBoxes: true,
      detectFace: "detectSingleFace",
      detection: "landmark",
      videoEl: null,
      canvasEl: null,
      timeout: 0,
      cameraOn: false,
      resultText: "等待识别...",
      isMatched: false,
      constraints: {
        audio: false,
        video: {
          width: { min: 640, ideal: 1280, max: 1920 },
          height: { min: 480, ideal: 720, max: 1080 },
          frameRate: { min: 15, ideal: 30, max: 60 },
          facingMode: "user",
        },
      },
    };
  },
  mounted() {
    this.$nextTick(() => {
      this.fnInit();
    });
  },
  methods: {
    async fnInit() {
      await faceapi.nets[this.nets].loadFromUri("/models");
      await faceapi.loadFaceLandmarkModel("/models");
      await faceapi.loadFaceRecognitionModel("/models");
      await faceapi.loadFaceExpressionModel("/models");
      await faceapi.loadAgeGenderModel("/models");
      switch (this.nets) {
        case "ssdMobilenetv1":
          this.options = new faceapi.SsdMobilenetv1Options({ minConfidence: 0.5 });
          break;
        case "tinyFaceDetector":
          this.options = new faceapi.TinyFaceDetectorOptions({ inputSize: 512, scoreThreshold: 0.5 });
          break;
        case "mtcnn":
          this.options = new faceapi.MtcnnOptions({ minFaceSize: 20, scaleFactor: 0.709 });
          break;
      }
      this.videoEl = document.getElementById("myVideo");
      this.canvasEl = document.getElementById("myCanvas");
    },

    async fnRunFaceLandmark() {
      if (!this.videoEl || this.videoEl.paused) return clearTimeout(this.timeout);
      const result = await faceapi[this.detectFace](
        this.videoEl,
        this.options
      ).withFaceLandmarks().withFaceDescriptor();

      if (result && !this.videoEl.paused) {
        const dims = faceapi.matchDimensions(this.canvasEl, this.videoEl, true);
        const resizeResult = faceapi.resizeResults(result, dims);
        let ctx = this.canvasEl.getContext("2d");
        ctx.drawImage(this.videoEl, 0, 0);

        const descriptor = Array.from(result.descriptor);
        this.regDescriptor = descriptor;

        axios.post("http://localhost:8080/admin/facesearchByDescriptor", {
            descriptor: descriptor,
          })
          .then((response) => {
            let username = response.data.data.username;
            if (username) {
              this.resultText = "你好，" + username + " 同学 👋";
              this.isMatched = true;
            } else {
              this.resultText = "未识别到人脸";
              this.isMatched = false;
            }
          })
          .catch(() => {
            this.resultText = "识别服务异常";
            this.isMatched = false;
          });

        this.withBoxes
          ? faceapi.draw.drawDetections(this.canvasEl, resizeResult)
          : faceapi.draw.drawFaceLandmarks(this.canvasEl, resizeResult);
      } else {
        this.canvasEl.getContext("2d").clearRect(0, 0, this.canvasEl.width, this.canvasEl.height);
      }
      this.timeout = setTimeout(() => this.fnRunFaceLandmark());
    },

    fnRun() {
      if (this.detection === "landmark") this.fnRunFaceLandmark();
    },

    fnOpen() {
      if (typeof window.stream === "object") return;
      clearTimeout(this.timeout);
      this.timeout = setTimeout(() => {
        clearTimeout(this.timeout);
        navigator.mediaDevices
          .getUserMedia(this.constraints)
          .then(this.fnSuccess)
          .catch(this.fnError);
      }, 300);
    },

    fnSuccess(stream) {
      window.stream = stream;
      this.videoEl.srcObject = stream;
      this.videoEl.play();
      this.cameraOn = true;
    },

    fnError(error) {
      console.log(error);
      alert("无法获取摄像头: " + error);
    },

    fnClose() {
      this.canvasEl.getContext("2d").clearRect(0, 0, this.canvasEl.width, this.canvasEl.height);
      this.videoEl.pause();
      clearTimeout(this.timeout);
      if (typeof window.stream === "object") {
        window.stream.getTracks().forEach((track) => track.stop());
        window.stream = "";
        this.videoEl.srcObject = null;
      }
      this.cameraOn = false;
      this.resultText = "等待识别...";
      this.isMatched = false;
    },

    async fnRegisterFace() {
      if (!this.regName) { alert("请输入姓名"); return; }
      if (!this.regDescriptor) { alert("请先启动摄像头，确保人脸被检测到"); return; }
      try {
        const response = await axios.post("http://localhost:8080/admin/faceDesignByDescriptor", {
          username: this.regName,
          descriptor: Array.from(this.regDescriptor),
          sex: "未知"
        });
        if (response.data.success) {
          alert("注册成功：" + this.regName);
          this.regName = "";
        } else {
          alert("注册失败：" + response.data.message);
        }
      } catch (e) {
        console.error(e);
        alert("注册失败，请检查后端服务是否运行");
      }
    },
  },

  beforeDestroy() {
    this.fnClose();
  },
};
</script>

<style scoped>
/* ===== 全局重置 ===== */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.face-app {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f0c29, #302b63, #24243e);
  display: flex;
  flex-direction: column;
  align-items: center;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
  color: #fff;
  padding: 20px;
}

/* ===== 顶部标题 ===== */
.app-header {
  text-align: center;
  padding: 24px 0 16px;
}
.app-title {
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: 2px;
  background: linear-gradient(90deg, #42b983, #3db8d8);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.app-subtitle {
  font-size: 0.85rem;
  color: rgba(255,255,255,0.4);
  letter-spacing: 4px;
  text-transform: uppercase;
}

/* ===== 主体 ===== */
.main-container {
  width: 100%;
  max-width: 800px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

/* ===== 识别结果条 ===== */
.result-bar {
  width: 100%;
  padding: 14px 24px;
  border-radius: 12px;
  text-align: center;
  font-size: 1.2rem;
  font-weight: 600;
  letter-spacing: 1px;
  background: rgba(255,255,255,0.06);
  border: 1px solid rgba(255,255,255,0.1);
  color: rgba(255,255,255,0.5);
  transition: all 0.4s ease;
  backdrop-filter: blur(10px);
}
.result-bar.matched {
  background: rgba(66, 185, 131, 0.18);
  border-color: rgba(66, 185, 131, 0.4);
  color: #42b983;
  font-size: 1.4rem;
  box-shadow: 0 0 30px rgba(66, 185, 131, 0.15);
}

/* ===== 视频区域 ===== */
.video-wrapper {
  position: relative;
  width: 100%;
  max-width: 640px;
  aspect-ratio: 4 / 3;
  border-radius: 20px;
  overflow: hidden;
  background: #1a1a2e;
  box-shadow:
    0 20px 60px rgba(0,0,0,0.4),
    0 0 0 2px rgba(255,255,255,0.05),
    inset 0 0 0 1px rgba(255,255,255,0.03);
}

.video-wrapper video,
.video-wrapper canvas {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scaleX(-1);
}

.video-wrapper canvas {
  z-index: 2;
}

/* 未启动占位 */
.video-placeholder {
  position: absolute;
  inset: 0;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: rgba(255,255,255,0.35);
}
.placeholder-icon {
  font-size: 4rem;
}
.video-placeholder p {
  font-size: 0.95rem;
  letter-spacing: 1px;
}

/* ===== 控制面板 ===== */
.control-panel {
  width: 100%;
  max-width: 640px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.control-group {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.register-group {
  background: rgba(255,255,255,0.04);
  border-radius: 14px;
  padding: 16px;
  border: 1px solid rgba(255,255,255,0.06);
}

/* ===== 按钮 ===== */
.btn {
  height: 44px;
  padding: 0 24px;
  border: none;
  border-radius: 10px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.25s ease;
  color: #fff;
  outline: none;
}
.btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}
.btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.3);
}
.btn:active:not(:disabled) {
  transform: translateY(0);
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  box-shadow: 0 4px 15px rgba(59,130,246,0.3);
}
.btn-primary:hover:not(:disabled) {
  box-shadow: 0 8px 25px rgba(59,130,246,0.45);
}

.btn-danger {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  box-shadow: 0 4px 15px rgba(239,68,68,0.3);
}

.btn-success {
  background: linear-gradient(135deg, #42b983, #38a169);
  box-shadow: 0 4px 15px rgba(66,185,131,0.3);
  flex: 1;
  min-width: 120px;
}

.btn-icon {
  font-size: 0.9rem;
}

/* ===== 输入框 ===== */
.name-input {
  flex: 1;
  min-width: 160px;
  height: 44px;
  padding: 0 16px;
  border: 2px solid rgba(255,255,255,0.1);
  border-radius: 10px;
  background: rgba(255,255,255,0.06);
  color: #fff;
  font-size: 1rem;
  outline: none;
  transition: all 0.25s ease;
  letter-spacing: 1px;
}
.name-input:focus {
  border-color: #42b983;
  box-shadow: 0 0 0 3px rgba(66,185,131,0.15);
  background: rgba(255,255,255,0.1);
}
.name-input::placeholder {
  color: rgba(255,255,255,0.3);
}

/* ===== 底部 ===== */
.app-footer {
  margin-top: auto;
  padding: 20px 0 8px;
}
.app-footer p {
  font-size: 0.78rem;
  color: rgba(255,255,255,0.25);
  letter-spacing: 1px;
}
</style>
