package com.cmis.file.service;

import com.cmis.file.exceptions.BadRequestRestApiException;
import com.cmis.file.model.FileMetadata;
import com.cmis.file.model.IdDocumentDTO;
import com.cmis.file.model.vo.User;
import com.cmis.file.repository.FileMetadataRepository;
import com.cmis.file.repository.UserRepository;
import com.cmis.file.utils.ThrowError;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.tika.Tika;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@Transactional
public class StorageServiceImpl implements StorageService {

    @PersistenceContext
    private EntityManager entityManager;

    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/market-files/files/";

    private final FileMetadataRepository fileMetadataRepository;
    private final LocalStorageService localStorageService;
    private final ThrowError throwError;
    private final RabbitTemplate rabbitTemplate;
    private final UserRepository userRepository;

    public StorageServiceImpl(FileMetadataRepository fileMetadataRepository, LocalStorageService localStorageService, ThrowError throwError, RabbitTemplate rabbitTemplate, UserRepository userRepository) {
        this.fileMetadataRepository = fileMetadataRepository;
        this.localStorageService = localStorageService;
        this.throwError = throwError;
        this.rabbitTemplate = rabbitTemplate;
        this.userRepository = userRepository;
    }

    @Override
    public FileMetadata storeFile(Authentication loggedInUserDetails, MultipartFile file,
                                  String referenceId, String fileDescription) throws BadRequestRestApiException, IOException {
        User createdBy = validateUserUsername(loggedInUserDetails.getName());

        String detectedType = getDetectedType(file.getOriginalFilename(), file.getBytes());

        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setReferenceId(referenceId);
        fileMetadata.setOriginalFilename(file.getOriginalFilename());
        fileMetadata.setContentType(detectedType);
        fileMetadata.setDateCreated(LocalDateTime.now());
        fileMetadata.setFileSize(file.getSize());
        fileMetadata.setCreatedBy(createdBy);

//        IdDocumentDTO idDocumentDTO = extractIdData(file);

        String filename = Objects.requireNonNull(file.getOriginalFilename()).toLowerCase();

        String extension = FilenameUtils.getExtension(filename).trim().toLowerCase();

        FileMetadata savedFileMetadata = fileMetadataRepository.save(fileMetadata);

        String fileName = savedFileMetadata.getPublicId().toString();
        String formatedFilename = String.format("%s.%s", fileName, extension);


        savedFileMetadata.setGeneratedFilename(formatedFilename);
        fileMetadataRepository.save(fileMetadata);

        localStorageService.writeFile(file, formatedFilename);

        return savedFileMetadata;
    }

    @Override
    public Page<FileMetadata> getFiles(Authentication loggedInUserDetails, String referenceId,
                                       String searchParam, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<FileMetadata> cq = cb.createQuery(FileMetadata.class);
        Root<FileMetadata> root = cq.from(FileMetadata.class);

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);

        cq.distinct(true);

        final List<Predicate> andPredicates = new ArrayList<>();

        Predicate deletedPredicate = cb.equal(root.get("deleted"), Boolean.FALSE);
        andPredicates.add(deletedPredicate);

        if (referenceId != null) {
            Predicate newPredicate = cb.equal(root.get("referenceId"), referenceId);
            andPredicates.add(newPredicate);
        }

        if (searchParam != null && searchParam.trim().length() >= 3) {
            final List<Predicate> orPredicates = new ArrayList<>();
            orPredicates.add(cb.like(cb.upper(root.get("originalFilename")), "%" + searchParam.toUpperCase() + "%"));
            Predicate p = cb.or(orPredicates.toArray(new Predicate[orPredicates.size()]));
            andPredicates.add(p);
        }

        cq.where(andPredicates.toArray(new Predicate[andPredicates.size()])).orderBy(cb.desc(root.get("id")));

        TypedQuery<FileMetadata> query = entityManager.createQuery(cq).setMaxResults(pageable.getPageSize()).setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
        List<FileMetadata> queryResultList = query.getResultList();

        return new PageImpl<>(queryResultList, pageable, queryResultList.size());
    }

    @Override
    public ResponseEntity<Resource> readSingleFile(String filename, Authentication loggedInUserDetails) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR + filename);
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            byte[] fileBytes = Files.readAllBytes(filePath);
            Tika tika = new Tika();
            String mimeType = tika.detect(fileBytes, filename);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mimeType))
                    .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public Page<FileMetadata> getMyFiles(Authentication loggedInUserDetails, String referenceId, Pageable pageable) {
        return fileMetadataRepository.findByReferenceId(referenceId, pageable);
    }

    @Override
    public void deleteFile(UUID publicId, Authentication loggedInUser) {
        FileMetadata metadata = fileMetadataRepository.findByPublicId(publicId);
        metadata.setDeleted(Boolean.FALSE);
        fileMetadataRepository.save(metadata);
    }

    private String getDetectedType(String filename, byte[] fileBytes) {
        Tika tika = new Tika();
        String detectedType;

        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            detectedType = "image/jpeg";
        } else if (filename.endsWith(".png")) {
            detectedType = "image/png";
        } else if (filename.endsWith(".mp4")) {
            detectedType = "video/mp4";
        } else {
            detectedType = tika.detect(fileBytes);
        }
        return detectedType;
    }

    public User validateUserUsername(String username) {
        User user = userRepository.findByUserName(username).orElse(null);
        if (user == null) {
            throwError.throwException(String.format("User does not exit"));
        }
        return user;
    }


    public static IdDocumentDTO extractIdData(MultipartFile file) {
        try {
            String filename = file.getOriginalFilename().toLowerCase();

            File tempFile = File.createTempFile("ocr_input", ".png");

            if (filename.endsWith(".pdf")) {
                // --- PDF path ---
                try (PDDocument doc = PDDocument.load(file.getInputStream())) {
                    PDFRenderer renderer = new PDFRenderer(doc);
//                    BufferedImage image = renderer.renderImageWithDPI(0, 300);
                    BufferedImage image = ImageIO.read(file.getInputStream());
                    ImageIO.write(image, "png", tempFile);
                }
            } else {
                // --- Image path ---
                BufferedImage image = ImageIO.read(file.getInputStream());
                ImageIO.write(image, "png", tempFile);
            }

            //BufferedImage image = ImageIO.read(file.getInputStream());
            //File tempFile = File.createTempFile("ocr_input", ".png");
            //ImageIO.write(image, "png", tempFile);

            // Run Tesseract OCR
            ProcessBuilder pb = new ProcessBuilder("tesseract",
                    tempFile.getAbsolutePath(), "stdout", "-l", "eng");
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            String ocrText = normalizeText(output.toString());
            if (ocrText.contains("1808036")){
                log.info("--------1808036 : {}", "1808036");
            }

            if (ocrText.contains("30474150")){
                log.info("--------30474150 : {}", "30474150");
            }
            log.info("--------ocrText : {}", ocrText);

            // Build DTO
            IdDocumentDTO dto = new IdDocumentDTO();
            dto.setName(extractField(ocrText, "FULL NAMES"));
            dto.setIdNumber(extractField(ocrText, "ONOMPER"));

            return dto;

        } catch (IOException e) {
            throw new RuntimeException("Error processing file", e);
        }
    }

    private static String normalizeText(String text) {
        return text.toUpperCase()
                .replace("BEX", "SEX")
                .replace("HALE", "MALE")
                .replace("MURANG\" A", "MURANG'A")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String extractField(String text, String label) {
        Pattern pattern = Pattern.compile(label + "\\s*:?\\s*([A-Z0-9'\\-.,/ ]+)", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replace("\n", " ").trim();
        }
        return null;
    }

//    public static boolean isTrainingCertificate(MultipartFile file) {
//        log.info("--------- Starting PDF check ---------");
//
//        if (file.isEmpty()) {
//            log.warn("Uploaded file is empty");
//            return false;
//        }
//
//        try (PDDocument doc = PDDocument.load(file.getInputStream())) {
//            PDFTextStripper stripper = new PDFTextStripper();
//            String text = stripper.getText(doc);
//
//            // Log the extracted text (be careful with very large PDFs)
//            log.info("----Extracted PDF text:\n{}", text);
//
//            // Now check for certificate keywords
//            return text.contains("Training Certificate") || text.contains("Certified Completion");
//        } catch (Exception e) {
//            log.error("Error reading PDF", e);
//            return false;
//        }
//    }


}
