package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 代码生成请求
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "代码生成请求")
public class CodeGenerationRequest {
    @Schema(description = "会话id")
    private String sessionId;
    
    @Schema(description = "自然语言描述")
    private String description;
    
    @Schema(description = "代码语言")
    private String language;
    
    @Schema(description = "大模型类型")
    private String modelType;
    
    @Schema(description = "是否需要校对")
    private boolean validate = true;
}
