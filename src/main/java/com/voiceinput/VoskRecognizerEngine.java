package com.voiceinput;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;

public class VoskRecognizerEngine {

    private Model model;
    private Gson gson;

    public VoskRecognizerEngine(String modelPath) {
        LibVosk.setLogLevel(LogLevel.WARNINGS);
        this.gson = new Gson();
        try {
            System.out.println("正在加载语音模型，请稍候 (" + modelPath + ")...");
            this.model = new Model(modelPath);
            System.out.println("服务端模型加载成功!");
        } catch (Exception e) {
            System.err.println("模型加载失败，请确保已下载Vosk中文模型并放置在正确目录：" + e.getMessage());
        }
    }

    public Model getModel() {
        return model;
    }

    public String parseResult(String jsonResult) {
        try {
            JsonObject jsonObject = gson.fromJson(jsonResult, JsonObject.class);
            if (jsonObject.has("text")) {
                String text = jsonObject.get("text").getAsString();
                return text.replaceAll("\\s+", ""); 
            } else if (jsonObject.has("partial")) {
                String partial = jsonObject.get("partial").getAsString();
                return partial.replaceAll("\\s+", "");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}
