package ru.senla.tasks.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TransferStatus {

  DONE("готово"),
  ERROR("завершилось с ошибкой");

  private final String value;

  TransferStatus(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @JsonCreator
  public static TransferStatus fromValue(String value) {
    for (TransferStatus status : TransferStatus.values()) {
      if (status.value.equals(value)) {
        return status;
      }
    }
    throw new IllegalArgumentException("Неизвестный статус: " + value);
  }
}
