package com.ecommerce.backend.repository;
import com.ecommerce.backend.entity.Category;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
@Transactional
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);


    boolean existsByName(String name);
    boolean existsByParentId(Long parentId);
    List<Category> findByParentIsNull();
    List<Category> findByParentId(Long parentId);

}
