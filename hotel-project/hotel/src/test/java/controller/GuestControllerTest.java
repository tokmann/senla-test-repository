package controller;

import com.fasterxml.jackson.databind.SerializationFeature;
import hotel.controller.GuestController;
import hotel.dto.CheckInDto;
import hotel.dto.CreateGuestDto;
import hotel.dto.GuestDto;
import hotel.enums.GuestSortOption;
import hotel.enums.ServiceSortOption;
import hotel.exceptions.GlobalExceptionHandler;
import hotel.mapper.GuestMapper;
import hotel.mapper.ServiceMapper;
import hotel.model.Guest;
import hotel.model.Service;
import hotel.service.interfaces.IGuestManager;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты GuestController")
class GuestControllerTest {

  @Mock
  private IGuestManager guestManager;

  @Mock
  private GuestMapper guestMapper;

  @Mock
  private ServiceMapper serviceMapper;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    GuestController controller = new GuestController(guestManager, guestMapper, serviceMapper);
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
    objectMapper = new ObjectMapper();
  }

  // ==================== registerGuest ====================

  @Test
  @DisplayName("registerGuest - успешная регистрация")
  void registerGuest_positive() throws Exception {
    CreateGuestDto dto = new CreateGuestDto(25, "Иван", "Иванов");
    Guest guest = new Guest();
    guest.setId(1L);
    GuestDto guestDto = new GuestDto(1L, 25, "Иван", "Иванов");

    when(guestMapper.toEntity(any(CreateGuestDto.class))).thenReturn(guest);
    when(guestManager.addGuest(guest)).thenReturn(guest);
    when(guestMapper.toDto(guest)).thenReturn(guestDto);

    mockMvc.perform(post("/api/guests")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.firstName").value("Иван"));
  }

  // ==================== checkInGuest ====================

  @Test
  @DisplayName("checkInGuest - успешное заселение")
  void checkInGuest_positive() throws Exception {
    when(guestManager.checkInGuest(anyLong(), anyInt(), any(), any())).thenReturn(true);

    String json = """
            {
                "guestId": 1,
                "roomNumber": 101,
                "checkIn": "2026-03-29",
                "checkOut": "2026-04-03"
            }
            """;

    mockMvc.perform(post("/api/guests/check-in")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isOk())
        .andExpect(content().string("true"));
  }

  // ==================== checkOutGuest ====================

  @Test
  @DisplayName("checkOutGuest - успешное выселение")
  void checkOutGuest_positive() throws Exception {
    when(guestManager.checkOutGuest(1L)).thenReturn(true);

    mockMvc.perform(post("/api/guests/1/check-out"))
        .andExpect(status().isOk())
        .andExpect(content().string("true"));
  }

  // ==================== getSortedGuests ====================

  @Test
  @DisplayName("getSortedGuests - получение отсортированных гостей")
  void getSortedGuests_positive() throws Exception {
    Guest guest = new Guest();
    guest.setId(1L);
    GuestDto guestDto = new GuestDto(1L, 25, "Иван", "Иванов");

    when(guestManager.getSortedGuests(any(GuestSortOption.class))).thenReturn(List.of(guest));
    when(guestMapper.toDto(guest)).thenReturn(guestDto);

    mockMvc.perform(get("/api/guests/sorted")
            .param("option", "BY_NAME"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1));
  }

  // ==================== findGuestByFullName ====================

  @Test
  @DisplayName("findGuestByFullName - гость найден")
  void findGuestByFullName_positive() throws Exception {
    Guest guest = new Guest();
    guest.setId(1L);
    GuestDto guestDto = new GuestDto(1L, 25, "Иван", "Иванов");

    when(guestManager.findGuestByFullName("Иван Иванов")).thenReturn(guest);
    when(guestMapper.toDto(guest)).thenReturn(guestDto);

    mockMvc.perform(get("/api/guests/search")
            .param("fullName", "Иван Иванов"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));
  }

  @Test
  @DisplayName("findGuestByFullName - гость не найден")
  void findGuestByFullName_negative_notFound() throws Exception {
    when(guestManager.findGuestByFullName("Неизвестный")).thenReturn(null);

    mockMvc.perform(get("/api/guests/search")
            .param("fullName", "Неизвестный"))
        .andExpect(status().isNotFound());
  }

  // ==================== getGuestServices ====================

  @Test
  @DisplayName("getGuestServices - получение услуг гостя")
  void getGuestServices_positive() throws Exception {
    Guest guest = new Guest();
    Service service = new Service();
    hotel.dto.ServiceDto serviceDto = new  hotel.dto.ServiceDto(1L, "SPA", "SPA proceduderes", 1000);

    when(guestManager.getGuestById(1L)).thenReturn(guest);
    when(guestManager.getSortedGuestServices(eq(guest), any(ServiceSortOption.class)))
        .thenReturn(List.of(service));
    when(serviceMapper.toDto(service)).thenReturn(serviceDto);

    mockMvc.perform(get("/api/guests/1/services")
            .param("option", "BY_NAME"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1));
  }

  @Test
  @DisplayName("getGuestServices - гость не найден")
  void getGuestServices_negative_guestNotFound() throws Exception {
    when(guestManager.getGuestById(999L)).thenReturn(null);

    mockMvc.perform(get("/api/guests/999/services")
            .param("option", "BY_NAME"))
        .andExpect(status().isNotFound());
  }

  // ==================== countGuests ====================

  @Test
  @DisplayName("countGuests - подсчет гостей")
  void countGuests_positive() throws Exception {
    when(guestManager.countGuests()).thenReturn(10);

    mockMvc.perform(get("/api/guests/count"))
        .andExpect(status().isOk())
        .andExpect(content().string("10"));
  }

  // ==================== addServiceToGuestByName ====================

  @Test
  @DisplayName("addServiceToGuestByName - успешное добавление услуги")
  void addServiceToGuestByName_positive() throws Exception {
    when(guestManager.addServiceToGuestByName("Иван Иванов", "SPA")).thenReturn(true);

    mockMvc.perform(post("/api/guests/Иван Иванов/services/SPA"))
        .andExpect(status().isOk())
        .andExpect(content().string("true"));
  }
}