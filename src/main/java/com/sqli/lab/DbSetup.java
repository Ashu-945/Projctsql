package com.sqli.lab;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;

@Component
public class DbSetup {

    private final DataSource dataSource;

    public DbSetup(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void initialize() throws Exception {
        try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS users");
            stmt.execute("CREATE TABLE users (id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50), email VARCHAR(120), password VARCHAR(100), role VARCHAR(20))");
            stmt.execute("INSERT INTO users(username, email, password, role) VALUES ('admin', 'admin@lab.local', 'admin123', 'ADMIN')");
            stmt.execute("INSERT INTO users(username, email, password, role) VALUES ('alice', 'alice@lab.local', 'alice123', 'USER')");
            stmt.execute("INSERT INTO users(username, email, password, role) VALUES ('bob', 'bob@lab.local', 'bob123', 'USER')");
        }
    }
}
