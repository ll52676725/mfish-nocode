package cn.com.mfish.common.ai.service;

import cn.com.mfish.common.ai.entity.ValidationResult;
import reactor.core.publisher.Mono;

/**
 * @description: 配置验证服务
 * @author: mfish
 * @date: 2025/9/15
 */
public interface ConfigValidationService {
    /**
     * 验证低代码平台配置
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 验证结果
     */
    Mono<ValidationResult> validateConfig(String configContent, String configType);
    
    /**
     * 验证配置语法
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 语法验证结果
     */
    Mono<ValidationResult> validateSyntax(String configContent, String configType);
    
    /**
     * 验证配置逻辑
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 逻辑验证结果
     */
    Mono<ValidationResult> validateLogic(String configContent, String configType);
    
    /**
     * 验证配置安全性
     * @param configContent 配置内容
     * @param configType 配置类型
     * @return 安全性验证结果
     */
    Mono<ValidationResult> validateSecurity(String configContent, String configType);
    
    /**
     * 验证配置合规性
     * @param configContent 配置内容
     * @param configType 配置类型
     * @param projectId 项目ID
     * @return 合规性验证结果
     */
    Mono<ValidationResult> validateCompliance(String configContent, String configType, String projectId);
}
