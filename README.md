# 🎙️ 智能语音分析与协同平台 (Intelligent Voice Analysis & Collaboration Platform)

本项目已从早期的“极速本地语音输入法”演进成为一个**前后端分离、支持多模块、拥有复杂业务逻辑的企业级架构平台**。全新的架构基于领域驱动设计（DDD），结合了现代前端技术栈与持久化数据库。

## ✨ 核心特性演进

- **双引擎强驱动**：后端核心采用 Java (Spring Boot) 处理复杂的 WebSocket 全双工长连接，识别底层依然以 **本地私有化 Vosk 离线模型** 为核心，保障极致隐私。
- **现代化数据持久化**：告别“纯工具化”应用的阅后即焚问题，引入了 **Spring Data JPA**，并具备 `User` 用户体系和 `AudioRecord` 会话日志档案，每一次转录结果与音频存根均被结构化存储。
- **声纹可视化与专业工作台**：前端彻底重构！从纯 HTML 单点文件升级为基于 **Vue 3 + Vite + TypeScript** 构建的现代化单页应用（SPA）。新增了实时波形动态绘制组件（Web Audio API）。
- **微服务级架构骨架**：业务模块按职能解耦。不仅包括已有的 `AudioWebSocketHandler` 的流式语音接收，架构上更为日后的 NLP 文本纠错、大文件异步消息队列上传（RabbitMQ）、和文件存储（MinIO）铺平了道路。

## 🏗️ 全新技术栈

### 后端支持 (Backend)
- **核心框架**: Java 11+, Spring Boot 2.7.x
- **持久层机制**: Spring Data JPA + Hibernate
- **数据库**: H2 Database (开发极速内存部署模式，生产可平滑切换 MySQL/PostgreSQL)
- **实时通信**: WebSocket + Binary WebAudio 流处理
- **AI 引擎**: Vosk (Java Wrapper)

### 前端工程 (Frontend)
- **核心框架**: Vue 3 (Composition API / `<script setup>`)
- **构建工具**: Vite
- **开发语言**: TypeScript
- **特色组件**: HTML5 Canvas 波形分析、Web MediaRecorder 流直发

## 🚀 项目目录与设计规范

```text
├── frontend/                   # 全新拆分的前端工程 (Vue 3)
│   ├── src/
│   │   ├── components/
│   │   │   └── AudioWaveform.vue # 包含实时录音、流式切片与声波绘制的可重用组件
│   │   ├── App.vue             # 主应用入口
│   │   └── main.ts             # 挂载渲染的程序启动点
│   ├── package.json
│   └── vite.config.ts          # 反向代理配置，连接后端 ws:// 与 http://
│
├── src/main/java/com/voiceinput/ 
│   ├── domain/                 # 领域层驱动 (DDD 规范级结构)
│   │   ├── user/               # 用户模块 (实体与 Repository)
│   │   └── audio/              # 音频资产模块 (转录存档落盘与数据库关联)
│   ├── config/
│   │   └── WebSocketConfig.java # 注册双向通道
│   ├── handler/
│   │   └── AudioWebSocketHandler.java # WebSocket控制器与落盘逻辑管理
│   └── VoiceInputApplication.java     # 主启动类
│
├── model/                      # 离线语音算法模型目录
└── pom.xml                     # Maven 依赖声明与打包配置
```

## 🛠️ 环境部署与运行指南

本项目分为前端与后端两部分，由于实现了深度前后端解耦，建议在独立终端运行各自的服务。

### 1. 准备离线大模型
在项目根目录（`pom.xml` 同级）创建 `model` 文件夹，按照 [Vosk 官网 (vosk-model-small-cn)](https://alphacephei.com/vosk/models) 的提示，将轻量级中文模型提取其中。

### 2. 启动 Spring Boot 后端
在集成开发环境（如 IDEA 或 VS Code Java）中直接运行 `VoiceInputApplication.java`。
或准备好 Maven 的情况下通过命令行启动：
```bash
mvn clean spring-boot:run
```
> **提示**：后端运行在 `8080` 端口。你可通过浏览器访问内置数据库管理台：
> URL: `http://localhost:8080/h2-console`  
> JDBC URL: `jdbc:h2:mem:voicedb` (无需密码)

### 3. 安装并启动 Vue3 前端
由于采用了 Vite 构建现代工程，机器需提前安装配置 `Node.js`。
开启单独的终端，依次执行：
```bash
cd frontend
npm install
npm run dev
```
> **体验说明**：在浏览器打开前端给出的 Local 地址（通常是 `http://localhost:3000`）。
> 点击 **Start** 授权麦克风并讲话。你会看到实时刷新的声音波形和打字机特效返回的文字。停止录音后，本次会谈将自动打包并存入后端 H2 数据库！
