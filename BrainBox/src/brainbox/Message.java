package brainbox;

import java.util.HashMap;
import java.util.Map;

public class Message {
    private final String fromUser;
    private final String toUser;
    private final String body;
    private final long timestamp;

    public Message(String fromUser, String toUser, String body) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.body = body;
        this.timestamp = System.currentTimeMillis();
    }

    public String getFromUser() { return fromUser; }
    public String getToUser() { return toUser; }
    public String getBody() { return body; }
    public long getTimestamp() { return timestamp; }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("from", fromUser);
        m.put("to", toUser);
        m.put("body", body);
        m.put("ts", timestamp);
        return m;
    }

    public static Message fromMap(Map<?, ?> map) {
        Object of = map.get("from");
        Object ot = map.get("to");
        Object ob = map.get("body");
        String from = of instanceof String ? (String) of : "";
        String to = ot instanceof String ? (String) ot : "";
        String body = ob instanceof String ? (String) ob : "";
        Message msg = new Message(from, to, body);
        return msg;
    }
}
