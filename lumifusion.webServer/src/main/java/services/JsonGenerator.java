package services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonGenerator {

    public static String generateJson(List<Show> shows, List<Proposal> proposals, List<InboxMessage> inboxMessages) {
        Map<String, Object> data = new HashMap<>();
        data.put("shows", shows);
        data.put("proposals", proposals);
        data.put("inbox", inboxMessages);

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(data);
    }
}
