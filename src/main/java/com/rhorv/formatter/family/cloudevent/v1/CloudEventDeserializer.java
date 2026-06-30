package events.formatter.family.cloudevent.v1;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import events.IMessage;
import events.Message;
import events.formatter.Envelope;
import events.formatter.IDeserializeMessage;
import events.formatter.family.rjs1.GsonClassDto;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.IOUtils;
import org.everit.json.schema.Schema;
import org.everit.json.schema.loader.SchemaLoader;
import org.joda.time.DateTime;
import org.json.JSONObject;
import org.json.JSONTokener;

public class CloudEventDeserializer implements IDeserializeMessage {

  public static final String NAME = "cloudevent";
  private String baseSchema;

  public CloudEventDeserializer(String baseSchema) {
    this.baseSchema = baseSchema;
  }

  public IMessage deserialize(Envelope envelope) throws Exception {

    String messageBody = new String(envelope.getBody(), StandardCharsets.UTF_8);
    JSONObject rawSchema = new JSONObject(new JSONTokener(this.baseSchema));
    Schema schema = SchemaLoader.load(rawSchema);
    schema.validate(
        new JSONObject(messageBody)); // throws a ValidationException if this object is invalid

    GsonBuilder builder = new GsonBuilder();
    Gson gson =
        builder.setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
    CloudEventGsonClassDto dto = gson.fromJson(messageBody, CloudEventGsonClassDto.class);

    String[] parts = dto.type.split("\\.");

    return new Message(
        parts[0],
        dto.data,
        Integer.parseInt(parts[1].substring(1)),
        new DateTime(dto.time),
        dto.category
    );
  }
}
