package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * @description: 低代码平台配置生成请求
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "低代码平台配置生成请求")
public class ConfigGenerationRequest {
    @Schema(description = "会话ID")
    private String sessionId;
    
    @Schema(description = "项目ID")
    private String projectId;
    
    @Schema(description = "功能名称")
    private String functionName;
    
    @Schema(description = "功能描述")
    private String description;
    
    @Schema(description = "配置类型")
    private String configType;
    
    @Schema(description = "配置模板")
    private String template;
    
    @Schema(description = "模型ID")
    private String modelId;
    
    @Schema(description = "自定义参数")
    private Map<String, Object> params;
    
    @Schema(description = "是否需要验证")
    private boolean validate = true;
    
    @Schema(description = "是否需要格式化")
    private boolean format = true;
}
