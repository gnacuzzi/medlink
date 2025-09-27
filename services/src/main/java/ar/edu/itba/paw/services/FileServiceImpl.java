package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.FileDao;
import ar.edu.itba.paw.interfaces.FileService;
import ar.edu.itba.paw.model.File;
import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileServiceImpl implements FileService {

    private final FileDao fileDao;

    @Autowired
    public FileServiceImpl(final FileDao fileDao) {
        this.fileDao = fileDao;
    }

    @Transactional
    @Override
    public UUID createFolder() {
        return fileDao.createFolder();
    }

    @Transactional(readOnly = true)
    @Override
    public File findById(UUID id) {
        return fileDao.findById(id);
    }

    @Transactional
    @Override
    public File create(UUID folderId, File file) {
        if (folderId == null) {
            throw new InvalidParameterException("Folder id is required");
        }

        if (file.getFilename() == null || file.getFilename().isEmpty()) {
            throw new InvalidParameterException("Filename is required");
        }

        if (file.getFile() == null) {
            throw new InvalidParameterException("File is required");
        }

        file.setFolderId(folderId);
        return fileDao.create(file);
    }

    @Transactional
    @Override
    public List<File> create(UUID folderId, List<File> files) {
        return files.stream().map(file -> create(folderId, file)).collect(Collectors.toList());
    }

    @Transactional
    @Override
    public void delete(UUID id) {
        fileDao.delete(id);
    }
}
