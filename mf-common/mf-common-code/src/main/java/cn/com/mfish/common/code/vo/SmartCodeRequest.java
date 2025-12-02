package cn.com.mfish.common.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @description: 智能代码生成请求
 * @author: mfish
 * @date: 2025-09-26
 * @version: V2.2.0
 */
@Data
@Schema(description = "智能代码生成请求")
public class SmartCodeRequest {
    @Schema(description = "模型类型，支持openai/ollama")
    private String modelType = "openai";
    
    @Schema(description = "具体模型名称，如gpt-4o、llama3、qwen2等")
    private String modelName;
    
    @Schema(description = "自然语言描述")
    private String prompt;
    
    @Schema(description = "代码类型，如Java/JavaScript/Vue等")
    private String codeType;
    
    @Schema(description = "是否需要校对")
    private boolean needCheck = true;
}
