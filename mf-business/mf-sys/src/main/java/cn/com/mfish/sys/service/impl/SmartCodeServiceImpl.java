package cn.com.mfish.sys.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.com.mfish.common.code.vo.SmartCodeRequest;
import cn.com.mfish.common.code.vo.SmartCodeResponse;
import cn.com.mfish.common.core.web.Result;
import cn.com.mfish.sys.service.SmartCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description: 智能代码生成服务实现
 * @author: mfish
 * @date: 2025-09-26
 * @version: V2.2.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SmartCodeServiceImpl implements SmartCodeService {
    
    private final ChatModel openAiChatModel;
    private final ChatModel ollamaChatModel;

    public SmartCodeServiceImpl(@Qualifier("openAiChatModel") ChatModel openAiChatModel,
                               @Qualifier("ollamaChatModel") ChatModel ollamaChatModel) {
        this.openAiChatModel = openAiChatModel;
        this.ollamaChatModel = ollamaChatModel;
    }
    
    private static final String CODE_GENERATE_PROMPT = """
你是专业的Java开发工程师，熟悉mfish-nocode低代码平台架构，请根据以下需求生成可直接集成到低代码平台项目中的%s功能代码，平替低代码平台规则配置化代码生成过程：
需求：%s
要求：
1. 代码必须符合mfish-nocode平台的代码规范和项目结构
2. 代码需要适配平台已有的依赖和基础框架
3. 生成完整的可运行代码，包含必要的实体、接口、业务逻辑
4. 代码可以直接用于低代码平台项目扩展功能
5. 只返回代码本身，不要添加任何解释说明
""";
    

    
    @Override
    public Result<SmartCodeResponse> generateCode(SmartCodeRequest request) {
        try {
            // 获取对应的大模型
            ChatModel chatModel = getChatModel(request.getModelType());
            if (chatModel == null) {
                return Result.fail("不支持的模型类型");
            }
            
            // 构建代码生成提示词
            String generatePrompt = String.format(CODE_GENERATE_PROMPT,
                    request.getCodeType(), request.getCodeType(), request.getPrompt(), request.getCodeType());
            
            // 构建模型参数
            ChatOptions.ChatOptionsBuilder optionsBuilder = ChatOptions.builder()
                    .temperature(0.3f)
                    .maxTokens(4096);
            // 如果指定了模型名称，则设置模型
            if (StrUtil.isNotBlank(request.getModelName())) {
                optionsBuilder.model(request.getModelName());
            }
            ChatOptions chatOptions = optionsBuilder.build();
            
            // 调用大模型生成代码
            String codeContent = chatModel.call(new Prompt(generatePrompt, chatOptions)).getResult().getOutput().getText();
            
            // 处理生成的代码，去除可能的markdown标记
            String cleanCode = cleanCodeContent(codeContent, request.getCodeType());
            
            // 代码检测
            CodeCheckResult checkResult = checkCodeInternal(cleanCode, request.getCodeType());

            SmartCodeResponse response = new SmartCodeResponse();
            response.setCodeContent(cleanCode);
            response.setCodeType(request.getCodeType());
            response.setCheckResult(checkResult.getCheckMessage());
            response.setPassCheck(checkResult.isPass());

            return Result.ok(response, "代码生成成功");
        } catch (Exception e) {
            log.error("代码生成失败", e);
            return Result.fail("代码生成失败：" + e.getMessage());
        }
    }
    
    @Override
    public String checkCode(String codeContent, String codeType) {
        CodeCheckResult checkResult = checkCodeInternal(codeContent, codeType);
        return checkResult.getCheckMessage();
    }

    /**
     * 内部代码检测方法，包含低代码平台功能代码验证
     */
    private CodeCheckResult checkCodeInternal(String codeContent, String codeType) {
        CodeCheckResult result = new CodeCheckResult();
        StringBuilder checkMessage = new StringBuilder();
        boolean pass = true;

        // 1. 基础非空检查
        if (StrUtil.isBlank(codeContent)) {
            checkMessage.append("错误：生成的代码内容为空\n");
            result.setPass(false);
            result.setCheckMessage(checkMessage.toString());
            return result;
        }

        // 2. 代码格式基础检查
        if (codeType.contains("java")) {
            // 检查Java基础结构
            if (!codeContent.contains("package ") || !codeContent.contains("import ")) {
                checkMessage.append("警告：缺少必要的package或import声明\n");
            }
            if (!codeContent.contains("class ") && !codeContent.contains("interface ")) {
                checkMessage.append("警告：未找到类或接口定义\n");
            }
            // 检查平台相关依赖
            if (codeContent.contains("@Service") || codeContent.contains("@RestController")) {
                if (!codeContent.contains("cn.com.mfish")) {
                    checkMessage.append("警告：未使用平台基础包路径，可能无法适配mfish-nocode平台\n");
                }
            }
        }

        //3. 低代码平台规范检查
        if (StrUtil.isNotBlank(codeContent) && pass) {
            // 检查是否符合平台代码规范
            if (codeContent.contains("public static void main")) {
                checkMessage.append("警告：低代码平台功能代码无需包含main方法\n");
            }
            // 检查是否使用了平台禁止的操作
            if (codeContent.contains("System.exit")) {
                checkMessage.append("错误：代码包含危险操作System.exit，不符合平台安全规范\n");
                pass = false;
            }
        }

        //4. 代码完整性检查
        if (codeContent.length() < 100) {
            checkMessage.append("警告：生成的代码内容过短，可能不完整\n");
        }

        //5. 依赖检查
        if (codeType.contains("controller")) {
            if (!codeContent.contains("@GetMapping") && !codeContent.contains("@PostMapping")) {
                checkMessage.append("警告：控制器代码未包含请求映射注解\n");
            }
        } else if (codeType.contains("service")) {
            if (!codeContent.contains("interface") && !codeContent.contains("impl")) {
                checkMessage.append("警告：服务层代码不符合平台接口+实现的结构规范\n");
            }
        }

        if (pass && checkMessage.length() >0) {
            checkMessage.insert(0, "代码检测通过，但存在以下警告：\n");
        } else if (!pass) {
            checkMessage.insert(0, "代码检测未通过：\n");
        } else {
            checkMessage.append("代码检测完全通过，符合mfish-nocode平台功能代码要求");
        }

        result.setPass(pass);
        result.setCheckMessage(checkMessage.toString());
        return result;
    }

    /**
     * 内部检测结果封装类
     */
    private static class CodeCheckResult {
        private boolean pass;
        private String checkMessage;

        public boolean isPass() {
            return pass;
        }

        public void setPass(boolean pass) {
            this.pass = pass;
        }

        public String getCheckMessage() {
            return checkMessage;
        }

        public void setCheckMessage(String checkMessage) {
            this.checkMessage = checkMessage;
        }
    }
    
    /**
     * 根据模型类型获取对应的ChatModel
     */
    private ChatModel getChatModel(String modelType) {
        return switch (modelType.toLowerCase()) {
            case "ollama" -> ollamaChatModel;
            case "openai" -> openAiChatModel;
            default -> null;
        };
    }
    
    /**
     * 清理代码内容，去除markdown标记
     */
    private String cleanCodeContent(String codeContent, String codeType) {
        // 清理代码内容，去除markdown标记
        String cleanCode = codeContent.replaceAll("```[\\s\\S]*?```", "$1").trim();
        cleanCode = cleanCode.replaceAll("^[a-z]+\\n", "").trim();
        return cleanCode;
    }
}
