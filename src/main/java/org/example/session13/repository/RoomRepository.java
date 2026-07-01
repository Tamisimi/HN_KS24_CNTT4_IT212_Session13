package org.example.session13.repository;

import org.example.session13.model.Room;
import org.example.session13.model.RoomStatus;
import org.example.session13.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findByStatus(RoomStatus status);
    List<Room> findByTypeAndStatus(RoomType type, RoomStatus status);
    boolean existsByRoomNumber(String roomNumber);
}
