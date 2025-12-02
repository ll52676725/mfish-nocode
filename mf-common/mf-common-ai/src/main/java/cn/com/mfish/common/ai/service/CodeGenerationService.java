package cn.com.mfish.common.ai.service;

import cn.com.mfish.common.ai.entity.CodeGenerationRequest;
import cn.com.mfish.common.ai.entity.CodeGenerationResponse;
import cn.com.mfish.common.ai.entity.ConfigGenerationRequest;
import cn.com.mfish.common.ai.entity.ConfigGenerationResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * @description: 智能代码生成服务
 * @author: mfish
 * @date: 2025/9/15
 */
public interface CodeGenerationService {
    /**
     * 生成代码
     * @param request 代码生成请求
     * @return 代码生成响应
     */
    Mono<CodeGenerationResponse> generateCode(CodeGenerationRequest request);

    /**
     * 流式生成代码
     * @param request 代码生成请求
     * @return 流式代码生成响应
     */
    Flux<CodeGenerationResponse> streamGenerateCode(CodeGenerationRequest request);

    /**
     * 校对代码
     * @param code 代码内容
     * @param language 代码语言
     * @return 校对结果
     */
    Mono<String> validateCode(String code, String language);
    
    /**
     * 生成低代码平台配置
     * @param request 配置生成请求
     * @return 配置生成响应
     */
    Mono<ConfigGenerationResponse> generateConfig(ConfigGenerationRequest request);
    
    /**
     * 流式生成低代码平台配置
     * @param request 配置生成请求
     * @return 流式配置生成响应
     */
    Flux<ConfigGenerationResponse> streamGenerateConfig(ConfigGenerationRequest request);
}
