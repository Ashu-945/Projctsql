package com.sqli.lab;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class AuthController {

    private static final Pattern STRICT_EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\.[A-Za-z]{2,}$");

    private final DataSource dataSource;

    public AuthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostMapping("/vuln/login")
    public ResponseEntity<Map<String, Object>> vulnerableLogin(@RequestBody LoginRequest request) {
        String sql = "SELECT username, role FROM users WHERE username='" + request.username() + "' AND password='"
                + request.password() + "'";

        try (Connection con = dataSource.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return ResponseEntity.ok(success("VULNERABLE username login success", rs.getString("username"),
                        rs.getString("role"), null, sql));
            }
            return ResponseEntity.status(401).body(error("Invalid credentials", sql));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("SQL error: " + e.getMessage(), sql));
        }
    }

    @PostMapping("/safe/login")
    public ResponseEntity<Map<String, Object>> safeLogin(@RequestBody LoginRequest request) {
        String sql = "SELECT username, role FROM users WHERE username = ? AND password = ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.username());
            ps.setString(2, request.password());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ResponseEntity.ok(success("SAFE username login success", rs.getString("username"),
                            rs.getString("role"), null, sql));
                }
            }

            return ResponseEntity.status(401).body(error("Invalid credentials", sql));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("SQL error: " + e.getMessage(), sql));
        }
    }

    @PostMapping("/vuln/email/login")
    public ResponseEntity<Map<String, Object>> vulnerableEmailLogin(@RequestBody EmailLoginRequest request) {
        String sql = "SELECT username, role, email FROM users WHERE email='" + request.email() + "' AND password='"
                + request.password() + "'";

        try (Connection con = dataSource.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return ResponseEntity.ok(success("VULNERABLE email login success", rs.getString("username"),
                        rs.getString("role"), rs.getString("email"), sql));
            }
            return ResponseEntity.status(401).body(error("Invalid credentials", sql));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("SQL error: " + e.getMessage(), sql));
        }
    }

    @PostMapping("/vuln/email/login-weak-validation")
    public ResponseEntity<Map<String, Object>> vulnerableEmailLoginWithWeakValidation(
            @RequestBody EmailLoginRequest request) {
        System.out.println("DEBUG: Received weak-validation email login request. Email: [" + request.email() + "]");

        if (!looksLikeEmail(request.email())) {
            return ResponseEntity.badRequest()
                    .body(error("Rejected by weak email check. Payload must contain '@' and '.' to pass. Received: "
                            + request.email(), "n/a"));
        }

        String sql = "SELECT username, role, email FROM users WHERE email='" + request.email() + "' AND password='"
                + request.password() + "'";
        try (Connection con = dataSource.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return ResponseEntity.ok(success("WEAK-VALIDATED but still vulnerable email login success",
                        rs.getString("username"), rs.getString("role"), rs.getString("email"), sql));
            }
            return ResponseEntity.status(401).body(error("Invalid credentials", sql));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("SQL error: " + e.getMessage(), sql));
        }
    }

    @PostMapping("/safe/email/login")
    public ResponseEntity<Map<String, Object>> safeEmailLogin(@RequestBody EmailLoginRequest request) {
        if (!STRICT_EMAIL.matcher(request.email()).matches()) {
            return ResponseEntity.badRequest()
                    .body(error("Invalid email format (strict server-side validation)", "n/a"));
        }

        String sql = "SELECT username, role, email FROM users WHERE email = ? AND password = ?";

        try (Connection con = dataSource.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, request.email());
            ps.setString(2, request.password());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ResponseEntity.ok(success("SAFE email login success", rs.getString("username"),
                            rs.getString("role"), rs.getString("email"), sql));
                }
            }

            return ResponseEntity.status(401).body(error("Invalid credentials", sql));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("SQL error: " + e.getMessage(), sql));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> listUsers() throws Exception {
        String sql = "SELECT id, username, email, role FROM users ORDER BY id";
        try (Connection con = dataSource.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {

            StringBuilder users = new StringBuilder();
            while (rs.next()) {
                users.append(rs.getInt("id"))
                        .append(":")
                        .append(rs.getString("username"))
                        .append(" <")
                        .append(rs.getString("email"))
                        .append("> (")
                        .append(rs.getString("role"))
                        .append(")\\n");
            }

            Map<String, Object> out = new HashMap<>();
            out.put("users", users.toString());
            return ResponseEntity.ok(out);
        }
    }

    private boolean looksLikeEmail(String email) {
        return email != null && email.contains("@") && email.contains(".") && email.length() <= 180;
    }

    private Map<String, Object> success(String message, String username, String role, String email, String sql) {
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("message", message);
        out.put("username", username);
        out.put("role", role);
        out.put("email", email);
        out.put("executedSql", sql);
        return out;
    }

    private Map<String, Object> error(String message, String sql) {
        Map<String, Object> out = new HashMap<>();
        out.put("success", false);
        out.put("message", message);
        out.put("executedSql", sql);
        return out;
    }

    public record LoginRequest(String username, String password) {
    }

    public record EmailLoginRequest(String email, String password) {
    }
}
