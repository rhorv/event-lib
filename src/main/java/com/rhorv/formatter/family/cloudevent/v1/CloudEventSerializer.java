package events.formatter.family.cloudevent.v1;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import events.IMessage;
import events.formatter.Envelope;
import events.formatter.ISerializeMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CloudEventSerializer implements ISerializeMessage {

  private String contextName;
  public static final String NAME = "cloudevent";
  private String contentTypeKey;

  public CloudEventSerializer(String contextName, String contentTypeKey) {
    this.contextName = contextName;
    this.contentTypeKey = contentTypeKey;
  }

  public Envelope serialize(IMessage message) throws Exception {
    CloudEventGsonClassDto dto = new CloudEventGsonClassDto();
    dto.id = UUID.randomUUID().toString();
    dto.type = message.getName() + ".v" + message.getVersion();
    dto.data = message.getPayload();
    dto.specversion = "1.0.2";
    dto.category = message.getCategory();
    dto.time = message.getOccurredAt().toString();
    dto.datacontenttype = "application/json";
    dto.source = this.contextName;

    GsonBuilder builder = new GsonBuilder();
    Gson gson = builder.setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create();
    String jsonString = gson.toJson(dto);
    Map<String, String> header = new HashMap<>();
    header.put(this.contentTypeKey, NAME);
    return new Envelope(header, jsonString.getBytes());
  }
}
