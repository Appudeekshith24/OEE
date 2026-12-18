
package com.example;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class GradeCalculator {

    public static int calculateTotal(int m1, int m2, int m3) {
        return m1 + m2 + m3;
    }

    public static double calculateAverage(int m1, int m2, int m3) {
        return calculateTotal(m1, m2, m3) / 3.0;
    }

    public static boolean isPass(double average) {
        return average >= 40.0;
    }

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress("0.0.0.0", 8080), 0);

        server.createContext("/", GradeCalculator::handleRequest);

        server.setExecutor(null);
        server.start();

        System.out.println("Grade Calculator website started!");
        System.out.println("Listening on port 8080");
    }

    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")
                && !exchange.getRequestMethod().equalsIgnoreCase("POST")) {

            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String result = "";

        if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {

            try {
                String body = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                Map<String, String> params = new HashMap<>();

                for (String pair : body.split("&")) {
                    String[] parts = pair.split("=", 2);

                    if (parts.length == 2) {
                        params.put(
                                URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                                URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        );
                    }
                }

                int m1 = Integer.parseInt(params.get("m1"));
                int m2 = Integer.parseInt(params.get("m2"));
                int m3 = Integer.parseInt(params.get("m3"));

                if (m1 < 0 || m1 > 100 ||
                    m2 < 0 || m2 > 100 ||
                    m3 < 0 || m3 > 100) {
                    throw new IllegalArgumentException("Marks must be between 0 and 100.");
                }

                int total = calculateTotal(m1, m2, m3);
                double average = calculateAverage(m1, m2, m3);

                String status = isPass(average) ? "PASS" : "FAIL";

                result = "<div class='result'>"
                        + "<h2>Results</h2>"
                        + "<p>Total Marks: " + total + " / 300</p>"
                        + "<p>Average: " + String.format("%.2f", average) + "</p>"
                        + "<h2 class='" + status.toLowerCase() + "'>"
                        + "Result: " + status + "</h2>"
                        + "</div>";

            } catch (Exception e) {
                result = "<div class='result error'>"
                        + "<h2>Invalid Input</h2>"
                        + "<p>Please enter valid marks between 0 and 100.</p>"
                        + "</div>";
            }
        }

        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Student Grade Calculator</title>
                    <meta name="viewport" content="width=device-width, initial-scale=1">

                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background: #eef2f7;
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            min-height: 100vh;
                            margin: 0;
                        }

                        .container {
                            background: white;
                            padding: 35px;
                            border-radius: 15px;
                            width: 350px;
                            max-width: calc(100% - 50px);
                            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
                        }

                        h1 {
                            text-align: center;
                            color: #2563eb;
                        }

                        label {
                            display: block;
                            margin-top: 15px;
                            font-weight: bold;
                        }

                        input {
                            width: 100%;
                            box-sizing: border-box;
                            padding: 12px;
                            margin-top: 8px;
                            border: 1px solid #ccc;
                            border-radius: 6px;
                        }

                        button {
                            width: 100%;
                            margin-top: 25px;
                            padding: 13px;
                            background: #2563eb;
                            color: white;
                            border: none;
                            border-radius: 6px;
                            font-size: 16px;
                            cursor: pointer;
                        }

                        button:hover {
                            background: #1d4ed8;
                        }

                        .result {
                            margin-top: 25px;
                            padding: 15px;
                            background: #f1f5f9;
                            border-radius: 8px;
                        }

                        .pass {
                            color: green;
                        }

                        .fail, .error {
                            color: red;
                        }
                    </style>
                </head>

                <body>
                    <div class="container">

                        <h1>Grade Calculator</h1>

                        <form method="POST" action="/">

                            <label>Subject 1 Marks</label>
                            <input type="number" name="m1"
                                   min="0" max="100" required>

                            <label>Subject 2 Marks</label>
                            <input type="number" name="m2"
                                   min="0" max="100" required>

                            <label>Subject 3 Marks</label>
                            <input type="number" name="m3"
                                   min="0" max="100" required>

                            <button type="submit">
                                Calculate Grade
                            </button>

                        </form>

                        %s

                    </div>
                </body>
                </html>
                """.formatted(result);

        byte[] response = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");

        exchange.sendResponseHeaders(200, response.length);

        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
