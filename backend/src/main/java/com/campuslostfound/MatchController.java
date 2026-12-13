
package com.campuslostfound;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    @GetMapping
    public List<Map<String, Object>> getMatches() throws Exception {

        List<Map<String, Object>> matches = new ArrayList<>();

        String query =
        "SELECT m.Match_id, m.Match_date, " +
        "m.Match_score, m.Match_status, " +
        "l.Lost_id, l.Item_name AS Lost_item_name, " +
        "l.Color AS Lost_color, l.Description AS Lost_description, " +
        "l.Lost_date, l.Status AS Lost_status, " +
        "f.Found_id, f.Item_name AS Found_item_name, " +
        "f.Color AS Found_color, " +
        "f.Description AS Found_description, " +
        "f.Found_date, f.Status AS Found_status " +
        "FROM item_match m " +
        "JOIN lost_item l ON m.Lost_id = l.Lost_id " +
        "JOIN found_item f ON m.Found_id = f.Found_id " +
        "WHERE LOWER(TRIM(m.Match_status)) IN ('potential', 'matched') " +
        "AND LOWER(TRIM(l.Status)) <> 'closed' " +
"AND LOWER(TRIM(f.Status)) <> 'closed' " +
        "ORDER BY m.Match_id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> match = new LinkedHashMap<>();

                match.put("matchId", rs.getInt("Match_id"));
                match.put("matchDate", rs.getObject("Match_date"));
                match.put("matchScore", rs.getBigDecimal("Match_score"));
                match.put("matchStatus", rs.getString("Match_status"));

                match.put("lostId", rs.getInt("Lost_id"));
                match.put("lostItemName", rs.getString("Lost_item_name"));
                match.put("lostColor", rs.getString("Lost_color"));
                match.put("lostDescription",
                        rs.getString("Lost_description"));
                match.put("lostDate", rs.getObject("Lost_date"));
                match.put("lostStatus", rs.getString("Lost_status"));

                match.put("foundId", rs.getInt("Found_id"));
                match.put("foundItemName", rs.getString("Found_item_name"));
                match.put("foundColor", rs.getString("Found_color"));
                match.put("foundDescription",
                        rs.getString("Found_description"));
                match.put("foundDate", rs.getObject("Found_date"));
                match.put("foundStatus", rs.getString("Found_status"));

                matches.add(match);
            }
        }

        return matches;
    }
}
