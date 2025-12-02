package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: AI模型配置实体
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "AI模型配置")
public class AiModel {
    @Schema(description = "模型ID")
    private String id;
    
    @Schema(description = "模型名称")
    private String name;
    
    @Schema(description = "模型类型")
    private String type;
    
    @Schema(description = "模型提供商")
    private String provider;
    
    @Schema(description = "基础URL")
    private String baseUrl;
    
    @Schema(description = "API密钥")
    private String apiKey;
    
    @Schema(description = "默认参数配置")
    private ModelParams defaultParams;
    
    @Schema(description = "是否启用")
    private boolean enabled = true;
    
    @Schema(description = "排序优先级")
    private int sortOrder = 0;
}
