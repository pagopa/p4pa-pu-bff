package it.gov.pagopa.pu.bff.config.json;

import it.gov.pagopa.pu.bff.utils.DateUtils;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class OffsetDateTimeToLocalDateTimeSerializer extends ValueSerializer<OffsetDateTime> {

  public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS");

  @Override
  public void serialize(OffsetDateTime value, tools.jackson.core.JsonGenerator gen, SerializationContext ctxt) throws JacksonException {
    if(value!=null) {
      gen.writeString(formatLocalDateTime(value));
    }
  }

  public static String formatLocalDateTime(OffsetDateTime value) {
    LocalDateTime localDateTime = DateUtils.toLocalDateTime(value);
    return localDateTime.format(DATE_TIME_FORMATTER);
  }
}

