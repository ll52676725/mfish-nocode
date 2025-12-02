package cn.com.mfish.sys.service;

import cn.com.mfish.common.code.vo.SmartCodeRequest;
import cn.com.mfish.common.code.vo.SmartCodeResponse;
import cn.com.mfish.common.core.web.Result;

/**
 * @description: 智能代码生成服务
 * @author: mfish
 * @date: 2025-09-26
 * @version: V2.2.0
 */
public interface SmartCodeService {
    /**
     * 智能生成代码
     * @param request 生成请求
     * @return 生成结果
     */
    Result<SmartCodeResponse> generateCode(SmartCodeRequest request);
    
    /**
     * 校对生成的代码
     * @param codeContent 代码内容
     * @param codeType 代码类型
     * @return 校对结果
     */
    String checkCode(String codeContent, String codeType);
}
