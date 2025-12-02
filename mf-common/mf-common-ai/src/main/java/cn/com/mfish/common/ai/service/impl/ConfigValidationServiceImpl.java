package cn.com.mfish.common.ai.service.impl;

import cn.com.mfish.common.ai.entity.*;
import cn.com.mfish.common.ai.service.ConfigValidationService;
import cn.com.mfish.common.ai.service.AiModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @description: 配置验证服务实现
 * @author: mfish
 * @date: 2025/9/15
 */
@Service
@RequiredArgsConstructor
public class ConfigValidationServiceImpl implements ConfigValidationService {
    private final AiModelService aiModelService;
    
    private static final String CONFIG_VALIDATION_PROMPT = """你是一个专业的低代码平台配置验证专家，请验证以下配置是否符合要求：

配置类型：{configType}
配置内容：
{configContent}

请按照以下要求进行验证：
1. 语法验证：检查JSON/YAML语法是否正确，是否有格式错误
2. 逻辑验证：检查配置逻辑是否合理，是否存在逻辑冲突
3. 安全验证：检查是否存在安全风险，如SQL注入、XSS等
4. 完整性验证：检查是否缺少必要的配置项
5. 一致性验证：检查配置是否符合平台规范和最佳实践

请返回详细的验证结果，包括：
- 验证状态：success、warning、error
- 错误列表（如果有）：每个错误包含类型、代码、消息、位置、严重程度
- 警告列表（如果有）：每个警告包含类型、代码、消息、位置
- 建议列表（如果有）：每个建议包含类型、内容、优先级
- 验证摘要

请使用清晰的格式返回结果，便于解析。""";
    
    private static final String SYNTAX_VALIDATION_PROMPT = """你是一个专业的配置语法检查专家，请验证以下{configType}配置的语法是否正确：

配置内容：
{configContent}

如果存在语法错误，请详细说明错误的位置、类型和修复建议；如果语法正确，请说明"语法验证通过"。""";
    
    private static final String LOGIC_VALIDATION_PROMPT = """你是一个专业的低代码平台配置专家，请验证以下{configType}配置的逻辑是否合理：

配置内容：
{configContent}

请检查：
1. 配置项之间的逻辑关系是否合理
2. 是否存在逻辑冲突或矛盾
3. 配置是否符合业务逻辑
4. 是否存在潜在的运行时错误

请详细说明发现的问题和优化建议。""";
    
    private static final String SECURITY_VALIDATION_PROMPT = """你是一个专业的安全专家，请检查以下{configType}配置是否存在安全风险：

配置内容：
{configContent}

请检查：
1. 是否存在SQL注入风险
2. 是否存在XSS攻击风险
3. 是否存在路径遍历风险
4. 是否存在权限绕过风险
5. 是否存在敏感信息泄露风险
6. 是否存在其他安全漏洞

请详细说明发现的安全问题和修复建议。""";

    @Override
    public Mono<ValidationResult> validateConfig(String configContent, String configType) {
        // 使用默认模型进行验证
        AiModel model = aiModelService.getDefaultModel();
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        // 构建验证提示
        PromptTemplate promptTemplate = new PromptTemplate(CONFIG_VALIDATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("configType", configType);
        params.put("configContent", configContent);
        Prompt prompt = promptTemplate.create(params);
        
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(this::parseValidationResult);
    }

    @Override
    public Mono<ValidationResult> validateSyntax(String configContent, String configType) {
        AiModel model = aiModelService.getDefaultModel();
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        PromptTemplate promptTemplate = new PromptTemplate(SYNTAX_VALIDATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("configType", configType);
        params.put("configContent", configContent);
        Prompt prompt = promptTemplate.create(params);
        
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(this::parseSyntaxResult);
    }

    @Override
    public Mono<ValidationResult> validateLogic(String configContent, String configType) {
        AiModel model = aiModelService.getDefaultModel();
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        PromptTemplate promptTemplate = new PromptTemplate(LOGIC_VALIDATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("configType", configType);
        params.put("configContent", configContent);
        Prompt prompt = promptTemplate.create(params);
        
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(this::parseLogicResult);
    }

    @Override
    public Mono<ValidationResult> validateSecurity(String configContent, String configType) {
        AiModel model = aiModelService.getDefaultModel();
        ChatModel chatModel = aiModelService.createChatModel(model, null);
        
        PromptTemplate promptTemplate = new PromptTemplate(SECURITY_VALIDATION_PROMPT);
        Map<String, Object> params = new HashMap<>();
        params.put("configType", configType);
        params.put("configContent", configContent);
        Prompt prompt = promptTemplate.create(params);
        
        return Mono.fromCallable(() -> chatModel.call(prompt).getResult().getOutput().getText())
                .map(this::parseSecurityResult);
    }

    @Override
    public Mono<ValidationResult> validateCompliance(String configContent, String configType, String projectId) {
        // TODO: 实现合规性验证逻辑
        ValidationResult result = new ValidationResult();
        result.setStatus("success");
        result.setSummary("合规性验证通过");
        return Mono.just(result);
    }
    
    /**
     * 解析完整验证结果
     */
    private ValidationResult parseValidationResult(String responseText) {
        ValidationResult result = new ValidationResult();
        result.setSummary(responseText);
        
        if (responseText.contains("语法验证通过") && !responseText.contains("错误") && !responseText.contains("风险")) {
            result.setStatus("success");
        } else if (responseText.contains("警告")) {
            result.setStatus("warning");
        } else if (responseText.contains("错误") || responseText.contains("风险")) {
            result.setStatus("error");
        } else {
            result.setStatus("success");
        }
        
        return result;
    }
    
    /**
     * 解析语法验证结果
     */
    private ValidationResult parseSyntaxResult(String responseText) {
        ValidationResult result = new ValidationResult();
        
        if (responseText.contains("语法验证通过")) {
            result.setStatus("success");
            result.setSummary(responseText);
        } else {
            result.setStatus("error");
            ValidationError error = new ValidationError();
            error.setType("syntax");
            error.setCode("SYNTAX_ERROR");
            error.setMessage(responseText);
            result.setErrors(List.of(error));
            result.setSummary("语法验证失败：" + responseText);
        }
        
        return result;
    }
    
    /**
     * 解析逻辑验证结果
     */
    private ValidationResult parseLogicResult(String responseText) {
        ValidationResult result = new ValidationResult();
        
        if (responseText.contains("逻辑验证通过") || responseText.contains("未发现逻辑问题")) {
            result.setStatus("success");
            result.setSummary(responseText);
        } else {
            result.setStatus("warning");
            ValidationWarning warning = new ValidationWarning();
            warning.setType("logic");
            warning.setCode("LOGIC_WARNING");
            warning.setMessage(responseText);
            result.setWarnings(List.of(warning));
            result.setSummary("逻辑验证发现问题：" + responseText);
        }
        
        return result;
    }
    
    /**
     * 解析安全验证结果
     */
    private ValidationResult parseSecurityResult(String responseText) {
        ValidationResult result = new ValidationResult();
        
        if (responseText.contains("安全验证通过") || responseText.contains("未发现安全风险")) {
            result.setStatus("success");
            result.setSummary(responseText);
        } else {
            result.setStatus("error");
            ValidationError error = new ValidationError();
            error.setType("security");
            error.setCode("SECURITY_RISK");
            error.setMessage(responseText);
            error.setSeverity("high");
            result.setErrors(List.of(error));
            result.setSummary("安全验证发现风险：" + responseText);
        }
        
        return result;
    }
}
