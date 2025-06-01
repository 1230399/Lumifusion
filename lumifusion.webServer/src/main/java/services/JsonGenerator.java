package services;

import com.google.gson.Gson;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonGenerator {

    public static String generateJson(List<Show> shows, List<Proposal> proposals, List<InboxMessage> inbox) {
        Map<String, Object> map = new HashMap<>();
        map.put("shows", shows);
        map.put("proposals", proposals);
        map.put("inbox", inbox);
        Gson gson = new Gson();
        return gson.toJson(map);
    }
}
