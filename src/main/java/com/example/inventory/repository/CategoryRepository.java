package com.example.inventory.repository;

import com.example.inventory.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, String> {
    // --- Simple reads (JPQL) ---
    @Query("select c from Category c order by c.catcode")
    List<Category> findAllOrdered();

    // Load a category together with its items (relation) in one query:
    @Query("select c from Category c left join fetch c.items where c.catcode = :code")
    Optional<Category> findWithItems(@Param("code") String code);

    // --- Native SQL examples
    // Search by description (native SQL)
    @Query(value = "SELECT * FROM category WHERE catdesc LIKE %:kw% ORDER BY catcode", nativeQuery = true)
    List<Category> searchByDescription(@Param("kw") String keyword);

    // CategoryRepository.java
    @Query(value = "SELECT COUNT(*) FROM items WHERE catcode = :code", nativeQuery = true)
    int countItems(@Param("code") String code);

    // Update (native SQL)
    @Modifying
    @Query(value = "UPDATE category SET catcode=:newCode, catdesc=:newDesc WHERE catcode=:oldCode", nativeQuery = true)
    int updateCategory(@Param("oldCode") String oldCode,
                       @Param("newCode") String newCode,
                       @Param("newDesc") String newDesc);
}
