
package com.campuslostfound;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @GetMapping("/stats")
    public Map<String, Long> getDashboardStats() throws Exception {

        Map<String, Long> stats = new LinkedHashMap<>();

       String query =
        "SELECT " +
        "(SELECT COUNT(*) FROM lost_item " +
        "WHERE LOWER(TRIM(Status)) = 'lost') AS lostCount, " +

        "(SELECT COUNT(*) FROM found_item " +
        "WHERE LOWER(TRIM(Status)) IN ('found', 'unclaimed', 'stored')) " +
        "AS foundCount, " +

        "(SELECT COUNT(*) FROM `claim` " +
        "WHERE LOWER(TRIM(Claim_status)) " +
        "IN ('pending', 'verified', 'approved') " +
        "AND Claim_id NOT IN (SELECT Claim_id FROM handover)) " +
        "AS claimCount, " +

        "(SELECT COUNT(*) " +
        "FROM item_match m " +
        "JOIN lost_item l ON m.Lost_id = l.Lost_id " +
        "JOIN found_item f ON m.Found_id = f.Found_id " +
        "AND LOWER(TRIM(m.Match_status)) IN ('potential', 'matched') " +
"AND LOWER(TRIM(l.Status)) <> 'closed' " +
"AND LOWER(TRIM(f.Status)) <> 'closed') AS matchCount";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                stats.put("lostCount",
                        resultSet.getLong("lostCount"));

                stats.put("foundCount",
                        resultSet.getLong("foundCount"));

                stats.put("claimCount",
                        resultSet.getLong("claimCount"));

                stats.put("matchCount",
                        resultSet.getLong("matchCount"));
            }
        }

        return stats;
    }
}
