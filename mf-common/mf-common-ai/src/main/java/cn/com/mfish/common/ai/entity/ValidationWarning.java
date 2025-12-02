package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 验证警告
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "验证警告")
public class ValidationWarning {
    @Schema(description = "警告类型")
    private String type;
    
    @Schema(description = "警告代码")
    private String code;
    
    @Schema(description = "警告消息")
    private String message;
    
    @Schema(description = "警告位置")
    private String location;
}
