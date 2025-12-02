package cn.com.mfish.common.code.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @description: 智能代码生成响应
 * @author: mfish
 * @date: 2025-09-26
 * @version: V2.2.0
 */
@Data
@Accessors(chain = true)
@Schema(description = "智能代码生成响应")
public class SmartCodeResponse {
    @Schema(description = "生成的代码内容")
    private String codeContent;
    
    @Schema(description = "校对结果")
    private String checkResult;
    
    @Schema(description = "是否通过校对")
    private boolean passCheck;
    
    @Schema(description = "代码类型")
    private String codeType;
}
