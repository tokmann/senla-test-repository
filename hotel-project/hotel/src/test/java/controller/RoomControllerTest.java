package controller;

import hotel.controller.RoomController;
import hotel.dto.CreateRoomDto;
import hotel.dto.RoomDto;
import hotel.enums.RoomSortOption;
import hotel.exceptions.GlobalExceptionHandler;
import hotel.mapper.RoomMapper;
import hotel.model.Room;
import hotel.service.interfaces.IRoomManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты RoomController")
class RoomControllerTest {

  @Mock
  private IRoomManager roomManager;

  @Mock
  private RoomMapper roomMapper;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    RoomController controller = new RoomController(roomManager, roomMapper);
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
    objectMapper = new ObjectMapper();
  }

  // ==================== getAllRooms ====================

  @Test
  @DisplayName("getAllRooms - получение всех комнат")
  void getAllRooms_positive() throws Exception {
    Room room = new Room();
    room.setId(1L);
    room.setNumber(101);
    RoomDto roomDto = new RoomDto(1L, 101, 2, 1000, 4);

    when(roomManager.getSortedRooms(any(RoomSortOption.class))).thenReturn(List.of(room));
    when(roomMapper.toDto(room)).thenReturn(roomDto);

    mockMvc.perform(get("/api/rooms")
            .param("option", "BY_NUMBER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].number").value(101));
  }

  // ==================== getFreeRooms ====================

  @Test
  @DisplayName("getFreeRooms - получение свободных комнат")
  void getFreeRooms_positive() throws Exception {
    Room room = new Room();
    room.setId(1L);
    RoomDto roomDto = new RoomDto(1L, 101, 2, 1000, 4);

    when(roomManager.getFreeRooms(any(RoomSortOption.class))).thenReturn(List.of(room));
    when(roomMapper.toDto(room)).thenReturn(roomDto);

    mockMvc.perform(get("/api/rooms/free")
            .param("option", "BY_NUMBER"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].number").value(101));
  }

  // ==================== findRoomsThatWillBeFree ====================

  @Test
  @DisplayName("findRoomsThatWillBeFree - поиск доступных комнат")
  void findRoomsThatWillBeFree_positive() throws Exception {
    Room room = new Room();
    RoomDto roomDto = new RoomDto(1L, 101, 2, 1000, 4);

    when(roomManager.findRoomsThatWillBeFree(any(LocalDate.class))).thenReturn(List.of(room));
    when(roomMapper.toDto(room)).thenReturn(roomDto);

    mockMvc.perform(get("/api/rooms/available/2026-04-01"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].number").value(101));
  }

  // ==================== getFullRoomPrice ====================

  @Test
  @DisplayName("getFullRoomPrice - получение цены")
  void getFullRoomPrice_positive() throws Exception {
    Room room = new Room();
    room.setPrice(1000.0);

    when(roomManager.findRoomByNumber(101)).thenReturn(room);
    when(roomManager.fullRoomPrice(room)).thenReturn(5000.0);

    mockMvc.perform(get("/api/rooms/101/price"))
        .andExpect(status().isOk())
        .andExpect(content().string("5000.0"));
  }

  @Test
  @DisplayName("getFullRoomPrice - комната не найдена")
  void getFullRoomPrice_negative_roomNotFound() throws Exception {
    when(roomManager.findRoomByNumber(999)).thenReturn(null);

    mockMvc.perform(get("/api/rooms/999/price"))
        .andExpect(status().isNotFound());
  }

  // ==================== getRoomHistory ====================

  @Test
  @DisplayName("getRoomHistory - получение истории")
  void getRoomHistory_positive() throws Exception {
    when(roomManager.getRoomHistory(101)).thenReturn(List.of("History entry"));

    mockMvc.perform(get("/api/rooms/101/history"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0]").value("History entry"));
  }

  // ==================== getFullRoomInfo ====================

  @Test
  @DisplayName("getFullRoomInfo - получение информации о комнате")
  void getFullRoomInfo_positive() throws Exception {
    Room room = new Room();
    room.setNumber(101);
    RoomDto roomDto = new RoomDto(1L, 101, 2, 1000, 4);

    when(roomManager.findRoomByNumber(101)).thenReturn(room);
    when(roomMapper.toDto(room)).thenReturn(roomDto);

    mockMvc.perform(get("/api/rooms/101"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.number").value(101));
  }

  @Test
  @DisplayName("getFullRoomInfo - комната не найдена")
  void getFullRoomInfo_negative_roomNotFound() throws Exception {
    when(roomManager.findRoomByNumber(999)).thenReturn(null);

    mockMvc.perform(get("/api/rooms/999"))
        .andExpect(status().isNotFound());
  }

  // ==================== countFreeRooms ====================

  @Test
  @DisplayName("countFreeRooms - подсчет свободных комнат")
  void countFreeRooms_positive() throws Exception {
    when(roomManager.countFreeRooms()).thenReturn(5);

    mockMvc.perform(get("/api/rooms/count/free"))
        .andExpect(status().isOk())
        .andExpect(content().string("5"));
  }

  // ==================== addRoom ====================

  @Test
  @DisplayName("addRoom - успешное добавление комнаты")
  void addRoom_positive() throws Exception {
    CreateRoomDto dto = new CreateRoomDto(101, 2, 1000, 4);
    Room room = new Room();
    room.setNumber(101);
    RoomDto roomDto = new RoomDto(1L, 101, 2, 1000, 4);

    when(roomMapper.toEntity(any(CreateRoomDto.class))).thenReturn(room);
    when(roomManager.addRoom(room)).thenReturn(true);
    when(roomManager.findRoomByNumber(101)).thenReturn(room);
    when(roomMapper.toDto(room)).thenReturn(roomDto);

    mockMvc.perform(post("/api/rooms")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.number").value(101));
  }

  @Test
  @DisplayName("addRoom - комната уже существует")
  void addRoom_negative_roomExists() throws Exception {
    CreateRoomDto dto = new CreateRoomDto(101, 2, 1000, 4);
    Room room = new Room();

    when(roomMapper.toEntity(any(CreateRoomDto.class))).thenReturn(room);
    when(roomManager.addRoom(room)).thenReturn(false);

    mockMvc.perform(post("/api/rooms")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isConflict());
  }

  // ==================== setRoomMaintenance ====================

  @Test
  @DisplayName("setRoomMaintenance - установка обслуживания")
  void setRoomMaintenance_positive() throws Exception {
    when(roomManager.setRoomMaintenance(101, true)).thenReturn(true);

    mockMvc.perform(put("/api/rooms/101/maintenance")
            .param("maintenance", "true"))
        .andExpect(status().isOk())
        .andExpect(content().string("true"));
  }
}
