package cn.com.mfish.common.ai.service.impl;

import cn.com.mfish.common.ai.entity.*;
import cn.com.mfish.common.ai.service.CodeGenerationService;
import cn.com.mfish.common.ai.service.AiModelService;
import cn.com.mfish.common.ai.service.ConfigValidationService;
import cn.com.mfish.common.core.utils.StringUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * @description: 智能代码生成服务实现
 * @author: mfish
 * @date: 2025/9/15
 */
@Service
@RequiredArgsConstructor
public class CodeGenerationServiceImpl implements CodeGenerationService {
    private final AiModelService aiModelService;
    private final ConfigValidationService configValidationService;
    private final ObjectMapper objectMapper;

    
    private static final String CODE_GENERATION_PROMPT = """
你是一个专业的代码生成助手，请根据以下自然语言描述生成符合要求的代码：

描述：{description}

代码语言：{language}

要求：
1. 代码必须符合所选语言的语法规范
2. 代码结构清晰，注释完整
3. 代码具有可运行性
4. 如果需要导入依赖，请列出所有必要的依赖
5. 代码应该解决描述中的问题，并且满足所有要求

请直接返回代码，不需要其他解释。
""";
    
    private static final String CODE_VALIDATION_PROMPT = """
你是一个专业的代码审查助手，请检查以下代码是否符合要求：

代码内容：
{code}

代码语言：{language}

要求：
1. 检查代码是否存在语法错误
2. 检查代码是否存在逻辑错误
3. 检查代码是否符合最佳实践
4. 检查代码是否存在安全隐患
5. 检查代码是否具有可维护性

请返回详细的审查结果，包括：
- 语法错误（如果有）
- 逻辑错误（如果有）
- 最佳实践建议
- 安全隐患（如果有）
- 可维护性建议

如果代码没有问题，请返回"代码符合要求"。
""";
    
    private static final String CONFIG_GENERATION_PROMPT = """你是一个专业的低代码平台配置生成专家，请根据以下需求生成配置：

项目ID：{projectId}
功能名称：{functionName}
功能描述：{description}
配置类型：{configType}
配置模板：{template}
自定义参数：{params}

请按照以下要求生成配置：
1. 配置格式必须严格符合{configType}规范（JSON/YAML格式）
2. 配置必须实现描述中的所有功能需求
3. 配置必须符合低代码平台的最佳实践
4. 配置必须包含所有必要的配置项
5. 配置逻辑必须合理，不能存在冲突
6. 如果有模板，请基于模板进行扩展和修改
7. 如果有自定义参数，请将其融入配置中

请直接返回配置内容，不需要任何解释。""";

    @Override
    public Mono<CodeGenerationResponse> generateCode(CodeGenerationRequest request) {
        // 构建代码生成提示
        PromptTemplate promptTemplate = new PromptTemplate(CODE_GENERATION_PROMPT);
        Map<String, Object> model = new HashMap<>();
        model.put("description", request.getDescription());
        model.put("language", request.getLanguage());
        Prompt prompt = promptTemplate.create(model);
        
        // 调用大模型生成代码
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(code -> {
                    CodeGenerationResponse response = new CodeGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setCode(code);
                    response.setLanguage(request.getLanguage());
                    response.setModelType(request.getModelType());
                    response.setSuccess(true);
                    return response;
                })
                // 如果需要校对代码
                .flatMap(response -> {
                    if (request.isValidate()) {
                        return validateCode(response.getCode(), response.getLanguage())
                                .map(validationResult -> {
                                    response.setValidationResult(validationResult);
                                    // 如果校对结果不为空且不是"代码符合要求"，则认为代码有问题
                                    if (StringUtils.isNotEmpty(validationResult) && !"代码符合要求".equals(validationResult)) {
                                        response.setSuccess(false);
                                    }
                                    return response;
                                });
                    }
                    return Mono.just(response);
                })
                .onErrorResume(e -> {
                    CodeGenerationResponse response = new CodeGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setSuccess(false);
                    response.setErrorMessage(e.getMessage());
                    return Mono.just(response);
                });
    }

    @Override
    public Flux<CodeGenerationResponse> streamGenerateCode(CodeGenerationRequest request) {
        // 构建代码生成提示
        PromptTemplate promptTemplate = new PromptTemplate(CODE_GENERATION_PROMPT);
        Map<String, Object> model = new HashMap<>();
        model.put("description", request.getDescription());
        model.put("language", request.getLanguage());
        Prompt prompt = promptTemplate.create(model);
        
        // 流式调用大模型生成代码
        return chatModel.stream(prompt)
                .map(resp -> {
                    String code = resp.getResult().getOutput().getText();
                    CodeGenerationResponse response = new CodeGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setCode(code);
                    response.setLanguage(request.getLanguage());
                    response.setModelType(request.getModelType());
                    response.setSuccess(true);
                    return response;
                })
                .onErrorResume(e -> {
                    CodeGenerationResponse response = new CodeGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setSuccess(false);
                    response.setErrorMessage(e.getMessage());
                    return Flux.just(response);
                });
    }

    @Override
    public Mono<String> validateCode(String code, String language) {
        // 使用默认模型进行代码验证
        AiModel model = aiModelService.getDefaultModel();
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        // 构建代码验证提示
        PromptTemplate promptTemplate = new PromptTemplate(CODE_VALIDATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("code", code);
        params.put("language", language);
        Prompt prompt = promptTemplate.create(params);
        
        // 调用大模型验证代码
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText());
    }

    @Override
    public Mono<ConfigGenerationResponse> generateConfig(ConfigGenerationRequest request) {
        // 获取模型配置
        AiModel model = request.getModelId() != null 
                ? aiModelService.getModelById(request.getModelId()) 
                : aiModelService.getDefaultModel();
        
        if (model == null) {
            ConfigGenerationResponse response = new ConfigGenerationResponse();
            response.setSessionId(request.getSessionId());
            response.setSuccess(false);
            response.setErrorMessage("Model not found: " + request.getModelId());
            return Mono.just(response);
        }
        
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        // 构建配置生成提示
        PromptTemplate promptTemplate = new PromptTemplate(CONFIG_GENERATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("projectId", request.getProjectId());
        params.put("functionName", request.getFunctionName());
        params.put("description", request.getDescription());
        params.put("configType", request.getConfigType());
        params.put("template", request.getTemplate() != null ? request.getTemplate() : "无");
        params.put("params", request.getParams() != null ? request.getParams().toString() : "无");
        
        Prompt prompt = promptTemplate.create(params);
        
        // 调用大模型生成配置
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(configContent -> {
                    ConfigGenerationResponse response = new ConfigGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setProjectId(request.getProjectId());
                    response.setFunctionName(request.getFunctionName());
                    response.setConfigType(request.getConfigType());
                    response.setConfigContent(configContent);
                    response.setModelId(model.getId());
                    response.setSuccess(true);
                    return response;
                })
                // 验证配置
                .flatMap(response -> {
                    if (request.isValidate()) {
                        return configValidationService.validateConfig(response.getConfigContent(), response.getConfigType())
                                .map(validationResult -> {
                                    response.setValidationResult(validationResult);
                                    // 如果验证结果有错误，则认为生成失败
                                    if ("error".equals(validationResult.getStatus())) {
                                        response.setSuccess(false);
                                        response.setErrorMessage(validationResult.getSummary());
                                    }
                                    return response;
                                });
                    }
                    return Mono.just(response);
                })
                .onErrorResume(e -> {
                    ConfigGenerationResponse response = new ConfigGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setProjectId(request.getProjectId());
                    response.setFunctionName(request.getFunctionName());
                    response.setConfigType(request.getConfigType());
                    response.setSuccess(false);
                    response.setErrorMessage(e.getMessage());
                    return Mono.just(response);
                });
    }

    @Override
    public Flux<ConfigGenerationResponse> streamGenerateConfig(ConfigGenerationRequest request) {
        // 获取模型配置
        AiModel model = request.getModelId() != null 
                ? aiModelService.getModelById(request.getModelId()) 
                : aiModelService.getDefaultModel();
        
        if (model == null) {
            ConfigGenerationResponse response = new ConfigGenerationResponse();
            response.setSessionId(request.getSessionId());
            response.setSuccess(false);
            response.setErrorMessage("Model not found: " + request.getModelId());
            return Flux.just(response);
        }
        
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        // 构建配置生成提示
        PromptTemplate promptTemplate = new PromptTemplate(CONFIG_GENERATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("projectId", request.getProjectId());
        params.put("functionName", request.getFunctionName());
        params.put("description", request.getDescription());
        params.put("configType", request.getConfigType());
        params.put("template", request.getTemplate() != null ? request.getTemplate() : "无");
        params.put("params", request.getParams() != null ? request.getParams().toString() : "无");
        
        Prompt prompt = promptTemplate.create(params);
        
        // 流式调用大模型生成配置
        return chatModel.stream(prompt)
                .map(resp -> {
                    String configContent = resp.getResult().getOutput().getText();
                    ConfigGenerationResponse response = new ConfigGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setProjectId(request.getProjectId());
                    response.setFunctionName(request.getFunctionName());
                    response.setConfigType(request.getConfigType());
                    response.setConfigContent(configContent);
                    response.setModelId(model.getId());
                    response.setSuccess(true);
                    return response;
                })
                .onErrorResume(e -> {
                    ConfigGenerationResponse response = new ConfigGenerationResponse();
                    response.setSessionId(request.getSessionId());
                    response.setProjectId(request.getProjectId());
                    response.setFunctionName(request.getFunctionName());
                    response.setConfigType(request.getConfigType());
                    response.setSuccess(false);
                    response.setErrorMessage(e.getMessage());
                    return Flux.just(response);
                });
    }
}
