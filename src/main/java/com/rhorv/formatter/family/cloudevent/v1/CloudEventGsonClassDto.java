package events.formatter.family.cloudevent.v1;

import java.util.HashMap;
import java.util.Map;

public class CloudEventGsonClassDto {

  public String specversion;
  public String type;
  public String source;
  public String id;
  public String time;
  public String category;
  public String datacontenttype;
  public Map<String, String> data = new HashMap<String, String>();
}
