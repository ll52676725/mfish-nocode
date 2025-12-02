package cn.com.mfish.ai.controller;

import cn.com.mfish.common.ai.entity.CodeGenerationRequest;
import cn.com.mfish.common.ai.entity.CodeGenerationResponse;
import cn.com.mfish.common.ai.service.CodeGenerationService;
import cn.com.mfish.common.core.web.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * @description: 智能代码生成控制器
 * @author: mfish
 * @date: 2025/9/15
 */
@Tag(name = "智能代码生成")
@RestController
@RequestMapping("/code-generation")
@RequiredArgsConstructor
public class CodeGenerationController {
    private final CodeGenerationService codeGenerationService;

    @Operation(summary = "生成代码")
    @PostMapping("/generate")
    public Mono<Result<CodeGenerationResponse>> generateCode(@RequestBody CodeGenerationRequest request) {
        return codeGenerationService.generateCode(request)
                .map(response -> response.isSuccess() ? Result.ok(response) : Result.error(response.getErrorMessage()));
    }

    @Operation(summary = "流式生成代码")
    @PostMapping(value = "/stream/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<CodeGenerationResponse> streamGenerateCode(@RequestBody CodeGenerationRequest request) {
        return codeGenerationService.streamGenerateCode(request);
    }

    @Operation(summary = "校队代码")
    @PostMapping("/validate")
    @Parameters({
            @Parameter(name = "code", description = "代码内容", required = true),
            @Parameter(name = "language", description = "代码语言", required = true)
    })
    public Mono<Result<String>> validateCode(@RequestParam String code, @RequestParam String language) {
        return codeGenerationService.validateCode(code, language)
                .map(Result::ok);
    }
}
