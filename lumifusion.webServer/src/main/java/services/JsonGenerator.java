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

    public static String generateJson(List<Show> shows, List<Proposal> proposals, List<InboxMessage> inbox) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"shows\":").append(toJsonArray(shows)).append(",");
        json.append("\"proposals\":").append(toJsonArray(proposals)).append(",");
        json.append("\"inbox\":").append(toJsonArray(inbox));
        json.append("}");
        return json.toString();
    }

    private static <T> String toJsonArray(List<T> list) {
        if (list == null || list.isEmpty()) return "[]";
        return list.toString(); // Supondo que o .toString() dos objetos já esteja formatado como JSON
    }
}
