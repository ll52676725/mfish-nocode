package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 验证建议
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "验证建议")
public class ValidationSuggestion {
    @Schema(description = "建议类型")
    private String type;
    
    @Schema(description = "建议内容")
    private String content;
    
    @Schema(description = "建议优先级")
    private String priority;
}
