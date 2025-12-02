package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 验证错误
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "验证错误")
public class ValidationError {
    @Schema(description = "错误类型")
    private String type;
    
    @Schema(description = "错误代码")
    private String code;
    
    @Schema(description = "错误消息")
    private String message;
    
    @Schema(description = "错误位置")
    private String location;
    
    @Schema(description = "严重程度")
    private String severity;
}
