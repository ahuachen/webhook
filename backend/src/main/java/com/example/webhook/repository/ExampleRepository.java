package com.example.webhook.repository;

import com.example.webhook.model.ExampleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 示例数据访问接口
 */
@Repository
public interface ExampleRepository extends JpaRepository<ExampleEntity, Long> {

    /**
     * 根据名称查找示例（精确匹配）
     */
    Optional<ExampleEntity> findByName(String name);

    /**
     * 根据名称模糊查找示例
     */
    List<ExampleEntity> findByNameContainingIgnoreCase(String name);

    /**
     * 根据类别查找活动状态的示例
     */
    List<ExampleEntity> findByCategoryAndActiveTrue(String category);

    /**
     * 查找所有活动状态的示例
     */
    List<ExampleEntity> findByActiveTrue();

    /**
     * 根据值范围查找示例
     */
    List<ExampleEntity> findByValueBetween(Integer minValue, Integer maxValue);

    /**
     * 使用自定义查询根据名称和类别查找示例
     */
    @Query("SELECT e FROM ExampleEntity e WHERE e.name LIKE %:name% AND e.category = :category AND e.active = true")
    List<ExampleEntity> findActiveByNameAndCategory(
            @Param("name") String name,
            @Param("category") String category);

    /**
     * 统计每个类别的示例数量
     */
    @Query("SELECT e.category, COUNT(e) FROM ExampleEntity e GROUP BY e.category")
    List<Object[]> countByCategory();

    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);
}