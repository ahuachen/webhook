package com.example.webhook.service;

import com.example.webhook.model.ExampleEntity;
import com.example.webhook.repository.ExampleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 示例服务测试类
 */
@ExtendWith(MockitoExtension.class)
class ExampleServiceTest {

    @Mock
    private ExampleRepository exampleRepository;

    @InjectMocks
    private ExampleService exampleService;

    private ExampleEntity example1;
    private ExampleEntity example2;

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
    }

    @Test
    void getAllExamples_ShouldReturnAllExamples() {
        // 准备
        List<ExampleEntity> examples = Arrays.asList(example1, example2);
        when(exampleRepository.findAll()).thenReturn(examples);

        // 执行
        List<ExampleEntity> result = exampleService.getAllExamples();

        // 验证
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(exampleRepository, times(1)).findAll();
    }

    @Test
    void getExampleById_WhenExists_ShouldReturnExample() {
        // 准备
        when(exampleRepository.findById(1L)).thenReturn(Optional.of(example1));

        // 执行
        ExampleEntity result = exampleService.getExampleById(1L);

        // 验证
        assertNotNull(result);
        assertEquals("测试示例1", result.getName());
        verify(exampleRepository, times(1)).findById(1L);
    }

    @Test
    void getExampleById_WhenNotExists_ShouldThrowException() {
        // 准备
        when(exampleRepository.findById(99L)).thenReturn(Optional.empty());

        // 执行和验证
        assertThrows(java.util.NoSuchElementException.class, () -> {
            exampleService.getExampleById(99L);
        });
        verify(exampleRepository, times(1)).findById(99L);
    }

    @Test
    void createExample_WithValidData_ShouldSaveAndReturnExample() {
        // 准备
        ExampleEntity newExample = ExampleEntity.builder()
                .name("新示例")
                .description("新示例描述")
                .value(300)
                .category("新类别")
                .active(true)
                .build();

        when(exampleRepository.existsByName("新示例")).thenReturn(false);
        when(exampleRepository.save(any(ExampleEntity.class))).thenReturn(newExample);

        // 执行
        ExampleEntity result = exampleService.createExample(newExample);

        // 验证
        assertNotNull(result);
        assertEquals("新示例", result.getName());
        verify(exampleRepository, times(1)).existsByName("新示例");
        verify(exampleRepository, times(1)).save(any(ExampleEntity.class));
    }

    @Test
    void createExample_WithDuplicateName_ShouldThrowException() {
        // 准备
        ExampleEntity newExample = ExampleEntity.builder()
                .name("重复名称")
                .description("描述")
                .value(100)
                .build();

        when(exampleRepository.existsByName("重复名称")).thenReturn(true);

        // 执行和验证
        assertThrows(IllegalArgumentException.class, () -> {
            exampleService.createExample(newExample);
        });
        verify(exampleRepository, times(1)).existsByName("重复名称");
        verify(exampleRepository, never()).save(any());
    }

    @Test
    void updateExample_WhenExists_ShouldUpdateAndReturnExample() {
        // 准备
        ExampleEntity updatedData = ExampleEntity.builder()
                .name("更新后的名称")
                .description("更新后的描述")
                .value(500)
                .category("更新类别")
                .active(false)
                .build();

        when(exampleRepository.findById(1L)).thenReturn(Optional.of(example1));
        when(exampleRepository.existsByName("更新后的名称")).thenReturn(false);
        when(exampleRepository.save(any(ExampleEntity.class))).thenReturn(updatedData);

        // 执行
        ExampleEntity result = exampleService.updateExample(1L, updatedData);

        // 验证
        assertNotNull(result);
        verify(exampleRepository, times(1)).findById(1L);
        verify(exampleRepository, times(1)).existsByName("更新后的名称");
        verify(exampleRepository, times(1)).save(any(ExampleEntity.class));
    }

    @Test
    void deleteExample_WhenExists_ShouldDelete() {
        // 准备
        when(exampleRepository.existsById(1L)).thenReturn(true);
        doNothing().when(exampleRepository).deleteById(1L);

        // 执行
        exampleService.deleteExample(1L);

        // 验证
        verify(exampleRepository, times(1)).existsById(1L);
        verify(exampleRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteExample_WhenNotExists_ShouldThrowException() {
        // 准备
        when(exampleRepository.existsById(99L)).thenReturn(false);

        // 执行和验证
        assertThrows(java.util.NoSuchElementException.class, () -> {
            exampleService.deleteExample(99L);
        });
        verify(exampleRepository, times(1)).existsById(99L);
        verify(exampleRepository, never()).deleteById(any());
    }

    @Test
    void searchExamplesByName_ShouldReturnMatchingExamples() {
        // 准备
        List<ExampleEntity> examples = Arrays.asList(example1);
        when(exampleRepository.findByNameContainingIgnoreCase("示例1")).thenReturn(examples);

        // 执行
        List<ExampleEntity> result = exampleService.searchExamplesByName("示例1");

        // 验证
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(exampleRepository, times(1)).findByNameContainingIgnoreCase("示例1");
    }

    @Test
    void activateExample_ShouldSetActiveToTrue() {
        // 准备
        example1.setActive(false);
        when(exampleRepository.findById(1L)).thenReturn(Optional.of(example1));
        when(exampleRepository.save(any(ExampleEntity.class))).thenReturn(example1);

        // 执行
        exampleService.activateExample(1L);

        // 验证
        assertTrue(example1.getActive());
        verify(exampleRepository, times(1)).findById(1L);
        verify(exampleRepository, times(1)).save(example1);
    }

    @Test
    void exampleExists_WhenExists_ShouldReturnTrue() {
        // 准备
        when(exampleRepository.existsById(1L)).thenReturn(true);

        // 执行
        boolean exists = exampleService.exampleExists(1L);

        // 验证
        assertTrue(exists);
        verify(exampleRepository, times(1)).existsById(1L);
    }
}