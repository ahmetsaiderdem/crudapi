package com.example.crudapi.domain;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<User> MAPPER = (rs, n) -> new User(
            rs.getLong("id"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public long insert(String firsName, String lastName, String email, String phone) throws DuplicateKeyException {
        String sql = "INSERT INTO users (first_name, last_name, email, phone) VALUES (?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, firsName);
            ps.setString(2, lastName);
            ps.setString(3, email);
            ps.setString(4, phone);

            return ps;
        }, kh);

        return kh.getKey().longValue();
    }

    public Optional<User> findById(long id) {
        List<User> list = jdbc.query("SELECT * FROM users WHERE id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public List<User> findall() {
        return jdbc.query("SELECT * FROM users ORDER BY id DESC", MAPPER);
    }

    public int update(long id, String firtName, String lastName, String email, String phone) {
        String sql = "UPDATE users SET first_name=?, last_name=?, email=?, phone=? WHERE id=?";
        return jdbc.update(sql, firtName, lastName, email, phone, id);
    }

    public int delete(long id) {
        return jdbc.update("DELETE FROM users WHERE id=?", id);
    }

    public List<User> findAllPaged(String q, int limit, int offset, String sort, String dir) {
        String base = "SELECT * FROM users";
        String where = "";
        boolean hasQ = q != null && !q.isBlank();
        if (hasQ) {
            where = "WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ?";
        }

        String sortCol = switch (sort == null ? "" : sort) {
            case "id" -> "id";
            case "first_name" -> "first_name";
            case "last_name" -> "last_name";
            case "email" -> "email";
            case "created_at" -> "created_at";
            case "updated_at" -> "updated_at";
            default -> "id";
        };

        String direction = "asc".equalsIgnoreCase(dir) ? "ASC" : "DESC";

        String sql = base + where + "ORDER BY" + sortCol + " " + direction + "LIMIT ? OFFSET ?";

        if (!hasQ) {
            return jdbc.query(sql, MAPPER, limit, offset);
        } else {
            String like = "%" + q.trim() + "%";
            return jdbc.query(sql, MAPPER, like, like, like, limit, offset);
        }

    }

    public long countAll(String q) {
        if (q == null) {
            return jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        }
        String like = "%" + q.trim() + "%";
        String sql = "SELECT COUNT(*) FROM users WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ?";
        return jdbc.queryForObject(sql, Long.class, like, like, like);
    }

    public int patchUpdate(long id, String firstName, String lastName, String email, String phone) {
        StringBuilder sql = new StringBuilder("UPDATE users SET ");
        java.util.List<Object> params = new java.util.ArrayList<>();

        if (firstName != null) {
            sql.append("first_name,");
            params.add(firstName);
        }
        if (lastName != null) {
            sql.append("last_name");
            params.add(lastName);
        }
        if (email != null) {
            sql.append("email");
            params.add(email);
        }
        if (phone != null) {
            sql.append("phone");
            params.add(phone);
        }

        if (params.isEmpty()) return 0;
        sql.setLength(sql.length() - 1);
        sql.append(" WHERE id=?");
        params.add(id);

        return jdbc.update(sql.toString(), params.toArray());
    }
}