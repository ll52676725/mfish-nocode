package cn.com.mfish.ai.service;

import cn.com.mfish.common.code.vo.CodeVo;
import cn.com.mfish.common.core.utils.StringUtils;
import cn.com.mfish.common.core.web.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @description: 智能代码生成服务类
 * @author: mfish
 * @date: 2025-10-20
 * @version: V2.2.0
 */
@Service
@RequiredArgsConstructor
public class SmartCodeGenService {
    private static final String DEFAULT_PROMPT = "生成一个简单的Spring Boot REST API接口示例";
    private static final String CODE_GEN_PROMPT_TEMPLATE = "请根据以下要求生成代码：\n\n%s\n\n注意：
1. 代码风格需符合阿里巴巴Java开发规范
2. 请使用中文注释
3. 请确保代码的可维护性和扩展性\n\n请只返回代码内容，不要添加额外的解释或说明。";

    private final ChatModel openAiChatModel;
    private final ChatModel ollamaChatModel;

    /**
     * 智能代码生成
     * @param model 模型名称：openai 或 ollama
     * @param prompt 代码生成要求的自然语言描述
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return 代码生成结果（符合低代码平台的CodeVo格式）
     */
    public Result<List<CodeVo>> generateCode(String model, String prompt, String packageName, String entityName) {
        if (StringUtils.isEmpty(prompt)) {
            prompt = DEFAULT_PROMPT;
        }
        // 构建代码生成的提示词，包含低代码平台的代码结构要求
        String codeGenPrompt = buildCodeGenPrompt(prompt, packageName, entityName);

        String generatedCode;
        if ("openai".equalsIgnoreCase(model)) {
            // 使用OpenAI模型生成代码
            OpenAiChatOptions options = OpenAiChatOptions.builder()
                    .model("meta-llama/llama-3.3-70b-instruct:free")
                    .maxTokens(2000)
                    .temperature(0.6)
                    .build();
            generatedCode = openAiChatModel.call(new Prompt(codeGenPrompt, options))
                    .getResult().getOutput().getText();
        } else if ("ollama".equalsIgnoreCase(model)) {
            // 使用Ollama模型生成代码
            generatedCode = ollamaChatModel.call(new Prompt(codeGenPrompt))
                    .getResult().getOutput().getText();
        } else {
            return Result.fail("不支持的模型：" + model);
        }

        // 代码检测：进行全面的代码验证
        CodeDetectionResult detectionResult = detectCodeQuality(generatedCode);
        // 检查代码是否符合要求
        if (detectionResult.isValid()) {
            // 将生成的代码转换为低代码平台的CodeVo格式
            List<CodeVo> codeVoList = convertToCodeVoList(generatedCode, packageName, entityName);
            
            return Result.ok(codeVoList);
        } else {
            return Result.fail("生成的代码不符合要求，具体问题：" + detectionResult.getIssues());
        }
    }

    /**
     * 构建代码生成的提示词，包含低代码平台的代码结构要求
     * @param prompt 代码生成要求的自然语言描述
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return 完整的代码生成提示词
     */
    private String buildCodeGenPrompt(String prompt, String packageName, String entityName) {
        return String.format(CODE_GEN_PROMPT_TEMPLATE, prompt) + String.format("\n\n代码结构要求：
1. 包名：%s
2. 实体类名：%s
3. 请按照低代码平台的代码结构生成代码，包括实体类、Mapper接口、Service类、Controller类等
4. 请确保代码符合低代码平台的代码规范和风格\n", packageName, entityName);
    }

    /**
     * 将生成的代码转换为低代码平台的CodeVo格式
     * @param generatedCode 生成的代码
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return 低代码平台的CodeVo列表
     */
    private List<CodeVo> convertToCodeVoList(String generatedCode, String packageName, String entityName) {
        List<CodeVo> codeVoList = new ArrayList<>();
        
        // 这里只是一个示例，实际应该根据生成的代码内容进行解析和转换
        // 例如，将生成的代码分割为多个文件，并分别转换为CodeVo
        
        // 示例：创建实体类的CodeVo
        CodeVo entityVo = new CodeVo();
        entityVo.setPath(String.format("src/main/java/%s/entity", packageName.replaceAll("\\.", "/")));
        entityVo.setName(String.format("%s.java", entityName));
        entityVo.setCode(extractEntityCode(generatedCode, packageName, entityName));
        codeVoList.add(entityVo);
        
        // 示例：创建Mapper接口的CodeVo
        CodeVo mapperVo = new CodeVo();
        mapperVo.setPath(String.format("src/main/java/%s/mapper", packageName.replaceAll("\\.", "/")));
        mapperVo.setName(String.format("%sMapper.java", entityName));
        mapperVo.setCode(extractMapperCode(generatedCode, packageName, entityName));
        codeVoList.add(mapperVo);
        
        // 示例：创建Service类的CodeVo
        CodeVo serviceVo = new CodeVo();
        serviceVo.setPath(String.format("src/main/java/%s/service", packageName.replaceAll("\\.", "/")));
        serviceVo.setName(String.format("%sService.java", entityName));
        serviceVo.setCode(extractServiceCode(generatedCode, packageName, entityName));
        codeVoList.add(serviceVo);
        
        // 示例：创建Controller类的CodeVo
        CodeVo controllerVo = new CodeVo();
        controllerVo.setPath(String.format("src/main/java/%s/controller", packageName.replaceAll("\\.", "/")));
        controllerVo.setName(String.format("%sController.java", entityName));
        controllerVo.setCode(extractControllerCode(generatedCode, packageName, entityName));
        codeVoList.add(controllerVo);
        
        return codeVoList;
    }

    /**
     * 从生成的代码中提取实体类代码
     * @param generatedCode 生成的代码
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return 实体类代码
     */
    private String extractEntityCode(String generatedCode, String packageName, String entityName) {
        // 这里只是一个示例，实际应该根据生成的代码内容进行解析和提取
        // 例如，使用正则表达式匹配实体类的代码
        
        String pattern = String.format("package %s\\.entity;.*?public class %s.*?}", packageName, entityName);
        Pattern regex = Pattern.compile(pattern, Pattern.DOTALL);
        java.util.regex.Matcher matcher = regex.matcher(generatedCode);
        
        if (matcher.find()) {
            return matcher.group();
        } else {
            // 如果没有找到匹配的实体类代码，则返回空
            return "";
        }
    }

    /**
     * 从生成的代码中提取Mapper接口代码
     * @param generatedCode 生成的代码
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return Mapper接口代码
     */
    private String extractMapperCode(String generatedCode, String packageName, String entityName) {
        // 这里只是一个示例，实际应该根据生成的代码内容进行解析和提取
        // 例如，使用正则表达式匹配Mapper接口的代码
        
        String pattern = String.format("package %s\\.mapper;.*?public interface %sMapper.*?}", packageName, entityName);
        Pattern regex = Pattern.compile(pattern, Pattern.DOTALL);
        java.util.regex.Matcher matcher = regex.matcher(generatedCode);
        
        if (matcher.find()) {
            return matcher.group();
        } else {
            // 如果没有找到匹配的Mapper接口代码，则返回空
            return "";
        }
    }

    /**
     * 从生成的代码中提取Service类代码
     * @param generatedCode 生成的代码
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return Service类代码
     */
    private String extractServiceCode(String generatedCode, String packageName, String entityName) {
        // 这里只是一个示例，实际应该根据生成的代码内容进行解析和提取
        // 例如，使用正则表达式匹配Service类的代码
        
        String pattern = String.format("package %s\\.service;.*?public class %sService.*?}", packageName, entityName);
        Pattern regex = Pattern.compile(pattern, Pattern.DOTALL);
        java.util.regex.Matcher matcher = regex.matcher(generatedCode);
        
        if (matcher.find()) {
            return matcher.group();
        } else {
            // 如果没有找到匹配的Service类代码，则返回空
            return "";
        }
    }

    /**
     * 从生成的代码中提取Controller类代码
     * @param generatedCode 生成的代码
     * @param packageName 项目包名
     * @param entityName 实体类名
     * @return Controller类代码
     */
    private String extractControllerCode(String generatedCode, String packageName, String entityName) {
        // 这里只是一个示例，实际应该根据生成的代码内容进行解析和提取
        // 例如，使用正则表达式匹配Controller类的代码
        
        String pattern = String.format("package %s\\.controller;.*?public class %sController.*?}", packageName, entityName);
        Pattern regex = Pattern.compile(pattern, Pattern.DOTALL);
        java.util.regex.Matcher matcher = regex.matcher(generatedCode);
        
        if (matcher.find()) {
            return matcher.group();
        } else {
            // 如果没有找到匹配的Controller类代码，则返回空
            return "";
        }
    }

    /**
     * 代码质量检测：进行全面的代码验证
     * @param code 生成的代码
     * @return 代码检测结果
     */
    private CodeDetectionResult detectCodeQuality(String code) {
        CodeDetectionResult result = new CodeDetectionResult();
        
        if (StringUtils.isEmpty(code)) {
            result.setValid(false);
            result.getIssues().add("代码为空");
            return result;
        }

        // 1. 检查代码结构完整性
        if (!code.contains(";") && !code.contains("{") && !code.contains("}")) {
            result.getIssues().add("代码结构不完整，缺少基本的代码块或语句");
        }

        // 2. 检查代码风格（符合阿里巴巴Java开发规范）
        // 检查是否使用了中文注释
        if (!containsChineseComment(code)) {
            result.getIssues().add("建议使用中文注释");
        }
        // 检查是否有未使用的变量或导入（简单检查）
        if (containsUnusedImports(code)) {
            result.getIssues().add("可能存在未使用的导入语句");
        }

        // 3. 检查代码语法（简单检查）
        if (containsSyntaxErrors(code)) {
            result.getIssues().add("可能存在语法错误");
        }

        // 4. 检查代码安全性（简单检查）
        if (containsSecurityRisks(code)) {
            result.getIssues().add("可能存在安全风险");
        }

        // 5. 检查代码可维护性
        if (code.length() > 1000) {
            result.getIssues().add("代码过长，建议拆分以提高可维护性");
        }

        // 如果没有发现问题，则代码有效
        result.setValid(result.getIssues().isEmpty());
        
        return result;
    }

    /**
     * 检查代码是否包含中文注释
     * @param code 代码
     * @return 是否包含中文注释
     */
    private boolean containsChineseComment(String code) {
        // 匹配单行注释和多行注释中的中文
        Pattern pattern = Pattern.compile(".*//.*[\\u4e00-\\u9fa5].*|.*\/\*.*[\\u4e00-\\u9fa5].*\*\/");
        return pattern.matcher(code).find();
    }

    /**
     * 检查代码是否包含未使用的导入
     * @param code 代码
     * @return 是否包含未使用的导入
     */
    private boolean containsUnusedImports(String code) {
        // 简单检查：如果有多个导入语句，但代码中没有使用相关的类，则可能存在未使用的导入
        // 这只是一个简单的检查，实际应该使用更复杂的分析
        int importCount = code.split("import ", -1).length - 1;
        int classUsageCount = code.split("\\w+\\.", -1).length - 1;
        
        return importCount > 0 && classUsageCount == 0;
    }

    /**
     * 检查代码是否包含语法错误
     * @param code 代码
     * @return 是否包含语法错误
     */
    private boolean containsSyntaxErrors(String code) {
        // 简单检查：如果有未闭合的括号或引号，则可能存在语法错误
        int openBrackets = countOccurrences(code, "{");
        int closeBrackets = countOccurrences(code, "}");
        
        int openParentheses = countOccurrences(code, "(");
        int closeParentheses = countOccurrences(code, ")");
        
        int openQuotes = countOccurrences(code, "\"");
        int singleQuotes = countOccurrences(code, "'");
        
        return openBrackets != closeBrackets ||
               openParentheses != closeParentheses ||
               openQuotes % 2 != 0 ||
               singleQuotes % 2 != 0;
    }

    /**
     * 检查代码是否包含安全风险
     * @param code 代码
     * @return 是否包含安全风险
     */
    private boolean containsSecurityRisks(String code) {
        // 简单检查：如果包含SQL拼接或硬编码的密码，则可能存在安全风险
        return code.contains("SELECT ") && code.contains("+") ||
               code.contains("INSERT ") && code.contains("+") ||
               code.contains("UPDATE ") && code.contains("+") ||
               code.contains("DELETE ") && code.contains("+") ||
               code.contains("password") && code.contains("=");
    }

    /**
     * 计算字符串在代码中出现的次数
     * @param code 代码
     * @param str 要计算的字符串
     * @return 出现的次数
     */
    private int countOccurrences(String code, String str) {
        if (StringUtils.isEmpty(code) || StringUtils.isEmpty(str)) {
            return 0;
        }
        int count = 0;
        int index = 0;
        while ((index = code.indexOf(str, index)) != -1) {
            count++;
            index += str.length();
        }
        return count;
    }



    /**
     * 代码检测结果类
     */
    public static class CodeDetectionResult {
        private boolean valid;
        private java.util.List<String> issues = new java.util.ArrayList<>();

        // 省略getter和setter方法

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public java.util.List<String> getIssues() {
            return issues;
        }

        public void setIssues(java.util.List<String> issues) {
            this.issues = issues;
        }
    }
}
