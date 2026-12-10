package com.cekdulu.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.cekdulu.domain.entity.RelasiKeluarga;
import com.cekdulu.domain.entity.StatusPendamping;
import com.cekdulu.domain.exception.EntityNotFoundException;
import com.cekdulu.domain.repository.IRelasiKeluargaRepository;

@Repository
public class JdbcRelasiKeluargaRepository implements IRelasiKeluargaRepository {
    private static final RowMapper<RelasiKeluarga> ROW_MAPPER = (resultSet, rowNumber) ->
            RelasiKeluarga.fromPersistence(
                    resultSet.getLong("id"),
                    resultSet.getString("username_pengguna"),
                    resultSet.getString("username_pendamping"),
                    StatusPendamping.valueOf(resultSet.getString("status")),
                    resultSet.getTimestamp("dibuat_pada").toInstant());

    private final JdbcTemplate jdbcTemplate;

    public JdbcRelasiKeluargaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RelasiKeluarga save(RelasiKeluarga relasi) {
        if (relasi.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO relasi_keluarga "
                                + "(username_pengguna, username_pendamping, status, dibuat_pada) "
                                + "VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setString(1, relasi.getUsernamePengguna());
                statement.setString(2, relasi.getUsernamePendamping());
                statement.setString(3, relasi.getStatus().name());
                statement.setTimestamp(4, Timestamp.from(relasi.getDibuatPada()));
                return statement;
            }, keyHolder);
            Number generatedId = keyHolder.getKey();
            if (generatedId == null) {
                throw new IllegalStateException("Database tidak mengembalikan ID relasi");
            }
            return RelasiKeluarga.fromPersistence(
                    generatedId.longValue(),
                    relasi.getUsernamePengguna(),
                    relasi.getUsernamePendamping(),
                    relasi.getStatus(),
                    relasi.getDibuatPada());
        }

        int updated = jdbcTemplate.update(
                "UPDATE relasi_keluarga SET username_pengguna = ?, username_pendamping = ?, "
                        + "status = ?, dibuat_pada = ? WHERE id = ?",
                relasi.getUsernamePengguna(),
                relasi.getUsernamePendamping(),
                relasi.getStatus().name(),
                Timestamp.from(relasi.getDibuatPada()),
                relasi.getId());
        if (updated == 0) {
            throw new EntityNotFoundException("Relasi pendamping tidak ditemukan");
        }
        return relasi;
    }

    @Override
    public Optional<RelasiKeluarga> findById(Long id) {
        return queryOne("SELECT * FROM relasi_keluarga WHERE id = ?", id);
    }

    @Override
    public List<RelasiKeluarga> findAll() {
        return jdbcTemplate.query(
                "SELECT * FROM relasi_keluarga ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER);
    }

    @Override
    public void deleteById(Long id) {
        if (jdbcTemplate.update("DELETE FROM relasi_keluarga WHERE id = ?", id) == 0) {
            throw new EntityNotFoundException("Relasi pendamping tidak ditemukan");
        }
    }

    @Override
    public List<RelasiKeluarga> findByPengguna(String username) {
        return jdbcTemplate.query(
                "SELECT * FROM relasi_keluarga WHERE username_pengguna = ? "
                        + "ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER,
                username);
    }

    @Override
    public List<RelasiKeluarga> findByPendampingAndStatus(
            String username, StatusPendamping status) {
        return jdbcTemplate.query(
                "SELECT * FROM relasi_keluarga WHERE username_pendamping = ? AND status = ? "
                        + "ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER,
                username,
                status.name());
    }

    @Override
    public List<RelasiKeluarga> findAktifByPengguna(String username) {
        return jdbcTemplate.query(
                "SELECT * FROM relasi_keluarga WHERE username_pengguna = ? AND status = ? "
                        + "ORDER BY dibuat_pada DESC, id DESC",
                ROW_MAPPER,
                username,
                StatusPendamping.AKTIF.name());
    }

    @Override
    public Optional<RelasiKeluarga> findByIdAndPendamping(Long id, String username) {
        return queryOne(
                "SELECT * FROM relasi_keluarga WHERE id = ? AND username_pendamping = ?",
                id,
                username);
    }

    @Override
    public Optional<RelasiKeluarga> findByPenggunaAndPendamping(
            String pengguna, String pendamping) {
        return queryOne(
                "SELECT * FROM relasi_keluarga "
                        + "WHERE username_pengguna = ? AND username_pendamping = ?",
                pengguna,
                pendamping);
    }

    private Optional<RelasiKeluarga> queryOne(String sql, Object... parameters) {
        return jdbcTemplate.query(sql, ROW_MAPPER, parameters).stream().findFirst();
    }
}
