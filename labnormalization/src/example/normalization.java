package example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

public class normalization {
    public static void main(String[] args) throws IOException {
        String blogSql = generateBlogDDLAndInserts();
        String airlineSql = generateAirlineDDLAndInserts();
        String airlineQueries = generateAirlineQueries();

        // Print to console
        System.out.println("==== BLOG SCHEMA & INSERTS ====\n");
        System.out.println(blogSql);
        System.out.println("\n==== AIRLINE SCHEMA & INSERTS ====\n");
        System.out.println(airlineSql);
        System.out.println("\n==== AIRLINE QUERIES ====\n");
        System.out.println(airlineQueries);

        // Write to files in project root
        Files.writeString(Path.of("blogs_schema.sql"), blogSql);
        Files.writeString(Path.of("airline_schema.sql"), airlineSql + "\n\n-- QUERY SNIPPETS\n" + airlineQueries);

        System.out.println("\nSQL files written: blogs_schema.sql, airline_schema.sql");
        System.out.println("Ouvre-les dans IntelliJ ou un éditeur SQL, puis exécute-les dans ta base (Postgres/MySQL/SQLite).");
    }

    private static String generateBlogDDLAndInserts() {
        StringBuilder sb = new StringBuilder();

        sb.append("-- Normalized schema (3NF) for blog dataset\n");
        sb.append("-- Tables: authors, articles\n\n");

        sb.append("CREATE TABLE authors (\n")
                .append("  id SERIAL PRIMARY KEY,\n")
                .append("  name VARCHAR(255) NOT NULL UNIQUE\n")
                .append(");\n\n");

        sb.append("CREATE TABLE articles (\n")
                .append("  id SERIAL PRIMARY KEY,\n")
                .append("  author_id INTEGER NOT NULL REFERENCES authors(id),\n")
                .append("  title VARCHAR(500) NOT NULL,\n")
                .append("  word_count INTEGER NOT NULL,\n")
                .append("  views INTEGER NOT NULL\n")
                .append(");\n\n");

        sb.append("-- INSERT sample authors (deduplicated)\n");
        // Authors found in dataset: Maria Charlotte, Juan Perez, Gemma Alcocer
        sb.append("INSERT INTO authors (name) VALUES\n")
                .append("  ('Maria Charlotte'),\n")
                .append("  ('Juan Perez'),\n")
                .append("  ('Gemma Alcocer');\n\n");

        sb.append("-- INSERT sample articles (use author_id via subquery for portability)\n");
        sb.append("INSERT INTO articles (author_id, title, word_count, views) VALUES\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Maria Charlotte'), 'Best Paint Colors', 814, 14),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Juan Perez'), 'Small Space Decorating Tips', 1146, 221),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Maria Charlotte'), 'Hot Accessories', 986, 105),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Maria Charlotte'), 'Mixing Textures', 765, 22),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Juan Perez'), 'Kitchen Refresh', 1242, 307),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Maria Charlotte'), 'Homemade Art Hacks', 1002, 193),\n");
        sb.append("  ((SELECT id FROM authors WHERE name='Gemma Alcocer'), 'Refinishing Wood Floors', 1571, 7542);\n");

        return sb.toString();
    }

    private static String generateAirlineDDLAndInserts() {
        StringBuilder sb = new StringBuilder();

        sb.append("-- Normalized schema (3NF) for airline dataset\n");
        sb.append("-- Tables: customers, aircrafts, flights, bookings\n\n");

        sb.append("CREATE TABLE customers (\n")
                .append("  id SERIAL PRIMARY KEY,\n")
                .append("  name VARCHAR(255) NOT NULL UNIQUE,\n")
                .append("  status VARCHAR(50),\n")
                .append("  total_mileage BIGINT\n")
                .append(");\n\n");

        sb.append("CREATE TABLE aircrafts (\n")
                .append("  id SERIAL PRIMARY KEY,\n")
                .append("  name VARCHAR(255) NOT NULL UNIQUE,\n")
                .append("  total_seats INTEGER NOT NULL\n")
                .append(");\n\n");

        sb.append("CREATE TABLE flights (\n")
                .append("  flight_number VARCHAR(20) PRIMARY KEY,\n")
                .append("  aircraft_id INTEGER NOT NULL REFERENCES aircrafts(id),\n")
                .append("  mileage INTEGER NOT NULL\n")
                .append(");\n\n");

        sb.append("CREATE TABLE bookings (\n")
                .append("  id SERIAL PRIMARY KEY,\n")
                .append("  customer_id INTEGER NOT NULL REFERENCES customers(id),\n")
                .append("  flight_number VARCHAR(20) NOT NULL REFERENCES flights(flight_number)\n")
                .append("  -- additional booking attributes (date, seat, fare) can be added\n")
                .append(");\n\n");

        sb.append("-- Insert aircrafts (deduped by name)\n");
        // Aircrafts encountered: Boeing 747 (400), Airbus A330 (236), Boeing 777 (264)
        sb.append("INSERT INTO aircrafts (name, total_seats) VALUES\n")
                .append("  ('Boeing 747', 400),\n")
                .append("  ('Airbus A330', 236),\n")
                .append("  ('Boeing 777', 264);\n\n");

        sb.append("-- Insert flights (deduped by flight_number)\n");
        // From data:
        // DL143 -> Boeing 747, 135
        // DL122 -> Airbus A330, 4370
        // DL53  -> Boeing 777, 2078
        // DL222 -> Boeing 777, 1765
        // DL37  -> Boeing 747, 531
        sb.append("INSERT INTO flights (flight_number, aircraft_id, mileage) VALUES\n");
        sb.append("  ('DL143', (SELECT id FROM aircrafts WHERE name='Boeing 747'), 135),\n");
        sb.append("  ('DL122', (SELECT id FROM aircrafts WHERE name='Airbus A330'), 4370),\n");
        sb.append("  ('DL53',  (SELECT id FROM aircrafts WHERE name='Boeing 777'), 2078),\n");
        sb.append("  ('DL222', (SELECT id FROM aircrafts WHERE name='Boeing 777'), 1765),\n");
        sb.append("  ('DL37',  (SELECT id FROM aircrafts WHERE name='Boeing 747'), 531);\n\n");

        sb.append("-- Insert customers (deduped by name). total_mileage from dataset entries.\n");
        // From dataset unique customers with suggested total_mileage & status:
        // Agustine Riviera - Silver - 115235
        // Alaina Sepulvida - None - 6008
        // Tom Jones - Gold - 205767
        // Sam Rio - None - 2653
        // Jessica James - Silver - 127656
        // Ana Janco - Silver - 136773
        // Jennifer Cortez - Gold - 300582
        // Christian Janco - Silver - 14642
        sb.append("INSERT INTO customers (name, status, total_mileage) VALUES\n");
        sb.append("  ('Agustine Riviera', 'Silver', 115235),\n");
        sb.append("  ('Alaina Sepulvida', NULL, 6008),\n");
        sb.append("  ('Tom Jones', 'Gold', 205767),\n");
        sb.append("  ('Sam Rio', NULL, 2653),\n");
        sb.append("  ('Jessica James', 'Silver', 127656),\n");
        sb.append("  ('Ana Janco', 'Silver', 136773),\n");
        sb.append("  ('Jennifer Cortez', 'Gold', 300582),\n");
        sb.append("  ('Christian Janco', 'Silver', 14642);\n\n");

        sb.append("-- Insert bookings: one row per given dataset row (deduped identical rows)\n");
        // We'll use a Set to dedupe identical dataset rows. We'll produce SQL via code below for clarity,
        // but here we include a static block matching the provided dataset.
        // Note: bookings use subqueries to get customer_id.
        Set<String> bookings = new LinkedHashSet<>();
        // Building entries manually to match the raw data lines (deduped)
        bookings.add("('Agustine Riviera','DL143')");
        bookings.add("('Agustine Riviera','DL122')");
        bookings.add("('Alaina Sepulvida','DL122')");
        bookings.add("('Tom Jones','DL122')");
        bookings.add("('Tom Jones','DL53')");
        bookings.add("('Sam Rio','DL143')");
        bookings.add("('Tom Jones','DL222')");
        bookings.add("('Jessica James','DL143')");
        bookings.add("('Ana Janco','DL222')");
        bookings.add("('Jennifer Cortez','DL222')");
        bookings.add("('Jessica James','DL122')");
        bookings.add("('Sam Rio','DL37')");
        bookings.add("('Christian Janco','DL222')");

        sb.append("INSERT INTO bookings (customer_id, flight_number) VALUES\n");
        int i = 0;
        for (String b : bookings) {
            String[] parts = b.replace("(", "").replace(")", "").replace("'", "").split(",");
            String customerName = parts[0].trim();
            String flightNumber = parts[1].trim();
            sb.append("  ((SELECT id FROM customers WHERE name='").append(escape(customerName)).append("'), '")
                    .append(escape(flightNumber)).append("')");
            i++;
            sb.append(i == bookings.size() ? ";\n" : ",\n");
        }

        return sb.toString();
    }

    private static String generateAirlineQueries() {
        StringBuilder sb = new StringBuilder();

        sb.append("-- Exercise 3: Queries on the airline database\n\n");

        sb.append("-- Total number of flights:\n");
        sb.append("SELECT COUNT(DISTINCT flight_number) AS total_flights FROM flights;\n\n");

        sb.append("-- Average flight distance:\n");
        sb.append("SELECT AVG(mileage) AS avg_mileage FROM flights;\n\n");

        sb.append("-- Average number of seats per aircraft:\n");
        sb.append("SELECT AVG(total_seats) AS avg_seats FROM aircrafts;\n\n");

        sb.append("-- Average miles flown by customers, grouped by status:\n");
        sb.append("SELECT status, AVG(total_mileage) AS avg_miles FROM customers GROUP BY status;\n\n");

        sb.append("-- Max miles flown by customers, grouped by status:\n");
        sb.append("SELECT status, MAX(total_mileage) AS max_miles FROM customers GROUP BY status;\n\n");

        sb.append("-- Number of aircrafts with 'Boeing' in their name:\n");
        sb.append("SELECT COUNT(*) FROM aircrafts WHERE name LIKE '%Boeing%';\n\n");

        sb.append("-- Flights with distance between 300 and 2000 miles:\n");
        sb.append("SELECT * FROM flights WHERE mileage BETWEEN 300 AND 2000;\n\n");

        sb.append("-- Average flight distance booked, grouped by customer status:\n");
        sb.append("SELECT c.status, AVG(f.mileage) AS avg_booked_mileage\n")
                .append("FROM bookings b\n")
                .append("JOIN customers c ON b.customer_id = c.id\n")
                .append("JOIN flights f ON b.flight_number = f.flight_number\n")
                .append("GROUP BY c.status;\n\n");

        sb.append("-- Most booked aircraft among Gold status members:\n");
        sb.append("SELECT a.name, COUNT(*) AS total_bookings\n")
                .append("FROM bookings b\n")
                .append("JOIN customers c ON b.customer_id = c.id\n")
                .append("JOIN flights f ON b.flight_number = f.flight_number\n")
                .append("JOIN aircrafts a ON f.aircraft_id = a.id\n")
                .append("WHERE c.status = 'Gold'\n")
                .append("GROUP BY a.name\n")
                .append("ORDER BY total_bookings DESC\n")
                .append("LIMIT 1;\n");

        return sb.toString();
    }

    private static String escape(String s) {
        return s.replace("'", "''");
    }
}

