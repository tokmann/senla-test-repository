package service;

import hotel.db.interfaces.ServiceRepository;
import hotel.enums.ServiceSortOption;
import hotel.exceptions.ValidationException;
import hotel.exceptions.services.ServiceAlreadyExistsException;
import hotel.exceptions.services.ServiceNotFoundException;
import hotel.model.Service;
import hotel.service.ServiceManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тесты ServiceManager")
class ServiceManagerTest {

  @Mock
  private ServiceRepository serviceRepository;

  private ServiceManager serviceManager;

  @BeforeEach
  void setUp() {
    serviceManager = new ServiceManager(serviceRepository);
  }

  // ==================== addService ====================

  @Test
  @DisplayName("addService - успешное добавление услуги")
  void addService_positive() {
    Service service = createValidService();
    when(serviceRepository.findByName("SPA")).thenReturn(null);
    when(serviceRepository.save(service)).thenReturn(service);

    Service result = serviceManager.addService(service);

    assertNotNull(result);
    verify(serviceRepository).save(service);
  }

  @Test
  @DisplayName("addService - услуга с таким именем уже существует")
  void addService_negative_serviceExists() {
    Service service = createValidService();
    Service existingService = createValidService();
    when(serviceRepository.findByName("SPA")).thenReturn(existingService);

    assertThrows(ServiceAlreadyExistsException.class, () ->
        serviceManager.addService(service));
  }

  @Test
  @DisplayName("addService - пустое название услуги")
  void addService_negative_emptyName() {
    Service service = createValidService();
    service.setName("");

    assertThrows(ValidationException.class, () -> serviceManager.addService(service));
  }

  @Test
  @DisplayName("addService - null название услуги")
  void addService_negative_nullName() {
    Service service = createValidService();
    service.setName(null);

    assertThrows(ValidationException.class, () -> serviceManager.addService(service));
  }

  @Test
  @DisplayName("addService - отрицательная цена")
  void addService_negative_negativePrice() {
    Service service = createValidService();
    service.setPrice(-100);

    assertThrows(ValidationException.class, () -> serviceManager.addService(service));
  }

  // ==================== changeServicePrice ====================

  @Test
  @DisplayName("changeServicePrice - успешное изменение цены")
  void changeServicePrice_positive() {
    Service service = createValidService();
    when(serviceRepository.findByName("SPA")).thenReturn(service);
    when(serviceRepository.save(service)).thenReturn(service);

    serviceManager.changeServicePrice("SPA", 2000);

    assertEquals(2000, service.getPrice());
    verify(serviceRepository).save(service);
  }

  @Test
  @DisplayName("changeServicePrice - пустое название услуги")
  void changeServicePrice_negative_emptyName() {
    assertThrows(ValidationException.class, () ->
        serviceManager.changeServicePrice("", 2000));
  }

  @Test
  @DisplayName("changeServicePrice - null название услуги")
  void changeServicePrice_negative_nullName() {
    assertThrows(ValidationException.class, () ->
        serviceManager.changeServicePrice(null, 2000));
  }

  @Test
  @DisplayName("changeServicePrice - отрицательная цена")
  void changeServicePrice_negative_negativePrice() {
    assertThrows(ValidationException.class, () ->
        serviceManager.changeServicePrice("SPA", -100));
  }

  @Test
  @DisplayName("changeServicePrice - услуга не найдена")
  void changeServicePrice_negative_serviceNotFound() {
    when(serviceRepository.findByName("SPA")).thenReturn(null);

    assertThrows(ServiceNotFoundException.class, () ->
        serviceManager.changeServicePrice("SPA", 2000));
  }

  // ==================== getSortedServices ====================

  @Test
  @DisplayName("getSortedServices - сортировка услуг")
  void getSortedServices_positive() {
    List<Service> services = List.of(createValidService());
    when(serviceRepository.findAll()).thenReturn(services);

    List<Service> result = serviceManager.getSortedServices(ServiceSortOption.BY_NAME);

    assertNotNull(result);
    assertFalse(result.isEmpty());
  }

  // ==================== getAllServices ====================

  @Test
  @DisplayName("getAllServices - получение всех услуг")
  void getAllServices_positive() {
    List<Service> services = List.of(createValidService());
    when(serviceRepository.findAll()).thenReturn(services);

    List<Service> result = serviceManager.getAllServices();

    assertNotNull(result);
    assertFalse(result.isEmpty());
  }

  // ==================== findByName ====================

  @Test
  @DisplayName("findByName - услуга найдена")
  void findByName_positive() {
    Service service = createValidService();
    when(serviceRepository.findByName("SPA")).thenReturn(service);

    Service result = serviceManager.findByName("SPA");

    assertNotNull(result);
  }

  @Test
  @DisplayName("findByName - пустое название")
  void findByName_negative_emptyName() {
    assertThrows(ValidationException.class, () ->
        serviceManager.findByName(""));
  }

  @Test
  @DisplayName("findByName - null название")
  void findByName_negative_nullName() {
    assertThrows(ValidationException.class, () ->
        serviceManager.findByName(null));
  }

  @Test
  @DisplayName("findByName - услуга не найдена")
  void findByName_negative_notFound() {
    when(serviceRepository.findByName("SPA")).thenReturn(null);

    Service result = serviceManager.findByName("SPA");

    assertNull(result);
  }

  // ==================== getServiceById ====================

  @Test
  @DisplayName("getServiceById - услуга найдена")
  void getServiceById_positive() {
    Service service = createValidService();
    service.setId(1L);
    when(serviceRepository.findById(1L)).thenReturn(service);

    Service result = serviceManager.getServiceById(1L);

    assertNotNull(result);
    assertEquals(1L, result.getId());
  }

  @Test
  @DisplayName("getServiceById - услуга не найдена")
  void getServiceById_negative_notFound() {
    when(serviceRepository.findById(999L)).thenReturn(null);

    assertThrows(ServiceNotFoundException.class, () ->
        serviceManager.getServiceById(999L));
  }

  // ==================== Helper Methods ====================

  private Service createValidService() {
    Service service = new Service();
    service.setId(1L);
    service.setName("SPA");
    service.setPrice(1000);
    return service;
  }
}
