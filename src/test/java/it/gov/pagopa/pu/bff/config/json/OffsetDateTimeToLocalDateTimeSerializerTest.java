package it.gov.pagopa.pu.bff.config.json;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import tools.jackson.core.JsonGenerator;

import java.time.OffsetDateTime;

class OffsetDateTimeToLocalDateTimeSerializerTest {

  private final OffsetDateTimeToLocalDateTimeSerializer serializer = new OffsetDateTimeToLocalDateTimeSerializer();

  @Test
  void whenDeserializeThenCallHandler(){
    try(MockedStatic<OffsetDateTimeToLocalDateTimeSerializer> serializerStatic = Mockito.mockStatic(OffsetDateTimeToLocalDateTimeSerializer.class)){
      OffsetDateTime value = OffsetDateTime.now();
      String expectedResult = "FORMATTEDLOCALDATETIME";
      JsonGenerator gen = Mockito.mock(JsonGenerator.class);

      serializerStatic.when(()-> OffsetDateTimeToLocalDateTimeSerializer.formatLocalDateTime(value))
          .thenReturn(expectedResult);

      serializer.serialize(value, gen, null);

      Mockito.verify(gen)
        .writeString(expectedResult);
    }
  }

  @Test
  void givenNullWhenDeserializeThenDoNothing(){
    JsonGenerator gen = Mockito.mock(JsonGenerator.class);

    serializer.serialize(null, gen, null);

    Mockito.verifyNoInteractions(gen);
  }
}
