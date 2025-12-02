package cn.com.mfish.common.ai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: AI模型参数配置
 * @author: mfish
 * @date: 2025/9/15
 */
@Data
@Accessors(chain = true)
@Schema(description = "AI模型参数配置")
public class ModelParams {
    @Schema(description = "最大令牌数")
    private Integer maxTokens;
    
    @Schema(description = "温度参数")
    private Float temperature;
    
    @Schema(description = "Top-P参数")
    private Float topP;
    
    @Schema(description = "Top-K参数")
    private Integer topK;
    
    @Schema(description = "惩罚因子")
    private Float repetitionPenalty;
    
    @Schema(description = "系统提示词")
    private String systemPrompt;
}
