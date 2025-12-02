package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Map;

/**
 * @description: 低代码平台配置生成响应
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "低代码平台配置生成响应")
public class ConfigGenerationResponse {
    @Schema(description = "会话ID")
    private String sessionId;
    
    @Schema(description = "项目ID")
    private String projectId;
    
    @Schema(description = "功能名称")
    private String functionName;
    
    @Schema(description = "配置类型")
    private String configType;
    
    @Schema(description = "生成的配置内容")
    private String configContent;
    
    @Schema(description = "配置元数据")
    private Map<String, Object> metadata;
    
    @Schema(description = "模型ID")
    private String modelId;
    
    @Schema(description = "验证结果")
    private ValidationResult validationResult;
    
    @Schema(description = "是否成功")
    private boolean success;
    
    @Schema(description = "错误信息")
    private String errorMessage;
}
