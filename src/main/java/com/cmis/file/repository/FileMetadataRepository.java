package com.cmis.file.repository;

import com.cmis.file.model.FileMetadata;
import jakarta.activation.DataContentHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long>, JpaSpecificationExecutor<FileMetadata> {
    FileMetadata findByPublicId(UUID publicId);

    Page<FileMetadata> findAll(Specification<FileMetadata> specification, Pageable pageable);

    Optional<FileMetadata> findByReferenceIdAndDeletedFalse(String referenceId);

    Page<FileMetadata> findByReferenceId(String referenceId, Pageable pageable);
}
