package cn.com.mfish.ai.controller;

import cn.com.mfish.ai.service.SmartCodeGenService;
import cn.com.mfish.common.code.vo.CodeVo;
import cn.com.mfish.common.core.utils.StringUtils;
import cn.com.mfish.common.core.web.Result;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @description: 智能代码生成控制器
 * @author: mfish
 * @date: 2025-10-20
 * @version: V2.2.0
 */
@Tag(name = "智能代码生成")
@RestController
@RequestMapping("/smart-code")
@RequiredArgsConstructor
public class SmartCodeGenController {
    private final SmartCodeGenService smartCodeGenService;

    /**
     * 智能代码生成
     * @param model 模型名称：openai 或 ollama
     * @param prompt 代码生成要求的自然语言描述
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return 代码生成结果（符合低代码平台的CodeVo格式）
     */
    @PostMapping("/generate")
    @Parameters({
            @Parameter(name = "model", description = "模型名称：openai 或 ollama"),
            @Parameter(name = "prompt", description = "代码生成要求的自然语言描述"),
            @Parameter(name = "packageName", description = "项目包名"),
            @Parameter(name = "entityName", description = "实体类名")
    })
    public Result<List<CodeVo>> generateCode(@RequestParam String model, 
                                                 @RequestParam String prompt, 
                                                 @RequestParam(required = false, defaultValue = "cn.com.mfish.sys") String packageName, 
                                                 @RequestParam(required = false) String entityName) {
        // 如果没有提供实体类名，则根据提示词生成一个默认的实体类名
        if (StringUtils.isEmpty(entityName)) {
            entityName = generateDefaultEntityName(prompt);
        }
        
        return smartCodeGenService.generateCode(model, prompt, packageName, entityName);
    }

    /**
     * 根据提示词生成一个默认的实体类名
     * @param prompt 代码生成要求的自然语言描述
     * @return 默认的实体类名
     */
    private String generateDefaultEntityName(String prompt) {
        // 这里只是一个示例，实际应该根据提示词的内容进行解析和生成
        // 例如，从提示词中提取关键字，并将其转换为驼峰式的实体类名
        
        // 示例：将提示词中的第一个名词转换为实体类名
        String[] words = prompt.split(" ");
        for (String word : words) {
            if (isNoun(word)) {
                return capitalizeFirstLetter(word);
            }
        }
        
        // 如果没有找到合适的名词，则返回一个默认的实体类名
        return "Example";
    }

    /**
     * 判断一个词是否是名词
     * @param word 要判断的词
     * @return 是否是名词
     */
    private boolean isNoun(String word) {
        // 这里只是一个示例，实际应该使用更复杂的自然语言处理技术来判断
        // 例如，使用词性标注器来判断一个词是否是名词
        
        // 示例：简单判断词是否以"tion"、"ment"、"ness"等结尾
        return word.endsWith("tion") || 
               word.endsWith("ment") || 
               word.endsWith("ness") || 
               word.endsWith("ity") || 
               word.endsWith("ance") || 
               word.endsWith("ence");
    }

    /**
     * 将一个词的首字母大写
     * @param word 要转换的词
     * @return 首字母大写的词
     */
    private String capitalizeFirstLetter(String word) {
        if (StringUtils.isEmpty(word)) {
            return word;
        }
        
        return word.substring(0, 1).toUpperCase() + word.substring(1);
    }
}
