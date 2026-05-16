import java.io.*;
import java.net.*;
import java.util.Scanner;
import com.google.gson.*;

public class WeatherRiskMap {
    // Replace with your OpenWeatherMap API key
    private static final String API_KEY = "6fa98703cfab34c1ef1e8c1bd6e0d187";

    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter city name: ");
            String city = sc.nextLine();

            // Fetch weather data from API
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" 
                                + URLEncoder.encode(city, "UTF-8") 
                                + "&appid=" + API_KEY + "&units=metric";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            // Parse JSON using Gson
            JsonObject jsonObject = JsonParser.parseString(response.toString()).getAsJsonObject();

            String cityName = jsonObject.get("name").getAsString();
            double temp = jsonObject.getAsJsonObject("main").get("temp").getAsDouble();
            double humidity = jsonObject.getAsJsonObject("main").get("humidity").getAsDouble();
            double wind = jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
            double lat = jsonObject.getAsJsonObject("coord").get("lat").getAsDouble();
            double lon = jsonObject.getAsJsonObject("coord").get("lon").getAsDouble();
            String condition = jsonObject.getAsJsonArray("weather")
                                         .get(0).getAsJsonObject()
                                         .get("description").getAsString();

            // ---------- Risk Prediction ----------
            String riskLevel;
            if (temp > 38 || humidity > 85 || wind > 15 || condition.contains("storm") || condition.contains("extreme")) {
                riskLevel = "High";
            } else if ((temp > 30 && temp <= 38) || (humidity > 65 && humidity <= 85) 
                       || (wind > 8 && wind <= 15) || condition.contains("rain") || condition.contains("snow")) {
                riskLevel = "Medium";
            } else {
                riskLevel = "Low";
            }

            // ---------- Risk Circle Color ----------
            String color;
            if (riskLevel.equals("High")) {
                color = "red";
            } else if (riskLevel.equals("Medium")) {
                color = "orange";
            } else {
                color = "green";
            }

            // ---------- Generate Map HTML ----------
            String htmlContent = "<!DOCTYPE html>\n"
                + "<html>\n"
                + "<head>\n"
                + "  <title>Weather Risk Map</title>\n"
                + "  <meta charset=\"utf-8\" />\n"
                + "  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
                + "  <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet/dist/leaflet.css\" />\n"
                + "  <script src=\"https://unpkg.com/leaflet/dist/leaflet.js\"></script>\n"
                + "</head>\n"
                + "<body>\n"
                + "  <div id=\"map\" style=\"height: 600px;\"></div>\n"
                + "  <script>\n"
                + "    var map = L.map('map').setView(["+lat+", "+lon+"], 10);\n"
                + "    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n"
                + "      maxZoom: 19\n"
                + "    }).addTo(map);\n"
                + "    L.circle(["+lat+", "+lon+"], {\n"
                + "      color: '"+color+"',\n"
                + "      fillColor: '"+color+"',\n"
                + "      fillOpacity: 0.5,\n"
                + "      radius: 5000\n"
                + "    }).addTo(map).bindPopup('"
                + "City: "+cityName+"<br>"
                + "Temperature: "+temp+" °C<br>"
                + "Humidity: "+humidity+" %<br>"
                + "Wind: "+wind+" m/s<br>"
                + "Condition: "+condition+"<br>"
                + "Risk Level: "+riskLevel+"');\n"
                + "  </script>\n"
                + "</body>\n"
                + "</html>";

            // Save map.html
            try (FileWriter fw = new FileWriter("map.html")) {
                fw.write(htmlContent);
            }

            System.out.println("✅ Map saved as map.html. Open it in a browser to see the result.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
