package service;

import hotel.db.interfaces.GuestRepository;
import hotel.db.interfaces.GuestServiceRepository;
import hotel.db.interfaces.RoomRepository;
import hotel.enums.GuestSortOption;
import hotel.enums.ServiceSortOption;
import hotel.exceptions.ValidationException;
import hotel.exceptions.guests.GuestAlreadyCheckedInException;
import hotel.exceptions.guests.GuestException;
import hotel.exceptions.guests.GuestNotCheckedInException;
import hotel.exceptions.guests.GuestNotFoundException;
import hotel.exceptions.services.ServiceNotFoundException;
import hotel.model.Guest;
import hotel.model.Room;
import hotel.model.Service;
import hotel.service.GuestManager;
import hotel.service.interfaces.IRoomManager;
import hotel.service.interfaces.IServiceManager;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты GuestManager")
class GuestManagerTest {

  @Mock
  private GuestRepository guestRepository;

  @Mock
  private RoomRepository roomRepository;

  @Mock
  private GuestServiceRepository guestServiceRepository;

  @Mock
  private IRoomManager roomManager;

  @Mock
  private IServiceManager serviceManager;

  private GuestManager guestManager;

  @BeforeEach
  void setUp() {
    guestManager = new GuestManager(guestRepository, roomRepository,
        guestServiceRepository, roomManager, serviceManager);
  }

  // ==================== addGuest ====================

  @Test
  @DisplayName("addGuest - успешное добавление гостя")
  void addGuest_positive() {
    Guest guest = createValidGuest();

    Guest result = guestManager.addGuest(guest);

    assertNotNull(result);
    verify(guestRepository).save(guest);
  }

  @Test
  @DisplayName("addGuest - гость null")
  void addGuest_negative_guestNull() {
    assertThrows(ValidationException.class, () -> guestManager.addGuest(null));
  }

  @Test
  @DisplayName("addGuest - пустое имя")
  void addGuest_negative_emptyFirstName() {
    Guest guest = createValidGuest();
    guest.setFirstName("");

    assertThrows(ValidationException.class, () -> guestManager.addGuest(guest));
  }

  // ==================== removeGuest ====================

  @Test
  @DisplayName("removeGuest - успешное удаление гостя")
  void removeGuest_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    when(guestRepository.findById(1L)).thenReturn(guest);

    guestManager.removeGuest(guest);

    verify(guestRepository).delete(guest);
  }

  @Test
  @DisplayName("removeGuest - гость null")
  void removeGuest_negative_guestNull() {
    assertThrows(ValidationException.class, () -> guestManager.removeGuest(null));
  }

  @Test
  @DisplayName("removeGuest - гость не найден")
  void removeGuest_negative_guestNotFound() {
    Guest guest = createValidGuest();
    guest.setId(999L);
    when(guestRepository.findById(999L)).thenReturn(null);

    assertThrows(GuestNotFoundException.class, () -> guestManager.removeGuest(guest));
  }

  @Test
  @DisplayName("removeGuest - попытка удалить заселенного гостя")
  void removeGuest_negative_guestCheckedIn() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    Room room = new Room();
    room.setNumber(101);
    guest.setRoom(room);
    when(guestRepository.findById(1L)).thenReturn(guest);

    assertThrows(GuestException.class, () -> guestManager.removeGuest(guest));
  }

  // ==================== countGuests ====================

  @Test
  @DisplayName("countGuests - получение количества гостей")
  void countGuests_positive() {
    when(guestRepository.count()).thenReturn(10);

    int result = guestManager.countGuests();

    assertEquals(10, result);
  }

  // ==================== getGuestById ====================

  @Test
  @DisplayName("getGuestById - гость найден")
  void getGuestById_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    when(guestRepository.findById(1L)).thenReturn(guest);

    Guest result = guestManager.getGuestById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
  }

  @Test
  @DisplayName("getGuestById - гость не найден")
  void getGuestById_negative_notFound() {
    when(guestRepository.findById(999L)).thenReturn(null);

    Guest result = guestManager.getGuestById(999L);

    assertNull(result);
  }

  // ==================== findGuestByFullName ====================

  @Test
  @DisplayName("findGuestByFullName - гость найден")
  void findGuestByFullName_positive() {
    Guest guest = createValidGuest();
    when(guestRepository.findAll()).thenReturn(List.of(guest));

    Guest result = guestManager.findGuestByFullName("Иван Иванов");

    assertNotNull(result);
  }

  @Test
  @DisplayName("findGuestByFullName - пустое имя")
  void findGuestByFullName_negative_emptyName() {
    assertThrows(ValidationException.class, () ->
        guestManager.findGuestByFullName(""));
  }

  @Test
  @DisplayName("findGuestByFullName - null имя")
  void findGuestByFullName_negative_nullName() {
    assertThrows(ValidationException.class, () ->
        guestManager.findGuestByFullName(null));
  }

  // ==================== checkInGuest ====================

  @Test
  @DisplayName("checkInGuest - успешное заселение")
  void checkInGuest_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    Room room = new Room();
    room.setNumber(101);

    when(guestRepository.findById(1L)).thenReturn(guest);
    when(roomRepository.findByNumber(101)).thenReturn(room);
    when(roomManager.checkIn(eq(101), anyList(), any(), any())).thenReturn(true);

    boolean result = guestManager.checkInGuest(1L, 101,
        LocalDate.now(), LocalDate.now().plusDays(5));

    assertTrue(result);
    verify(guestRepository).save(guest);
  }

  @Test
  @DisplayName("checkInGuest - null дата заселения")
  void checkInGuest_negative_nullCheckIn() {
    assertThrows(ValidationException.class, () ->
        guestManager.checkInGuest(1L, 101, null, LocalDate.now()));
  }

  @Test
  @DisplayName("checkInGuest - дата выселения раньше заселения")
  void checkInGuest_negative_checkOutBeforeCheckIn() {
    assertThrows(ValidationException.class, () ->
        guestManager.checkInGuest(1L, 101,
            LocalDate.now().plusDays(5), LocalDate.now()));
  }

  @Test
  @DisplayName("checkInGuest - гость не найден")
  void checkInGuest_negative_guestNotFound() {
    when(guestRepository.findById(999L)).thenReturn(null);

    assertThrows(GuestNotFoundException.class, () ->
        guestManager.checkInGuest(999L, 101,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  @Test
  @DisplayName("checkInGuest - гость уже заселен")
  void checkInGuest_negative_alreadyCheckedIn() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    guest.setRoom(new Room());
    when(guestRepository.findById(1L)).thenReturn(guest);

    assertThrows(GuestAlreadyCheckedInException.class, () ->
        guestManager.checkInGuest(1L, 101,
            LocalDate.now(), LocalDate.now().plusDays(5)));
  }

  // ==================== checkOutGuest ====================

  @Test
  @DisplayName("checkOutGuest - успешное выселение")
  void checkOutGuest_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    Room room = new Room();
    room.setNumber(101);
    guest.setRoom(room);

    when(guestRepository.findById(1L)).thenReturn(guest);
    when(roomManager.checkOut(101, 1L)).thenReturn(true);

    boolean result = guestManager.checkOutGuest(1L);

    assertTrue(result);
  }

  @Test
  @DisplayName("checkOutGuest - гость не найден")
  void checkOutGuest_negative_guestNotFound() {
    when(guestRepository.findById(999L)).thenReturn(null);

    assertThrows(GuestNotFoundException.class, () ->
        guestManager.checkOutGuest(999L));
  }

  @Test
  @DisplayName("checkOutGuest - гость не заселен")
  void checkOutGuest_negative_notCheckedIn() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    when(guestRepository.findById(1L)).thenReturn(guest);

    assertThrows(GuestNotCheckedInException.class, () ->
        guestManager.checkOutGuest(1L));
  }

  // ==================== getSortedGuests ====================

  @Test
  @DisplayName("getSortedGuests - сортировка гостей")
  void getSortedGuests_positive() {
    List<Guest> guests = List.of(createValidGuest());
    when(guestRepository.findAll()).thenReturn(guests);

    List<Guest> result = guestManager.getSortedGuests(GuestSortOption.BY_NAME);

    assertNotNull(result);
    assertFalse(result.isEmpty());
  }

  // ==================== getSortedGuestServices ====================

  @Test
  @DisplayName("getSortedGuestServices - получение услуг гостя")
  void getSortedGuestServices_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    List<Service> services = new ArrayList<>();
    when(guestServiceRepository.findServicesByGuestId(1L)).thenReturn(services);

    List<Service> result = guestManager.getSortedGuestServices(guest, ServiceSortOption.BY_NAME);

    assertNotNull(result);
  }

  @Test
  @DisplayName("getSortedGuestServices - null гость")
  void getSortedGuestServices_negative_nullGuest() {
    assertThrows(ValidationException.class, () ->
        guestManager.getSortedGuestServices(null, ServiceSortOption.BY_NAME));
  }

  // ==================== addServiceToGuestByName ====================

  @Test
  @DisplayName("addServiceToGuestByName - успешное добавление услуги")
  void addServiceToGuestByName_positive() {
    Guest guest = createValidGuest();
    guest.setId(1L);
    Service service = new Service();
    service.setId(1L);
    service.setName("SPA");

    when(guestRepository.findAll()).thenReturn(List.of(guest));
    when(serviceManager.findByName("SPA")).thenReturn(service);

    boolean result = guestManager.addServiceToGuestByName("Иван Иванов", "SPA");

    assertTrue(result);
  }

  @Test
  @DisplayName("addServiceToGuestByName - пустое имя гостя")
  void addServiceToGuestByName_negative_emptyGuestName() {
    assertThrows(ValidationException.class, () ->
        guestManager.addServiceToGuestByName("", "SPA"));
  }

  @Test
  @DisplayName("addServiceToGuestByName - пустое название услуги")
  void addServiceToGuestByName_negative_emptyServiceName() {
    assertThrows(ValidationException.class, () ->
        guestManager.addServiceToGuestByName("Иван Иванов", ""));
  }

  @Test
  @DisplayName("addServiceToGuestByName - гость не найден")
  void addServiceToGuestByName_negative_guestNotFound() {
    when(guestRepository.findAll()).thenReturn(new ArrayList<>());

    assertThrows(GuestNotFoundException.class, () ->
        guestManager.addServiceToGuestByName("Иван Иванов", "SPA"));
  }

  @Test
  @DisplayName("addServiceToGuestByName - услуга не найдена")
  void addServiceToGuestByName_negative_serviceNotFound() {
    Guest guest = createValidGuest();
    when(guestRepository.findAll()).thenReturn(List.of(guest));
    when(serviceManager.findByName("SPA")).thenReturn(null);

    assertThrows(ServiceNotFoundException.class, () ->
        guestManager.addServiceToGuestByName("Иван Иванов", "SPA"));
  }

  // ==================== Helper Methods ====================

  private Guest createValidGuest() {
    Guest guest = new Guest();
    guest.setId(1L);
    guest.setFirstName("Иван");
    guest.setSecondName("Иванов");
    guest.setAge(25);
    return guest;
  }
}
