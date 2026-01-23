//package startup.backend.service;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import net.coobird.thumbnailator.Thumbnails;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//import startup.backend.dto.FileDto;
//import startup.backend.dto.FileDownloadResponse;
//import startup.backend.entity.FileRecord;
//import startup.backend.entity.User;
//import startup.backend.repository.FileRepository;
//import startup.backend.repository.FileShareRepository;
//import startup.backend.repository.UserRepository;
//import startup.backend.util.CustomMultipartFile;
//
//import javax.imageio.ImageIO;
//import java.awt.image.BufferedImage;
//import java.io.*;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.time.LocalDateTime;
//
//@Service
//@RequiredArgsConstructor
//public class FileService {
//
//    private final FileRepository fileRepository;
//    private final UserRepository userRepository;
//    private final FileShareRepository fileShareRepository;
//
//    public void uploadByUsername(String fileName, String type, Long size, MultipartFile file,
//                                 String sharedByUsername, String receiverUsername) throws IOException {
//        User sharedBy = userRepository.findByUsername(sharedByUsername)
//                .orElseThrow(() -> new RuntimeException("Sender not found"));
//        User receiver = userRepository.findByUsername(receiverUsername)
//                .orElseThrow(() -> new RuntimeException("Receiver not found"));
//
//        String mimeType = file.getContentType();
//        String extension = getFileExtension(fileName);
//
//        if (extension.equalsIgnoreCase("mkv") ||
//                extension.equalsIgnoreCase("avi") ||
//                extension.equalsIgnoreCase("mov")) {
//            file = compressVideo(file);
//            extension = "mp4";
//        } else if (mimeType != null && mimeType.startsWith("image/")) {
//            file = compressImage(file);
//        } else if (mimeType != null && mimeType.startsWith("video/")) {
//            file = compressVideo(file);
//        } else if (mimeType != null && mimeType.startsWith("audio/")) {
//            file = compressAudio(file);
//        } else if (mimeType != null && (
//                mimeType.equals("application/pdf") ||
//                        mimeType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
//                        mimeType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
//        )) {
//            // skip compression
//        } else {
//            throw new RuntimeException("Unsupported file type for compression: " + mimeType);
//        }
//
//        FileRecord record = FileRecord.builder()
//                .name(fileName)
//                .type(extension)
//                .size(file.getSize())
//                .fileData(file.getBytes())
//                .sharedBy(sharedBy)
//                .receiver(receiver)
//                .uploadedAt(LocalDateTime.now())
//                .build();
//
//        fileRepository.save(record);
//    }
//
//    private MultipartFile compressImage(MultipartFile file) throws IOException {
//        BufferedImage originalImage = ImageIO.read(file.getInputStream());
//        int targetWidth = 800;
//        int targetHeight = 600;
//        ByteArrayOutputStream compressedOutput = new ByteArrayOutputStream();
//        String fileExtension = getFileExtension(file.getOriginalFilename());
//
//        if ("png".equalsIgnoreCase(fileExtension)) {
//            Thumbnails.of(originalImage)
//                    .size(targetWidth, targetHeight)
//                    .outputFormat("png")
//                    .outputQuality(0.75)
//                    .toOutputStream(compressedOutput);
//        } else {
//            Thumbnails.of(originalImage)
//                    .size(targetWidth, targetHeight)
//                    .outputFormat("jpg")
//                    .outputQuality(0.75)
//                    .toOutputStream(compressedOutput);
//        }
//
//        byte[] compressedImage = compressedOutput.toByteArray();
//        return new CustomMultipartFile(file.getOriginalFilename(), compressedImage, "image/" + fileExtension);
//    }
//
//    private String getFileExtension(String fileName) {
//        if (fileName == null || fileName.trim().isEmpty()) return "bin";
//        int dotIndex = fileName.lastIndexOf('.');
//        return (dotIndex > 0 && dotIndex < fileName.length() - 1)
//                ? fileName.substring(dotIndex + 1).toLowerCase()
//                : "bin";
//    }
//
//    private MultipartFile compressAudio(MultipartFile file) throws IOException {
//        File inputTempFile = File.createTempFile("audio-", ".tmp");
//        file.transferTo(inputTempFile);
//
//        File compressedFile = new File(inputTempFile.getParent(), "compressed-" + file.getOriginalFilename() + ".mp3");
//
//        ProcessBuilder processBuilder = new ProcessBuilder(
//                "ffmpeg",
//                "-i", inputTempFile.getAbsolutePath(),
//                "-vn",
//                "-acodec", "libmp3lame",
//                "-ab", "96k",
//                "-ac", "1",
//                compressedFile.getAbsolutePath()
//        );
//
//        processBuilder.redirectError(ProcessBuilder.Redirect.INHERIT);
//        processBuilder.redirectOutput(ProcessBuilder.Redirect.INHERIT);
//
//        try {
//            Process process = processBuilder.start();
//            int exitCode = process.waitFor();
//            if (exitCode != 0 || !compressedFile.exists()) {
//                throw new IOException("FFmpeg failed with exit code " + exitCode);
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//            throw new IOException("Audio compression interrupted", e);
//        }
//
//        byte[] compressedData = Files.readAllBytes(compressedFile.toPath());
//        inputTempFile.delete();
//        compressedFile.deleteOnExit();
//
//        return new CustomMultipartFile("compressed-" + file.getOriginalFilename(), compressedData, "audio/mp3");
//    }
//
//    private MultipartFile compressVideo(MultipartFile file) throws IOException {
//        File tempFile = File.createTempFile("video-", ".tmp");
//        file.transferTo(tempFile);
//
//        File compressedFile = new File(tempFile.getParent(), "compressed-" + file.getOriginalFilename() + ".mp4");
//
//        ProcessBuilder processBuilder = new ProcessBuilder(
//                "ffmpeg",
//                "-y",
//                "-i", tempFile.getAbsolutePath(),
//                "-vcodec", "libx264",
//                "-acodec", "aac",
//                "-crf", "28",
//                "-preset", "fast",
//                "-vf", "scale=-2:720",
//                compressedFile.getAbsolutePath()
//        );
//
//        processBuilder.redirectError(ProcessBuilder.Redirect.INHERIT);
//        processBuilder.redirectOutput(ProcessBuilder.Redirect.INHERIT);
//
//        try {
//            Process process = processBuilder.start();
//            int exitCode = process.waitFor();
//            if (exitCode != 0 || !compressedFile.exists()) {
//                throw new IOException("FFmpeg failed with exit code " + exitCode);
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//            throw new IOException("Video compression interrupted", e);
//        }
//
//        byte[] compressedData = Files.readAllBytes(compressedFile.toPath());
//        tempFile.delete();
//        compressedFile.deleteOnExit();
//
//        return new CustomMultipartFile("compressed-" + file.getOriginalFilename(), compressedData, "video/mp4");
//    }
//
//    public Page<FileDto> getReceivedFiles(Long userId, Pageable pageable) {
//        return fileRepository.fetchReceivedLight(userId, pageable);
//    }
//
//    public FileDownloadResponse downloadFileWithMetadata(Long fileId, Long userId) {
//        FileRecord file = fileRepository.findById(fileId)
//                .orElseThrow(() -> new RuntimeException("File not found: " + fileId));
//
//        if (!file.getReceiver().getId().equals(userId)) {
//            throw new RuntimeException("Unauthorized access for userId: " + userId);
//        }
//
//        byte[] content = file.getFileData();
//        if (content == null || content.length == 0) {
//            throw new RuntimeException("File content is missing or empty");
//        }
//
//        String extension = file.getType();
//        if (extension == null || extension.isBlank()) {
//            extension = "bin";
//        }
//
//        String mediaType = detectMimeType(content, extension);
//        return new FileDownloadResponse(file.getName(), content, mediaType);
//    }
//
//    public FileRecord getFileById(Long id) {
//        return fileRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("File not found with id: " + id));
//    }
//
//    public FileDownloadResponse streamFile(Long fileId) {
//        FileRecord file = fileRepository.findById(fileId)
//                .orElseThrow(() -> new RuntimeException("File not found with ID: " + fileId));
//
//        byte[] content = file.getFileData();
//        if (content == null || content.length == 0) {
//            throw new RuntimeException("File content is empty");
//        }
//
//        String extension = file.getType();
//        String mediaType = detectMimeType(content, extension);
//
//        return new FileDownloadResponse(file.getName(), content, mediaType);
//    }
//
//    private String detectMimeType(byte[] content, String extension) {
//        String mimeType = "application/octet-stream";
//        try {
//            Path tempFile = Files.createTempFile("temp-", "." + extension);
//            Files.write(tempFile, content);
//            mimeType = Files.probeContentType(tempFile);
//            if (mimeType == null || mimeType.isBlank()) {
//                mimeType = "application/octet-stream";
//            }
//            Files.deleteIfExists(tempFile);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return mimeType;
//    }
//
//    public FileDownloadResponse previewFileWithType(Long fileId, Long userId) {
//        FileRecord file = fileRepository.findById(fileId)
//                .orElseThrow(() -> new RuntimeException("File not found: ID = " + fileId));
//
//        if (!file.getReceiver().getId().equals(userId)) {
//            throw new RuntimeException("Unauthorized access for userId = " + userId);
//        }
//
//        byte[] content = file.getFileData();
//        if (content == null || content.length == 0) {
//            throw new RuntimeException("File content is empty for fileId = " + fileId);
//        }
//
//        String extension = file.getType();
//        String mediaType = detectMimeType(content, extension);
//
//        return new FileDownloadResponse(file.getName(), content, mediaType);
//    }
//
//    @Transactional
//    public void deleteFile(Long fileId, Long userId) {
//        fileShareRepository.deleteByFileId(fileId);
//        fileRepository.deleteById(fileId);
//    }
