package com.example.webhook.controller;

import com.example.webhook.dto.ApiResponse;
import com.example.webhook.model.ExampleEntity;
import com.example.webhook.service.ExampleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 示例控制器测试类
 */
@ExtendWith(SpringExtension.class)
@WebMvcTest(ExampleController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ExampleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExampleService exampleService;

    private ExampleEntity example1;
    private ExampleEntity example2;
    private List<ExampleEntity> exampleList;

    @BeforeEach
    void setUp() {
        example1 = ExampleEntity.builder()
                .id(1L)
                .name("测试示例1")
                .description("这是第一个测试示例")
                .value(100)
                .category("测试")
                .active(true)
                .build();

        example2 = ExampleEntity.builder()
                .id(2L)
                .name("测试示例2")
                .description("这是第二个测试示例")
                .value(200)
                .category("测试")
                .active(true)
                .build();

        exampleList = Arrays.asList(example1, example2);
    }

    @Test
    void getAllExamples_ShouldReturnExampleList() throws Exception {
        // 准备
        when(exampleService.getAllExamples()).thenReturn(exampleList);

        // 执行和验证
        mockMvc.perform(get("/api/examples"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("成功"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("测试示例1"))
                .andExpect(jsonPath("$.data[1].name").value("测试示例2"));

        Mockito.verify(exampleService, Mockito.times(1)).getAllExamples();
    }

    @Test
    void getExampleById_WhenExists_ShouldReturnExample() throws Exception {
        // 准备
        when(exampleService.getExampleById(1L)).thenReturn(example1);

        // 执行和验证
        mockMvc.perform(get("/api/examples/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("成功"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("测试示例1"));

        Mockito.verify(exampleService, Mockito.times(1)).getExampleById(1L);
    }

    @Test
    void createExample_WithValidData_ShouldReturnCreatedExample() throws Exception {
        // 准备
        ExampleEntity newExample = ExampleEntity.builder()
                .name("新示例")
                .description("新示例描述")
                .value(300)
                .category("新类别")
                .active(true)
                .build();

        ExampleEntity savedExample = ExampleEntity.builder()
                .id(3L)
                .name("新示例")
                .description("新示例描述")
                .value(300)
                .category("新类别")
                .active(true)
                .build();

        when(exampleService.createExample(any(ExampleEntity.class))).thenReturn(savedExample);

        // 执行和验证
        mockMvc.perform(post("/api/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newExample)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("示例创建成功"))
                .andExpect(jsonPath("$.data.id").value(3))
                .andExpect(jsonPath("$.data.name").value("新示例"));

        Mockito.verify(exampleService, Mockito.times(1)).createExample(any(ExampleEntity.class));
    }

    @Test
    void updateExample_WhenExists_ShouldReturnUpdatedExample() throws Exception {
        // 准备
        ExampleEntity updateData = ExampleEntity.builder()
                .name("更新后的名称")
                .description("更新后的描述")
                .value(500)
                .category("更新类别")
                .active(false)
                .build();

        ExampleEntity updatedExample = ExampleEntity.builder()
                .id(1L)
                .name("更新后的名称")
                .description("更新后的描述")
                .value(500)
                .category("更新类别")
                .active(false)
                .build();

        when(exampleService.updateExample(eq(1L), any(ExampleEntity.class))).thenReturn(updatedExample);

        // 执行和验证
        mockMvc.perform(put("/api/examples/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("示例更新成功"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("更新后的名称"));

        Mockito.verify(exampleService, Mockito.times(1))
                .updateExample(eq(1L), any(ExampleEntity.class));
    }

    @Test
    void deleteExample_WhenExists_ShouldReturnSuccess() throws Exception {
        // 准备
        Mockito.doNothing().when(exampleService).deleteExample(1L);

        // 执行和验证
        mockMvc.perform(delete("/api/examples/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("示例删除成功"));

        Mockito.verify(exampleService, Mockito.times(1)).deleteExample(1L);
    }

    @Test
    void createExample_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // 准备：创建无效的示例数据（缺少必填字段）
        ExampleEntity invalidExample = ExampleEntity.builder()
                .description("只有描述，没有名称")
                .build();

        // 执行和验证
        mockMvc.perform(post("/api/examples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidExample)))
                .andExpect(status().isBadRequest()); // Spring Validation 会返回400

        Mockito.verify(exampleService, Mockito.never()).createExample(any());
    }

    @Test
    void getExampleById_WithNonNumericId_ShouldReturnBadRequest() throws Exception {
        // 执行和验证
        mockMvc.perform(get("/api/examples/abc"))
                .andExpect(status().isBadRequest()); // 路径变量类型不匹配

        Mockito.verify(exampleService, Mockito.never()).getExampleById(any());
    }

    @Test
    void updateExample_WithMismatchedId_ShouldUsePathId() throws Exception {
        // 准备
        ExampleEntity updateData = ExampleEntity.builder()
                .name("更新名称")
                .description("更新描述")
                .value(100)
                .build();

        ExampleEntity updatedExample = ExampleEntity.builder()
                .id(1L)
                .name("更新名称")
                .description("更新描述")
                .value(100)
                .build();

        // 请求体中的ID应该被忽略，使用路径中的ID
        updateData.setId(999L); // 故意设置不同的ID

        when(exampleService.updateExample(eq(1L), any(ExampleEntity.class))).thenReturn(updatedExample);

        // 执行和验证
        mockMvc.perform(put("/api/examples/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1)); // 应该是路径中的ID，不是请求体中的ID

        Mockito.verify(exampleService, Mockito.times(1))
                .updateExample(eq(1L), any(ExampleEntity.class));
    }
}