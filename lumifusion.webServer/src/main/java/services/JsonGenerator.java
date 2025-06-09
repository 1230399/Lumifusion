package services;

import com.google.gson.Gson;
import objects.InboxMessage;
import objects.Proposal;
import objects.Show;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JsonGenerator class responsible for converting application objects to JSON format.
 * This utility class provides methods to serialize shows, proposals, and inbox messages into JSON strings.
 */
public class JsonGenerator {

    /**
     * Generates a JSON string containing shows, proposals, and inbox messages.
     *
     * @param shows     List of Show objects to be included in the JSON
     * @param proposals List of Proposal objects to be included in the JSON
     * @param inbox     List of InboxMessage objects to be included in the JSON
     * @return A JSON string representation of all provided objects
     */
    public static String generateJson(List<Show> shows, List<Proposal> proposals, List<InboxMessage> inbox) {
        Map<String, Object> map = new HashMap<>();
        map.put("shows", shows);
        map.put("proposals", proposals);
        map.put("inbox", inbox);
        Gson gson = new Gson();
        return gson.toJson(map);
    }
}
