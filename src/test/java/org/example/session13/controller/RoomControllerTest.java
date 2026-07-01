package org.example.session13.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.session13.config.JwtService;
import org.example.session13.dto.room.RoomDTO;
import org.example.session13.model.RoomStatus;
import org.example.session13.model.RoomType;
import org.example.session13.service.RoomService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RoomController.class)
public class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RoomService roomService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "customer@example.com", roles = {"CUSTOMER"})
    public void getAllRooms_Success() throws Exception {
        RoomDTO room = RoomDTO.builder()
                .id(1L)
                .roomNumber("101")
                .type(RoomType.SINGLE)
                .pricePerNight(BigDecimal.valueOf(100.0))
                .status(RoomStatus.AVAILABLE)
                .description("Nice room")
                .build();

        Mockito.when(roomService.getAllRooms(any(), any())).thenReturn(List.of(room));

        mockMvc.perform(get("/api/v1/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber").value("101"))
                .andExpect(jsonPath("$[0].type").value("SINGLE"))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }

    @Test
    @WithMockUser(username = "manager@example.com", roles = {"MANAGER"})
    public void createRoom_ByManager_Success() throws Exception {
        RoomDTO room = RoomDTO.builder()
                .roomNumber("102")
                .type(RoomType.DOUBLE)
                .pricePerNight(BigDecimal.valueOf(150.0))
                .status(RoomStatus.AVAILABLE)
                .build();

        Mockito.when(roomService.createRoom(any(RoomDTO.class))).thenReturn(room);

        mockMvc.perform(post("/api/v1/rooms")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomNumber").value("102"));
    }

    @Test
    @WithMockUser(username = "customer@example.com", roles = {"CUSTOMER"})
    public void createRoom_ByCustomer_Forbidden() throws Exception {
        RoomDTO room = RoomDTO.builder()
                .roomNumber("102")
                .type(RoomType.DOUBLE)
                .pricePerNight(BigDecimal.valueOf(150.0))
                .status(RoomStatus.AVAILABLE)
                .build();

        mockMvc.perform(post("/api/v1/rooms")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(room)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "receptionist@example.com", roles = {"RECEPTIONIST"})
    public void updateRoomStatus_ByReceptionist_Success() throws Exception {
        Mockito.doNothing().when(roomService).updateRoomStatus(eq(1L), eq(RoomStatus.MAINTENANCE));

        mockMvc.perform(patch("/api/v1/rooms/1/status")
                        .with(csrf())
                        .param("status", "MAINTENANCE"))
                .andExpect(status().isNoContent());
    }
}
