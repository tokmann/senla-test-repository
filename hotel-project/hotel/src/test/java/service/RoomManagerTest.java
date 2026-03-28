package service;

import hotel.config.RoomConfigurationService;
import hotel.db.dao.jpa.JpaRoomDao;
import hotel.db.dao.jpa.JpaStayHistoryDao;
import hotel.enums.RoomSortOption;
import hotel.exceptions.ValidationException;
import hotel.exceptions.guests.GuestNotCheckedInException;
import hotel.exceptions.rooms.RoomCapacityExceededException;
import hotel.exceptions.rooms.RoomNotFoundException;
import hotel.exceptions.rooms.RoomOccupiedException;
import hotel.exceptions.rooms.RoomUnderMaintenanceException;
import hotel.model.Guest;
import hotel.model.Room;
import hotel.service.RoomManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты RoomManager")
class RoomManagerTest {

  @Mock
  private JpaRoomDao roomRepository;

  @Mock
  private JpaStayHistoryDao stayHistoryRepository;

  @Mock
  private RoomConfigurationService roomConfig;

  private RoomManager roomManager;

  @BeforeEach
  void setUp() {
    roomManager = new RoomManager(roomRepository, stayHistoryRepository, roomConfig);
  }

  // ==================== addRoom ====================

  @Test
  @DisplayName("addRoom - успешное добавление комнаты")
  void addRoom_positive() {
    Room room = createValidRoom();
    when(roomRepository.findByNumber(101)).thenReturn(null);
    when(roomRepository.save(room)).thenReturn(room);

    boolean result = roomManager.addRoom(room);

    assertTrue(result);
    verify(roomRepository).save(room);
  }

  @Test
  @DisplayName("addRoom - комната с таким номером уже существует")
  void addRoom_negative_roomExists() {
    Room room = createValidRoom();
    Room existingRoom = createValidRoom();
    when(roomRepository.findByNumber(101)).thenReturn(existingRoom);

    boolean result = roomManager.addRoom(room);

    assertFalse(result);
  }

  @Test
  @DisplayName("addRoom - отрицательный номер комнаты")
  void addRoom_negative_negativeRoomNumber() {
    Room room = createValidRoom();
    room.setNumber(-1);

    assertThrows(ValidationException.class, () -> roomManager.addRoom(room));
  }

  @Test
  @DisplayName("addRoom - отрицательная вместимость")
  void addRoom_negative_negativeCapacity() {
    Room room = createValidRoom();
    room.setCapacity(0);

    assertThrows(ValidationException.class, () -> roomManager.addRoom(room));
  }

  @Test
  @DisplayName("addRoom - отрицательная цена")
  void addRoom_negative_negativePrice() {
    Room room = createValidRoom();
    room.setPrice(-100);

    assertThrows(ValidationException.class, () -> roomManager.addRoom(room));
  }

  @Test
  @DisplayName("addRoom - некорректное количество звезд")
  void addRoom_negative_invalidStars() {
    Room room = createValidRoom();
    room.setStars(6);

    assertThrows(ValidationException.class, () -> roomManager.addRoom(room));
  }

  // ==================== checkIn ====================

  @Test
  @DisplayName("checkIn - успешное заселение")
  void checkIn_positive() {
    Room room = createValidRoom();
    room.setNumber(101);
    List<Guest> guests = List.of(createValidGuest());

    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomRepository.save(room)).thenReturn(room);

    boolean result = roomManager.checkIn(101, guests,
        LocalDate.now(), LocalDate.now().plusDays(5));

    assertTrue(result);
    assertTrue(room.isOccupied());
  }

  @Test
  @DisplayName("checkIn - комната не найдена")
  void checkIn_negative_roomNotFound() {
    List<Guest> guests = List.of(createValidGuest());
    when(roomRepository.findByNumber(999)).thenReturn(null);

    assertThrows(RoomNotFoundException.class, () ->
        roomManager.checkIn(999, guests,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkIn - комната на обслуживании")
  void checkIn_negative_roomUnderMaintenance() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setUnderMaintenance(true);
    List<Guest> guests = List.of(createValidGuest());
    when(roomRepository.findByNumber(101)).thenReturn(room);

    assertThrows(RoomUnderMaintenanceException.class, () ->
        roomManager.checkIn(101, guests,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkIn - комната занята")
  void checkIn_negative_roomOccupied() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setOccupied(true);
    List<Guest> guests = List.of(createValidGuest());
    when(roomRepository.findByNumber(101)).thenReturn(room);

    assertThrows(RoomOccupiedException.class, () ->
        roomManager.checkIn(101, guests,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkIn - превышена вместимость")
  void checkIn_negative_capacityExceeded() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setCapacity(2);
    List<Guest> guests = List.of(createValidGuest(), createValidGuest(), createValidGuest());
    when(roomRepository.findByNumber(101)).thenReturn(room);

    assertThrows(RoomCapacityExceededException.class, () ->
        roomManager.checkIn(101, guests,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkIn - пустой список гостей")
  void checkIn_negative_emptyGuestList() {
    assertThrows(ValidationException.class, () ->
        roomManager.checkIn(101, new ArrayList<>(),
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkIn - null даты")
  void checkIn_negative_nullDates() {
    List<Guest> guests = List.of(createValidGuest());

    assertThrows(ValidationException.class, () ->
        roomManager.checkIn(101, guests, null, null));
  }

  // ==================== checkOut ====================

  @Test
  @DisplayName("checkOut - успешное выселение")
  void checkOut_positive() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setOccupied(true);
    room.setGuests(new ArrayList<>());

    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomRepository.save(room)).thenReturn(room);

    boolean result = roomManager.checkOut(101);

    assertTrue(result);
    assertFalse(room.isOccupied());
  }

  @Test
  @DisplayName("checkOut - комната не найдена")
  void checkOut_negative_roomNotFound() {
    when(roomRepository.findByNumber(999)).thenReturn(null);

    assertThrows(RoomNotFoundException.class, () -> roomManager.checkOut(999));
  }

  @Test
  @DisplayName("checkOut - комната пуста")
  void checkOut_negative_roomEmpty() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setOccupied(false);
    when(roomRepository.findByNumber(101)).thenReturn(room);

    assertThrows(GuestNotCheckedInException.class, () -> roomManager.checkOut(101));
  }

  // ==================== setRoomMaintenance ====================

  @Test
  @DisplayName("setRoomMaintenance - установка обслуживания")
  void setRoomMaintenance_positive() {
    Room room = createValidRoom();
    room.setNumber(101);
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomConfig.isStatusChangeEnabled()).thenReturn(true);
    when(roomRepository.save(room)).thenReturn(room);

    boolean result = roomManager.setRoomMaintenance(101, true);

    assertTrue(result);
    assertTrue(room.isUnderMaintenance());
  }

  @Test
  @DisplayName("setRoomMaintenance - комната не найдена")
  void setRoomMaintenance_negative_roomNotFound() {
    when(roomRepository.findByNumber(999)).thenReturn(null);

    assertThrows(RoomNotFoundException.class, () ->
        roomManager.setRoomMaintenance(999, true));
  }

  @Test
  @DisplayName("setRoomMaintenance - изменение статуса отключено")
  void setRoomMaintenance_negative_statusChangeDisabled() {
    Room room = createValidRoom();
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomConfig.isStatusChangeEnabled()).thenReturn(false);

    assertThrows(IllegalStateException.class, () ->
        roomManager.setRoomMaintenance(101, true));
  }

  @Test
  @DisplayName("setRoomMaintenance - установка обслуживания занятой комнаты")
  void setRoomMaintenance_negative_occupiedRoom() {
    Room room = createValidRoom();
    room.setNumber(101);
    room.setOccupied(true);
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomConfig.isStatusChangeEnabled()).thenReturn(true);

    assertThrows(RoomOccupiedException.class, () ->
        roomManager.setRoomMaintenance(101, true));
  }

  // ==================== getSortedRooms ====================

  @Test
  @DisplayName("getSortedRooms - сортировка комнат")
  void getSortedRooms_positive() {
    List<Room> rooms = List.of(createValidRoom());
    when(roomRepository.findAll()).thenReturn(rooms);

    List<Room> result = roomManager.getSortedRooms(RoomSortOption.BY_NUMBER);

    assertNotNull(result);
    assertFalse(result.isEmpty());
  }

  // ==================== getFreeRooms ====================

  @Test
  @DisplayName("getFreeRooms - получение свободных комнат")
  void getFreeRooms_positive() {
    Room room = createValidRoom();
    room.setOccupied(false);
    room.setUnderMaintenance(false);
    when(roomRepository.findAll()).thenReturn(List.of(room));

    List<Room> result = roomManager.getFreeRooms(RoomSortOption.BY_NUMBER);

    assertNotNull(result);
  }

  // ==================== countFreeRooms ====================

  @Test
  @DisplayName("countFreeRooms - подсчет свободных комнат")
  void countFreeRooms_positive() {
    when(roomRepository.countFree()).thenReturn(5);

    int result = roomManager.countFreeRooms();

    assertEquals(5, result);
  }

  // ==================== findRoomsThatWillBeFree ====================

  @Test
  @DisplayName("findRoomsThatWillBeFree - поиск доступных комнат")
  void findRoomsThatWillBeFree_positive() {
    Room room = createValidRoom();
    room.setOccupied(false);
    when(roomRepository.findAll()).thenReturn(List.of(room));

    List<Room> result = roomManager.findRoomsThatWillBeFree(LocalDate.now());

    assertNotNull(result);
  }

  @Test
  @DisplayName("findRoomsThatWillBeFree - null дата")
  void findRoomsThatWillBeFree_negative_nullDate() {
    assertThrows(ValidationException.class, () ->
        roomManager.findRoomsThatWillBeFree(null));
  }

  // ==================== fullRoomPrice ====================

  @Test
  @DisplayName("fullRoomPrice - расчет стоимости")
  void fullRoomPrice_positive() {
    Room room = createValidRoom();
    room.setPrice(1000);
    room.setCheckInDate(LocalDate.now());
    room.setCheckOutDate(LocalDate.now().plusDays(5));

    double result = roomManager.fullRoomPrice(room);

    assertEquals(5000, result);
  }

  @Test
  @DisplayName("fullRoomPrice - null даты возвращает 0")
  void fullRoomPrice_positive_nullDates() {
    Room room = createValidRoom();
    room.setPrice(1000);

    double result = roomManager.fullRoomPrice(room);

    assertEquals(0.0, result);
  }

  @Test
  @DisplayName("fullRoomPrice - null комната")
  void fullRoomPrice_negative_nullRoom() {
    assertThrows(ValidationException.class, () ->
        roomManager.fullRoomPrice(null));
  }

  // ==================== getRoomHistory ====================

  @Test
  @DisplayName("getRoomHistory - получение истории")
  void getRoomHistory_positive() {
    Room room = createValidRoom();
    room.setId(1L);
    room.setNumber(101);
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomConfig.getHistorySize()).thenReturn(10);
    when(stayHistoryRepository.findByRoomId(1L, 10)).thenReturn(List.of("History entry"));

    List<String> result = roomManager.getRoomHistory(101);

    assertNotNull(result);
    assertFalse(result.isEmpty());
  }

  @Test
  @DisplayName("getRoomHistory - комната не найдена")
  void getRoomHistory_negative_roomNotFound() {
    when(roomRepository.findByNumber(999)).thenReturn(null);

    assertThrows(RoomNotFoundException.class, () ->
        roomManager.getRoomHistory(999));
  }

  // ==================== changeRoomPrice ====================

  @Test
  @DisplayName("changeRoomPrice - изменение цены")
  void changeRoomPrice_positive() {
    Room room = createValidRoom();
    room.setNumber(101);
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomRepository.save(room)).thenReturn(room);

    roomManager.changeRoomPrice(101, 2000);

    assertEquals(2000, room.getPrice());
  }

  @Test
  @DisplayName("changeRoomPrice - отрицательная цена")
  void changeRoomPrice_negative_negativePrice() {
    assertThrows(ValidationException.class, () ->
        roomManager.changeRoomPrice(101, -100));
  }

  @Test
  @DisplayName("changeRoomPrice - комната не найдена")
  void changeRoomPrice_negative_roomNotFound() {
    when(roomRepository.findByNumber(999)).thenReturn(null);

    assertThrows(RoomNotFoundException.class, () ->
        roomManager.changeRoomPrice(999, 2000));
  }

  // ==================== findRoomByNumber ====================

  @Test
  @DisplayName("findRoomByNumber - комната найдена")
  void findRoomByNumber_positive() {
    Room room = createValidRoom();
    when(roomRepository.findByNumber(101)).thenReturn(room);

    Room result = roomManager.findRoomByNumber(101);

    assertNotNull(result);
  }

  @Test
  @DisplayName("findRoomByNumber - комната не найдена")
  void findRoomByNumber_negative_notFound() {
    when(roomRepository.findByNumber(999)).thenReturn(null);

    Room result = roomManager.findRoomByNumber(999);

    assertNull(result);
  }

  // ==================== Helper Methods ====================

  private Room createValidRoom() {
    Room room = new Room();
    room.setId(1L);
    room.setNumber(101);
    room.setCapacity(2);
    room.setPrice(1000);
    room.setStars(4);
    return room;
  }

  private Guest createValidGuest() {
    Guest guest = new Guest();
    guest.setId(1L);
    guest.setFirstName("Иван");
    guest.setSecondName("Иванов");
    guest.setAge(25);
    return guest;
  }
}
