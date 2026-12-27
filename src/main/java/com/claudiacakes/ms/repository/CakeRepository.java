package com.claudiacakes.ms.repository;

import com.claudiacakes.ms.entity.CakeEntity;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CakeRepository extends JpaRepository<CakeEntity, Long> {

    @Query(
            value = "SELECT c.id FROM CakeEntity c ORDER BY c.displayOrder ASC NULLS LAST, c.id ASC",
            countQuery = "SELECT COUNT(c.id) FROM CakeEntity c")
    Page<Long> findAllIdsOrdered(Pageable pageable);

    @Query(
            value =
                    """
                    SELECT c.id
                    FROM CakeEntity c
                    WHERE EXISTS (
                        SELECT 1 FROM c.categories cat WHERE cat.id IN :categoryIds
                    )
                    ORDER BY c.displayOrder ASC NULLS LAST, c.id ASC
                    """,
            countQuery =
                    """
                    SELECT COUNT(c.id)
                    FROM CakeEntity c
                    WHERE EXISTS (
                        SELECT 1 FROM c.categories cat WHERE cat.id IN :categoryIds
                    )
                    """)
    Page<Long> findIdsByCategoryIdsOrdered(@Param("categoryIds") Collection<Long> categoryIds, Pageable pageable);

    @Query("SELECT DISTINCT c FROM CakeEntity c LEFT JOIN FETCH c.categories WHERE c.id IN :ids")
    List<CakeEntity> findAllWithCategoriesByIdIn(@Param("ids") Collection<Long> ids);
}
