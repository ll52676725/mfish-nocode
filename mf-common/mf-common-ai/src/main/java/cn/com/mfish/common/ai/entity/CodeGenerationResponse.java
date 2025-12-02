package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 代码生成响应
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "代码生成响应")
public class CodeGenerationResponse {
    @Schema(description = "会话id")
    private String sessionId;
    
    @Schema(description = "生成的代码")
    private String code;
    
    @Schema(description = "代码语言")
    private String language;
    
    @Schema(description = "大模型类型")
    private String modelType;
    
    @Schema(description = "校对结果")
    private String validationResult;
    
    @Schema(description = "是否成功")
    private boolean success;
    
    @Schema(description = "错误信息")
    private String errorMessage;
}
