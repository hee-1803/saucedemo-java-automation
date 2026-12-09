package utils;

import com.google.gson.Gson;

import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

public class JsonDataReader {

    public static Object[][] getLoginData(String filePath) {
        try (FileReader reader = new FileReader(filePath)) {
            Gson gson = new Gson();
            Map<?, ?>[] dataList = gson.fromJson(reader, Map[].class);

            Object[][] data = new Object[dataList.length][3];
            for (int i = 0; i < dataList.length; i++) {
                data[i][0] = dataList[i].get("username");
                data[i][1] = dataList[i].get("password");
                data[i][2] = dataList[i].get("expectedError");
            }
            return data;
        } catch (IOException e) {
            throw new RuntimeException("Cannot read JSON file: " + filePath, e);
        }
    }
}