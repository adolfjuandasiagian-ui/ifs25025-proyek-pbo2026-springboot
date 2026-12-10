package com.cekdulu.adapter.repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cekdulu.domain.entity.Role;
import com.cekdulu.domain.entity.User;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IUserRepository;

@Repository
public class JdbcUserRepository implements IUserRepository {
    private static final String COLUMNS =
            "id, username, name, password_hash, profile_photo_path, role";
    private static final RowMapper<User> USER_ROW_MAPPER = (resultSet, rowNumber) ->
            new User(
                    resultSet.getInt("id"),
                    resultSet.getString("username"),
                    resultSet.getString("name"),
                    resultSet.getString("password_hash"),
                    resultSet.getString("profile_photo_path"),
                    Role.valueOf(resultSet.getString("role")));

    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public User save(User user) {
        if (user.getId() == 0) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO users (username, name, password_hash, profile_photo_path, role) "
                                + "VALUES (?, ?, ?, ?, ?)",
                        new String[] {"id"});
                statement.setString(1, user.getUsername());
                statement.setString(2, user.getName());
                statement.setString(3, user.getPasswordHash());
                statement.setString(4, user.getProfilePhotoPath());
                statement.setString(5, user.getRole().name());
                return statement;
            }, keyHolder);
            Number generatedId = keyHolder.getKey();
            if (generatedId == null) {
                throw new IllegalStateException("Database tidak mengembalikan ID pengguna");
            }
            return new User(
                    generatedId.intValue(),
                    user.getUsername(),
                    user.getName(),
                    user.getPasswordHash(),
                    user.getProfilePhotoPath(),
                    user.getRole());
        }

        int updated = jdbcTemplate.update(
                "UPDATE users SET username = ?, name = ?, password_hash = ?, "
                        + "profile_photo_path = ?, role = ? WHERE id = ?",
                user.getUsername(),
                user.getName(),
                user.getPasswordHash(),
                user.getProfilePhotoPath(),
                user.getRole().name(),
                user.getId());
        if (updated == 0) {
            throw new EntityNotFoundException("Pengguna tidak ditemukan");
        }
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return queryOne("SELECT " + COLUMNS + " FROM users WHERE id = ?", id);
    }

    @Override
    public List<User> findAll() {
        return jdbcTemplate.query("SELECT " + COLUMNS + " FROM users ORDER BY id", USER_ROW_MAPPER);
    }

    @Override
    public void deleteById(Integer id) {
        if (jdbcTemplate.update("DELETE FROM users WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Pengguna tidak ditemukan");
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryOne("SELECT " + COLUMNS + " FROM users WHERE username = ?", username);
    }

    private Optional<User> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, USER_ROW_MAPPER, parameters).stream().findFirst();
    }
}
