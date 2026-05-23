package com.voiceinput.handler;

import com.voiceinput.VoskRecognizerEngine;
import com.voiceinput.domain.audio.model.AudioRecord;
import com.voiceinput.domain.audio.repository.AudioRecordRepository;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;
import org.vosk.Recognizer;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AudioWebSocketHandler extends BinaryWebSocketHandler {

    // 全局识别引擎，仅需初始化一次模型
    private VoskRecognizerEngine engine;
    
    @Autowired
    private AudioRecordRepository audioRecordRepository;

    // 为每个在线会话保存一个专用的 Recognizer
    private static final Map<String, Recognizer> recognizerMap = new ConcurrentHashMap<>();
    
    // 保存每个会话积累累加的完整文本
    private static final Map<String, StringBuilder> sessionTextMap = new ConcurrentHashMap<>();

    public AudioWebSocketHandler() {
        // 需前往 https://alphacephei.com/vosk/models 下载 vosk-model-small-cn-0.22.2
        // 这里默认放在项目的 model 文件夹
        System.out.println("正在初始化 WebSocket 语音识别引擎...");
        try {
            this.engine = new VoskRecognizerEngine("model");
        } catch (Exception e) {
            System.err.println("Vosk引擎初始化失败！" + e.getMessage());
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("前端连接成功: " + session.getId());
        if (engine != null) {
            // WebAudio 通常采集 16000Hz (需在前端保证传递的是单声道 16kHz 16位PCM深度的数据流)
            // 手动创建对应频率的识别器
            Recognizer rec = new Recognizer(engine.getModel(), 16000.0f);
            recognizerMap.put(session.getId(), rec);
            sessionTextMap.put(session.getId(), new StringBuilder());
        }
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws Exception {
        Recognizer rec = recognizerMap.get(session.getId());
        if (rec == null) return;

        ByteBuffer payload = message.getPayload();
        byte[] data = new byte[payload.remaining()];
        payload.get(data);

        // 如果识别到音频流有完整句子，返回解析文本
        if (rec.acceptWaveForm(data, data.length)) {
            String result = engine.parseResult(rec.getResult());
            if (!result.isEmpty()) {
                sessionTextMap.get(session.getId()).append(result).append(" ");
                session.sendMessage(new TextMessage("{\"type\": \"final\", \"text\": \"" + result + "\"}"));
            }
        } else {
            // 发送断点分词的部分识别结果（带来更低延迟的打字机特效体验）
            String partial = engine.parseResult(rec.getPartialResult());
            if (!partial.isEmpty()) {
                session.sendMessage(new TextMessage("{\"type\": \"partial\", \"text\": \"" + partial + "\"}"));
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("前端断开连接: " + session.getId());
        Recognizer rec = recognizerMap.remove(session.getId());
        if (rec != null) {
            String finalResult = engine.parseResult(rec.getResult());
            StringBuilder sb = sessionTextMap.remove(session.getId());
            if (!finalResult.isEmpty() && sb != null) {
                sb.append(finalResult);
            }
            
            // 将转录文本保存到数据库
            if (sb != null && sb.length() > 0) {
                AudioRecord record = new AudioRecord();
                // 默认分配给 用户1 (实际项目中应从 session 的 attributes/JWT 中提取用户 ID)
                record.setUserId(1L);
                record.setTranscribedText(sb.toString().trim());
                record.setDurationSeconds(0); // 暂时不计算时长
                audioRecordRepository.save(record);
                System.out.println("成功保存记录到数据库，内容：" + record.getTranscribedText());
            }
            rec.close();
        }
    }
}
