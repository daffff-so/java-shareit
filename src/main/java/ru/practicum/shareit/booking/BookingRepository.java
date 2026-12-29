package ru.practicum.shareit.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByBookerIdOrderByStartDesc(long userId);

    List<Booking> findByItemOwnerIdOrderByStartDesc(long ownerId);

    List<Booking> findByItemIdAndStatusOrderByStartDesc(long itemId, BookingStatus status);

    @Query("select b from Booking b join fetch b.booker where b.item.id in :itemIds "
            + "and b.status = :status and b.start = "
            + "(select max(p.start) from Booking p where p.item.id = b.item.id "
            + "and p.status = :status and p.start <= :now)")
    List<Booking> findLastForItems(@Param("itemIds") List<Long> itemIds,
                                   @Param("status") BookingStatus status, @Param("now") LocalDateTime now);

    @Query("select b from Booking b join fetch b.booker where b.item.id in :itemIds "
            + "and b.status = :status and b.start = "
            + "(select min(n.start) from Booking n where n.item.id = b.item.id "
            + "and n.status = :status and n.start > :now)")
    List<Booking> findNextForItems(@Param("itemIds") List<Long> itemIds,
                                   @Param("status") BookingStatus status, @Param("now") LocalDateTime now);

    boolean existsByItemIdAndBookerIdAndStatusAndEndBefore(
            long itemId, long bookerId, BookingStatus status, LocalDateTime now);
}

