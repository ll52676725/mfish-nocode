package cn.com.mfish.common.ai.service;

import cn.com.mfish.common.ai.entity.AiModel;
import cn.com.mfish.common.ai.entity.ModelParams;
import org.springframework.ai.chat.model.ChatModel;

import java.util.List;
import java.util.Map;

/**
 * @description: AI模型管理服务
 * @author: mfish
 * @date: 2025/9/15
 */
public interface AiModelService {
    /**
     * 获取所有可用模型
     * @return 模型列表
     */
    List<AiModel> getAllModels();
    
    /**
     * 根据ID获取模型
     * @param modelId 模型ID
     * @return 模型配置
     */
    AiModel getModelById(String modelId);
    
    /**
     * 根据类型获取模型
     * @param type 模型类型
     * @return 模型列表
     */
    List<AiModel> getModelsByType(String type);
    
    /**
     * 获取默认模型
     * @return 默认模型配置
     */
    AiModel getDefaultModel();
    
    /**
     * 添加模型
     * @param model 模型配置
     * @return 添加后的模型
     */
    AiModel addModel(AiModel model);
    
    /**
     * 更新模型
     * @param model 模型配置
     * @return 更新后的模型
     */
    AiModel updateModel(AiModel model);
    
    /**
     * 删除模型
     * @param modelId 模型ID
     * @return 删除是否成功
     */
    boolean deleteModel(String modelId);
    
    /**
     * 启用/禁用模型
     * @param modelId 模型ID
     * @param enabled 是否启用
     * @return 操作是否成功
     */
    boolean enableModel(String modelId, boolean enabled);
    
    /**
     * 创建ChatModel实例
     * @param model 模型配置
     * @param params 自定义参数
     * @return ChatModel实例
     */
    ChatModel createChatModel(AiModel model, ModelParams params);
    
    /**
     * 获取模型提供商
     * @param modelId 模型ID
     * @return 模型提供商
     */
    String getProvider(String modelId);
}
