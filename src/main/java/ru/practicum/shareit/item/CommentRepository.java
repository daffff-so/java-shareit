package ru.practicum.shareit.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByItemIdOrderByCreatedAsc(long itemId);

    @Query("select c from Comment c join fetch c.author where c.item.id in :itemIds order by c.created asc")
    List<Comment> findForItems(@Param("itemIds") List<Long> itemIds);
}

