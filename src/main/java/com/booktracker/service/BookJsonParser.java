package com.booktracker.service;

import com.booktracker.model.BookDTO;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class BookJsonParser {

    public static List<BookDTO> parseBooks(String jsonResponse) {
    	System.out.println("data: "+jsonResponse+" ~~~~ end of data");
        List<BookDTO> bookList = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.isEmpty()) {
            return bookList;
        }

        JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
        JsonArray documents = root.getAsJsonArray("documents");
        if (documents == null) {
            return bookList;
        }

        for (JsonElement element : documents) {
            JsonObject obj = element.getAsJsonObject();
            BookDTO dto = new BookDTO();

            String rawIsbn = obj.has("isbn") ? obj.get("isbn").getAsString().trim() : "";
            if (rawIsbn.contains(" ")) {
                String[] parts = rawIsbn.split("\\s+");
                rawIsbn = parts[parts.length - 1];
            }
            if (rawIsbn.isEmpty()) {
                rawIsbn = "NOISBN_" + Math.abs(obj.get("title").getAsString().hashCode());
            }

            dto.setIsbn(rawIsbn);
            dto.setTitle(obj.has("title") ? obj.get("title").getAsString() : "제목 없음");
            dto.setPublisher(obj.has("publisher") ? obj.get("publisher").getAsString() : "-");
            dto.setPrice(obj.has("price") ? obj.get("price").getAsInt() : 0);
            dto.setSalePrice(obj.has("sale_price") ? obj.get("sale_price").getAsInt() : 0);
            dto.setThumbnail(obj.has("thumbnail") ? obj.get("thumbnail").getAsString() : "");
            dto.setContents(obj.has("contents") ? obj.get("contents").getAsString() : "");

            if (obj.has("authors") && obj.get("authors").isJsonArray()) {
                JsonArray authorsArr = obj.getAsJsonArray("authors");
                List<String> authorNames = new ArrayList<>();
                for (JsonElement a : authorsArr) {
                    authorNames.add(a.getAsString());
                }
                dto.setAuthors(String.join(", ", authorNames));
            } else {
                dto.setAuthors("저자 미상");
            }

            bookList.add(dto);
        }
        return bookList;
    }
}
