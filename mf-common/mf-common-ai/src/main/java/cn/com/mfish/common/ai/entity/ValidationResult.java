package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: 配置验证结果
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "配置验证结果")
public class ValidationResult {
    @Schema(description = "验证状态")
    private String status;
    
    @Schema(description = "验证错误列表")
    private List<ValidationError> errors;
    
    @Schema(description = "验证警告列表")
    private List<ValidationWarning> warnings;
    
    @Schema(description = "验证建议列表")
    private List<ValidationSuggestion> suggestions;
    
    @Schema(description = "验证摘要")
    private String summary;
}
