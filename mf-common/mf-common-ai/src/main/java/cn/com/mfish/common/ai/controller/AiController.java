package cn.com.mfish.common.ai.controller;

import cn.com.mfish.common.ai.entity.*;
import cn.com.mfish.common.ai.service.AiModelService;
import cn.com.mfish.common.ai.service.CodeGenerationService;
import cn.com.mfish.common.ai.service.ConfigValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * @description: AI服务接口控制器
 * @author: mfish
 * @date: 2025/9/15
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Tag(name = "AI服务接口", description = "AI代码生成、配置生成、模型管理等接口")
public class AiController {
    
    private final CodeGenerationService codeGenerationService;
    private final AiModelService aiModelService;
    private final ConfigValidationService configValidationService;
    
    /**
     * 代码生成接口
     * @param request 代码生成请求
     * @return 代码生成响应
     */
    @PostMapping("/generate-code")
    @Operation(summary = "代码生成", description = "根据描述生成指定语言的代码")
    public Mono<CodeGenerationResponse> generateCode(@RequestBody CodeGenerationRequest request) {
        return codeGenerationService.generateCode(request);
    }
    
    /**
     * 流式代码生成接口
     * @param request 代码生成请求
     * @return 流式代码生成响应
     */
    @PostMapping("/stream-generate-code")
    @Operation(summary = "流式代码生成", description = "流式生成代码，实时返回结果")
    public Flux<CodeGenerationResponse> streamGenerateCode(@RequestBody CodeGenerationRequest request) {
        return codeGenerationService.streamGenerateCode(request);
    }
    
    /**
     * 代码验证接口
     * @param code 代码内容
     * @param language 编程语言
     * @return 验证结果
     */
    @PostMapping("/validate-code")
    @Operation(summary = "代码验证", description = "验证代码的语法、逻辑和安全性")
    public Mono<String> validateCode(@RequestParam String code, @RequestParam String language) {
        return codeGenerationService.validateCode(code, language);
    }
    
    /**
     * 配置生成接口
     * @param request 配置生成请求
     * @return 配置生成响应
     */
    @PostMapping("/generate-config")
    @Operation(summary = "配置生成", description = "根据需求生成低代码平台配置")
    public Mono<ConfigGenerationResponse> generateConfig(@RequestBody ConfigGenerationRequest request) {
        return codeGenerationService.generateConfig(request);
    }
    
    /**
     * 流式配置生成接口
     * @param request 配置生成请求
     * @return 流式配置生成响应
     */
    @PostMapping("/stream-generate-config")
    @Operation(summary = "流式配置生成", description = "流式生成配置，实时返回结果")
    public Flux<ConfigGenerationResponse> streamGenerateConfig(@RequestBody ConfigGenerationRequest request) {
        return codeGenerationService.streamGenerateConfig(request);
    }
    
    /**
     * 配置验证接口
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    @PostMapping("/validate-config")
    @Operation(summary = "配置验证", description = "验证配置的完整性、正确性和安全性")
    public Mono<ValidationResult> validateConfig(@RequestParam String configContent, @RequestParam String configType) {
        return configValidationService.validateConfig(configContent, configType);
    }
    
    /**
     * 语法验证接口
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    @PostMapping("/validate-syntax")
    @Operation(summary = "语法验证", description = "验证配置的语法是否正确")
    public Mono<ValidationResult> validateSyntax(@RequestParam String configContent, @RequestParam String configType) {
        return configValidationService.validateSyntax(configContent, configType);
    }
    
    /**
     * 逻辑验证接口
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    @PostMapping("/validate-logic")
    @Operation(summary = "逻辑验证", description = "验证配置的逻辑是否合理")
    public Mono<ValidationResult> validateLogic(@RequestParam String configContent, @RequestParam String configType) {
        return configValidationService.validateLogic(configContent, configType);
    }
    
    /**
     * 安全验证接口
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    @PostMapping("/validate-security")
    @Operation(summary = "安全验证", description = "验证配置的安全性")
    public Mono<ValidationResult> validateSecurity(@RequestParam String configContent, @RequestParam String configType) {
        return configValidationService.validateSecurity(configContent, configType);
    }
    
    /**
     * 合规性验证接口
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    @PostMapping("/validate-compliance")
    @Operation(summary = "合规性验证", description = "验证配置是否符合平台规范和最佳实践")
    public Mono<ValidationResult> validateCompliance(@RequestParam String configContent, @RequestParam String configType) {
        return configValidationService.validateCompliance(configContent, configType);
    }
    
    /**
     * 获取所有模型
     * @return 模型列表
     */
    @GetMapping("/models")
    @Operation(summary = "获取所有模型", description = "获取可用的AI模型列表")
    public List<AiModel> getAllModels() {
        return aiModelService.getAllModels();
    }
    
    /**
     * 根据ID获取模型
     * @param modelId 模型ID
     * @return 模型配置
     */
    @GetMapping("/models/{modelId}")
    @Operation(summary = "获取模型", description = "根据ID获取模型配置")
    public AiModel getModelById(@PathVariable String modelId) {
        return aiModelService.getModelById(modelId);
    }
    
    /**
     * 根据类型获取模型
     * @param type 模型类型
     * @return 模型列表
     */
    @GetMapping("/models/type/{type}")
    @Operation(summary = "按类型获取模型", description = "根据类型获取模型列表")
    public List<AiModel> getModelsByType(@PathVariable String type) {
        return aiModelService.getModelsByType(type);
    }
    
    /**
     * 获取默认模型
     * @return 默认模型配置
     */
    @GetMapping("/models/default")
    @Operation(summary = "获取默认模型", description = "获取默认使用的模型配置")
    public AiModel getDefaultModel() {
        return aiModelService.getDefaultModel();
    }
    
    /**
     * 添加模型
     * @param model 模型配置
     * @return 添加后的模型
     */
    @PostMapping("/models")
    @Operation(summary = "添加模型", description = "添加新的AI模型")
    public AiModel addModel(@RequestBody AiModel model) {
        return aiModelService.addModel(model);
    }
    
    /**
     * 更新模型
     * @param model 模型配置
     * @return 更新后的模型
     */
    @PutMapping("/models")
    @Operation(summary = "更新模型", description = "更新已有的AI模型")
    public AiModel updateModel(@RequestBody AiModel model) {
        return aiModelService.updateModel(model);
    }
    
    /**
     * 删除模型
     * @param modelId 模型ID
     * @return 删除是否成功
     */
    @DeleteMapping("/models/{modelId}")
    @Operation(summary = "删除模型", description = "删除指定的AI模型")
    public boolean deleteModel(@PathVariable String modelId) {
        return aiModelService.deleteModel(modelId);
    }
    
    /**
     * 启用/禁用模型
     * @param modelId 模型ID
     * @param enabled 是否启用
     * @return 操作是否成功
     */
    @PutMapping("/models/{modelId}/enable")
    @Operation(summary = "启用/禁用模型", description = "启用或禁用指定的AI模型")
    public boolean enableModel(@PathVariable String modelId, @RequestParam boolean enabled) {
        return aiModelService.enableModel(modelId, enabled);
    }
}