package com.polishflow.repository;

import com.polishflow.entity.CatalogItem;
import com.polishflow.entity.CefrLevel;
import com.polishflow.entity.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CatalogItemRepository extends JpaRepository<CatalogItem, Long> {

    /**
     * The whole catalog with lessons loaded; used for the wrong options of
     * quiz questions. Fine for a few thousand rows; a much larger catalog
     * would need a smarter query or a cache.
     */
    @Query("select i from CatalogItem i join fetch i.lesson l join fetch l.topic")
    List<CatalogItem> findAllWithLessons();

    @Query("select i from CatalogItem i join fetch i.lesson l join fetch l.topic where i.id = :id")
    Optional<CatalogItem> findWithLesson(@Param("id") Long id);

    /** All items of one lesson in lesson order, with lesson and topic loaded. */
    @Query("""
            select i from CatalogItem i
            join fetch i.lesson l
            join fetch l.topic
            where l.id = :lessonId
            order by i.position
            """)
    List<CatalogItem> findByLessonInOrder(@Param("lessonId") Long lessonId);

    /**
     * One page of the catalog in curriculum order, optionally filtered.
     * <p>
     * "join fetch" loads each item's lesson and topic in the same SQL
     * statement. Without it Hibernate would run one extra query per row to
     * get them (the "N+1 queries" problem). Because of the fetch joins,
     * Spring cannot derive the "how many rows in total" query by itself, so
     * it is given as countQuery.
     */
    @Query(value = """
            select i from CatalogItem i
            join fetch i.lesson l
            join fetch l.topic t
            where (:level is null or l.cefrLevel = :level)
              and (:type is null or i.itemType = :type)
              and (:topicCode is null or t.code = :topicCode)
              and (lower(i.polishText) like :pattern escape '\\'
                   or lower(i.turkishTranslation) like :pattern escape '\\'
                   or lower(coalesce(i.englishTranslation, '')) like :pattern escape '\\')
            order by l.cefrLevel, l.sequenceNumber, i.position
            """,
            countQuery = """
            select count(i) from CatalogItem i
            join i.lesson l
            join l.topic t
            where (:level is null or l.cefrLevel = :level)
              and (:type is null or i.itemType = :type)
              and (:topicCode is null or t.code = :topicCode)
              and (lower(i.polishText) like :pattern escape '\\'
                   or lower(i.turkishTranslation) like :pattern escape '\\'
                   or lower(coalesce(i.englishTranslation, '')) like :pattern escape '\\')
            """)
    Page<CatalogItem> search(@Param("level") CefrLevel level,
                             @Param("type") ItemType type,
                             @Param("topicCode") String topicCode,
                             @Param("pattern") String pattern,
                             Pageable pageable);
}
