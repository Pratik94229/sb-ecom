package com.ecommerce.project.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImpl implements FileService {
	
	public String uploadImage(String path, MultipartFile file) throws IOException {

		String originalFileName = file.getOriginalFilename();

		if (file.isEmpty()) {
			throw new IllegalArgumentException("Uploaded file is empty");
		}

		if (originalFileName == null || !originalFileName.contains(".")) {
			throw new IllegalArgumentException("Invalid file name or extension");
		}

		String randomId = UUID.randomUUID().toString();

		String extension = originalFileName.substring(originalFileName.lastIndexOf("."));

		String fileName = randomId.concat(extension);

		File folder = new File(path);

		if (!folder.exists()) {
			folder.mkdirs();
		}

		Path filePath = Paths.get(path).resolve(fileName);

		Files.copy(file.getInputStream(), filePath);

		return fileName;
	}

}
