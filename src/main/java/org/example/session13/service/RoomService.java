package org.example.session13.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.session13.dto.room.RoomDTO;
import org.example.session13.exception.BadRequestException;
import org.example.session13.exception.ResourceNotFoundException;
import org.example.session13.model.Room;
import org.example.session13.model.RoomStatus;
import org.example.session13.model.RoomType;
import org.example.session13.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomDTO createRoom(RoomDTO dto) {
        log.info("Creating room with number: {}", dto.getRoomNumber());
        if (roomRepository.existsByRoomNumber(dto.getRoomNumber())) {
            throw new BadRequestException("Room number already exists");
        }
        Room room = Room.builder()
                .roomNumber(dto.getRoomNumber())
                .type(dto.getType())
                .pricePerNight(dto.getPricePerNight())
                .status(dto.getStatus())
                .description(dto.getDescription())
                .build();

        Room savedRoom = roomRepository.save(room);
        return mapToDTO(savedRoom);
    }

    public RoomDTO updateRoom(Long id, RoomDTO dto) {
        log.info("Updating room with ID: {}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        if (!room.getRoomNumber().equals(dto.getRoomNumber()) && roomRepository.existsByRoomNumber(dto.getRoomNumber())) {
            throw new BadRequestException("Room number already exists");
        }

        room.setRoomNumber(dto.getRoomNumber());
        room.setType(dto.getType());
        room.setPricePerNight(dto.getPricePerNight());
        room.setStatus(dto.getStatus());
        room.setDescription(dto.getDescription());

        Room updatedRoom = roomRepository.save(room);
        return mapToDTO(updatedRoom);
    }

    public RoomDTO getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        return mapToDTO(room);
    }

    public List<RoomDTO> getAllRooms(RoomType type, RoomStatus status) {
        List<Room> rooms;
        if (type != null && status != null) {
            rooms = roomRepository.findByTypeAndStatus(type, status);
        } else if (status != null) {
            rooms = roomRepository.findByStatus(status);
        } else {
            rooms = roomRepository.findAll();
        }
        return rooms.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public void updateRoomStatus(Long id, RoomStatus status) {
        log.info("Updating status of room with ID: {} to {}", id, status);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        room.setStatus(status);
        roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        log.info("Deleting room with ID: {}", id);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        roomRepository.delete(room);
    }

    private RoomDTO mapToDTO(Room room) {
        return RoomDTO.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .type(room.getType())
                .pricePerNight(room.getPricePerNight())
                .status(room.getStatus())
                .description(room.getDescription())
                .build();
    }
}
