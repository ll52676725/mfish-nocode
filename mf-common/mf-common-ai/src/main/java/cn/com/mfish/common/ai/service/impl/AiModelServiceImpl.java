package cn.com.mfish.common.ai.service.impl;

import cn.com.mfish.common.ai.entity.AiModel;
import cn.com.mfish.common.ai.entity.ModelParams;
import cn.com.mfish.common.ai.service.AiModelService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: AI模型管理服务实现
 * @author: mfish
 * @date: 2025/9/15
 */
@Service
public class AiModelServiceImpl implements AiModelService {
    private final Map<String, AiModel> modelCache = new ConcurrentHashMap<>();
    
    // 初始化默认模型
    public AiModelServiceImpl() {
        // 添加默认Ollama模型
        AiModel ollamaModel = new AiModel();
        ollamaModel.setId("ollama-default");
        ollamaModel.setName("Ollama Default");
        ollamaModel.setType("chat");
        ollamaModel.setProvider("ollama");
        ollamaModel.setBaseUrl("http://localhost:11434");
        ollamaModel.setDefaultParams(new ModelParams()
                .setMaxTokens(4096)
                .setTemperature(0.7f)
                .setTopP(0.9f)
                .setTopK(40)
                .setRepetitionPenalty(1.1f));
        modelCache.put(ollamaModel.getId(), ollamaModel);
        
        // 添加默认OpenAI模型
        AiModel openaiModel = new AiModel();
        openaiModel.setId("openai-gpt-4");
        openaiModel.setName("OpenAI GPT-4");
        openaiModel.setType("chat");
        openaiModel.setProvider("openai");
        openaiModel.setBaseUrl("https://api.openai.com/v1");
        openaiModel.setDefaultParams(new ModelParams()
                .setMaxTokens(8192)
                .setTemperature(0.7f)
                .setTopP(0.9f)
                .setRepetitionPenalty(1.0f));
        modelCache.put(openaiModel.getId(), openaiModel);
    }

    @Override
    public List<AiModel> getAllModels() {
        return new ArrayList<>(modelCache.values());
    }

    @Override
    public AiModel getModelById(String modelId) {
        return modelCache.get(modelId);
    }

    @Override
    public List<AiModel> getModelsByType(String type) {
        List<AiModel> result = new ArrayList<>();
        for (AiModel model : modelCache.values()) {
            if (type.equals(model.getType())) {
                result.add(model);
            }
        }
        return result;
    }

    @Override
    public AiModel getDefaultModel() {
        return modelCache.get("ollama-default");
    }

    @Override
    public AiModel addModel(AiModel model) {
        modelCache.put(model.getId(), model);
        return model;
    }

    @Override
    public AiModel updateModel(AiModel model) {
        modelCache.put(model.getId(), model);
        return model;
    }

    @Override
    public boolean deleteModel(String modelId) {
        return modelCache.remove(modelId) != null;
    }

    @Override
    public boolean enableModel(String modelId, boolean enabled) {
        AiModel model = modelCache.get(modelId);
        if (model != null) {
            model.setEnabled(enabled);
            return true;
        }
        return false;
    }

    @Override
    public ChatModel createChatModel(AiModel model, ModelParams params) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }
        
        // 合并默认参数和自定义参数
        ModelParams finalParams = mergeParams(model.getDefaultParams(), params);
        
        switch (model.getProvider().toLowerCase()) {
            case "ollama":
                OllamaApi ollamaApi = new OllamaApi(model.getBaseUrl());
                return new OllamaChatModel(ollamaApi);
            
            case "openai":
                OpenAiApi openaiApi = new OpenAiApi(model.getBaseUrl(), model.getApiKey());
                return new OpenAiChatModel(openaiApi);
            
            default:
                throw new IllegalArgumentException("Unsupported model provider: " + model.getProvider());
        }
    }
    
    private ModelParams mergeParams(ModelParams defaultParams, ModelParams customParams) {
        if (customParams == null) {
            return defaultParams;
        }
        
        ModelParams result = new ModelParams();
        if (customParams.getMaxTokens() != null) {
            result.setMaxTokens(customParams.getMaxTokens());
        } else if (defaultParams != null) {
            result.setMaxTokens(defaultParams.getMaxTokens());
        }
        
        if (customParams.getTemperature() != null) {
            result.setTemperature(customParams.getTemperature());
        } else if (defaultParams != null) {
            result.setTemperature(defaultParams.getTemperature());
        }
        
        if (customParams.getTopP() != null) {
            result.setTopP(customParams.getTopP());
        } else if (defaultParams != null) {
            result.setTopP(defaultParams.getTopP());
        }
        
        if (customParams.getTopK() != null) {
            result.setTopK(customParams.getTopK());
        } else if (defaultParams != null) {
            result.setTopK(defaultParams.getTopK());
        }
        
        if (customParams.getRepetitionPenalty() != null) {
            result.setRepetitionPenalty(customParams.getRepetitionPenalty());
        } else if (defaultParams != null) {
            result.setRepetitionPenalty(defaultParams.getRepetitionPenalty());
        }
        
        if (customParams.getSystemPrompt() != null) {
            result.setSystemPrompt(customParams.getSystemPrompt());
        } else if (defaultParams != null) {
            result.setSystemPrompt(defaultParams.getSystemPrompt());
        }
        
        return result;
    }

    @Override
    public String getProvider(String modelId) {
        AiModel model = modelCache.get(modelId);
        return model != null ? model.getProvider() : null;
    }
}
