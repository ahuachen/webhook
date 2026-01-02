package com.example.webhook.controller;

import com.example.webhook.dto.ApiResponse;
import com.example.webhook.model.ExampleEntity;
import com.example.webhook.service.ExampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 示例控制器，展示标准的 REST API 实现模式
 */
@RestController
@RequestMapping("/api/examples")
@RequiredArgsConstructor
@Tag(name = "示例接口", description = "用于演示标准的 REST API 实现")
public class ExampleController {

    private final ExampleService exampleService;

    @GetMapping
    @Operation(summary = "获取所有示例", description = "返回所有示例实体的列表")
    public ResponseEntity<ApiResponse<List<ExampleEntity>>> getAllExamples() {
        List<ExampleEntity> examples = exampleService.getAllExamples();
        return ResponseEntity.ok(ApiResponse.success(examples));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取示例", description = "返回指定ID的示例实体")
    public ResponseEntity<ApiResponse<ExampleEntity>> getExampleById(@PathVariable Long id) {
        ExampleEntity example = exampleService.getExampleById(id);
        return ResponseEntity.ok(ApiResponse.success(example));
    }

    @PostMapping
    @Operation(summary = "创建新示例", description = "创建新的示例实体")
    public ResponseEntity<ApiResponse<ExampleEntity>> createExample(@Valid @RequestBody ExampleEntity example) {
        ExampleEntity created = exampleService.createExample(example);
        return ResponseEntity.ok(ApiResponse.success(created, "示例创建成功"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新示例", description = "更新指定ID的示例实体")
    public ResponseEntity<ApiResponse<ExampleEntity>> updateExample(
            @PathVariable Long id,
            @Valid @RequestBody ExampleEntity example) {
        ExampleEntity updated = exampleService.updateExample(id, example);
        return ResponseEntity.ok(ApiResponse.success(updated, "示例更新成功"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除示例", description = "删除指定ID的示例实体")
    public ResponseEntity<ApiResponse<Void>> deleteExample(@PathVariable Long id) {
        exampleService.deleteExample(id);
        return ResponseEntity.ok(ApiResponse.success(null, "示例删除成功"));
    }
}