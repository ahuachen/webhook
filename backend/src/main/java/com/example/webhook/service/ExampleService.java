package com.example.webhook.service;

import com.example.webhook.model.ExampleEntity;
import com.example.webhook.repository.ExampleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * 示例服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ExampleService {

    private final ExampleRepository exampleRepository;

    /**
     * 获取所有示例
     */
    public List<ExampleEntity> getAllExamples() {
        log.debug("获取所有示例");
        return exampleRepository.findAll();
    }

    /**
     * 分页获取示例
     */
    public Page<ExampleEntity> getExamplesPage(Pageable pageable) {
        log.debug("分页获取示例，页码: {}, 大小: {}", pageable.getPageNumber(), pageable.getPageSize());
        return exampleRepository.findAll(pageable);
    }

    /**
     * 根据ID获取示例
     */
    public ExampleEntity getExampleById(Long id) {
        log.debug("根据ID获取示例: {}", id);
        return exampleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("示例不存在，ID: " + id));
    }

    /**
     * 根据名称获取示例
     */
    public ExampleEntity getExampleByName(String name) {
        log.debug("根据名称获取示例: {}", name);
        return exampleRepository.findByName(name)
                .orElseThrow(() -> new NoSuchElementException("示例不存在，名称: " + name));
    }

    /**
     * 创建示例
     */
    @Transactional
    public ExampleEntity createExample(ExampleEntity example) {
        log.debug("创建示例: {}", example);

        // 验证名称唯一性
        if (exampleRepository.existsByName(example.getName())) {
            throw new IllegalArgumentException("示例名称已存在: " + example.getName());
        }

        // 验证实体有效性
        if (!example.isValid()) {
            throw new IllegalArgumentException("示例数据无效");
        }

        // 确保激活状态
        if (example.getActive() == null) {
            example.setActive(true);
        }

        return exampleRepository.save(example);
    }

    /**
     * 更新示例
     */
    @Transactional
    public ExampleEntity updateExample(Long id, ExampleEntity example) {
        log.debug("更新示例 ID: {}, 数据: {}", id, example);

        ExampleEntity existing = getExampleById(id);

        // 检查名称是否被其他示例使用
        if (!existing.getName().equals(example.getName()) &&
                exampleRepository.existsByName(example.getName())) {
            throw new IllegalArgumentException("示例名称已存在: " + example.getName());
        }

        // 更新字段
        existing.setName(example.getName());
        existing.setDescription(example.getDescription());
        existing.setValue(example.getValue());
        existing.setCategory(example.getCategory());

        if (example.getActive() != null) {
            existing.setActive(example.getActive());
        }

        return exampleRepository.save(existing);
    }

    /**
     * 删除示例
     */
    @Transactional
    public void deleteExample(Long id) {
        log.debug("删除示例 ID: {}", id);
        if (!exampleRepository.existsById(id)) {
            throw new NoSuchElementException("示例不存在，ID: " + id);
        }
        exampleRepository.deleteById(id);
    }

    /**
     * 根据类别查找示例
     */
    public List<ExampleEntity> getExamplesByCategory(String category) {
        log.debug("根据类别查找示例: {}", category);
        return exampleRepository.findByCategoryAndActiveTrue(category);
    }

    /**
     * 根据名称搜索示例
     */
    public List<ExampleEntity> searchExamplesByName(String name) {
        log.debug("根据名称搜索示例: {}", name);
        return exampleRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * 激活示例
     */
    @Transactional
    public void activateExample(Long id) {
        log.debug("激活示例 ID: {}", id);
        ExampleEntity example = getExampleById(id);
        example.activate();
        exampleRepository.save(example);
    }

    /**
     * 停用示例
     */
    @Transactional
    public void deactivateExample(Long id) {
        log.debug("停用示例 ID: {}", id);
        ExampleEntity example = getExampleById(id);
        example.deactivate();
        exampleRepository.save(example);
    }

    /**
     * 统计示例总数
     */
    public long countExamples() {
        return exampleRepository.count();
    }

    /**
     * 检查示例是否存在
     */
    public boolean exampleExists(Long id) {
        return exampleRepository.existsById(id);
    }
}