package ar.edu.itba.paw.persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.model.File;

//@Repository
public class FileJdbcDao implements FileDao {
    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert jdbcInsert;
    private final SimpleJdbcInsert folderInsert;

    private final RowMapper<File> ROW_MAPPER = (rs, rowNum) -> {
        File file = new File();
        file.setId(UUID.fromString(rs.getString("id")));
        file.setFolderId(UUID.fromString(rs.getString("folder_id")));
        file.setFilename(rs.getString("filename"));
        file.setFile(rs.getBytes("file"));
        return file;
    };

    //@Autowired
    public FileJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        jdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("folder_files")
                .usingColumns("id", "folder_id", "filename", "file");
        folderInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("folders")
                .usingColumns("id");
    }

    @Override
    public UUID createFolder() {
        UUID folderId = UUID.randomUUID();

        Map<String, Object> args = new HashMap<>();
        args.put("id", folderId);

        folderInsert.execute(args);

        return folderId;
    }

    @Override
    public File findById(UUID id) {
        return jdbcTemplate.queryForObject("SELECT * FROM folder_files WHERE id = ?", ROW_MAPPER, id);
    }

    @Override
    public File create(File file) {
        final Map<String, Object> args = new HashMap<>();
        args.put("folder_id", file.getFolderId());
        args.put("filename", file.getFilename());
        args.put("file", file.getFile());

        UUID id = UUID.randomUUID();
        args.put("id", id);

        jdbcInsert.execute(args);
        return file;
    }

    @Override
    public void delete(UUID id) {
        jdbcTemplate.update("DELETE FROM folder_files WHERE id = ?", id);
    }

    @Override
    public java.util.List<File> findByFolderId(UUID folderId) {
        return null;
    }

}
