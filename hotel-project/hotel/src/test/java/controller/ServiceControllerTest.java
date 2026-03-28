package controller;

import hotel.controller.ServiceController;
import hotel.dto.CreateServiceDto;
import hotel.dto.ServiceDto;
import hotel.enums.ServiceSortOption;
import hotel.exceptions.GlobalExceptionHandler;
import hotel.mapper.ServiceMapper;
import hotel.model.Service;
import hotel.service.interfaces.IServiceManager;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты ServiceController")
class ServiceControllerTest {

  @Mock
  private IServiceManager serviceManager;

  @Mock
  private ServiceMapper serviceMapper;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    ServiceController controller = new ServiceController(serviceManager, serviceMapper);
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
    objectMapper = new ObjectMapper();
  }

  // ==================== addService ====================

  @Test
  @DisplayName("addService - успешное добавление услуги")
  void addService_positive() throws Exception {
    CreateServiceDto dto = new CreateServiceDto("SPA", "SPA procuderes", 1000);
    Service service = new Service();
    service.setId(1L);
    service.setName("SPA");
    ServiceDto serviceDto = new ServiceDto(1L, "SPA", "SPA procuderes", 1000);

    when(serviceMapper.toEntity(any(CreateServiceDto.class))).thenReturn(service);
    when(serviceManager.addService(service)).thenReturn(service);
    when(serviceMapper.toDto(service)).thenReturn(serviceDto);

    mockMvc.perform(post("/api/services")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("SPA"));
  }

  // ==================== getServices ====================

  @Test
  @DisplayName("getServices - получение списка услуг")
  void getServices_positive() throws Exception {
    Service service = new Service();
    service.setId(1L);
    ServiceDto serviceDto = new ServiceDto(1L, "SPA", "SPA procudures", 1000);

    when(serviceManager.getSortedServices(any(ServiceSortOption.class)))
        .thenReturn(List.of(service));
    when(serviceMapper.toDto(service)).thenReturn(serviceDto);

    mockMvc.perform(get("/api/services")
            .param("option", "BY_NAME"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("SPA"));
  }
}