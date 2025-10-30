package com.cmis.file.utils;

import com.cmis.file.model.FileMetadata;
import org.springframework.data.jpa.domain.Specification;

public class FileMetadataSpecification {
    public static Specification<FileMetadata> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("deleted"), false);
    }

    public static Specification<FileMetadata> hasReferenceId(String referenceId) {
        return (root, query, cb) -> {
            if (referenceId == null) return null;
            return cb.equal(root.get("referenceId"), referenceId);
        };
    }

    public static Specification<FileMetadata> hasDocumentName(String documentName) {
        return (root, query, cb) -> {
            if (documentName == null) return null;
            return cb.equal(root.get("documentName"), documentName);
        };
    }

    public static Specification<FileMetadata> hasSearchParam(String searchParam) {
        return (root, query, cb) -> {
            if (searchParam == null) return null;
            return cb.or(
                    cb.like(cb.upper(root.get("documentName")), "%" + searchParam.toUpperCase() + "%"),
                    cb.like(cb.upper(root.get("referenceId")), "%" + searchParam.toUpperCase() + "%")
            );
        };
    }

    public static Specification<FileMetadata> hasSocietyIdNumber(Integer societyIdNumber) {
        return (root, query, cb) -> {
            if (societyIdNumber == null) return null;
            return cb.equal(root.get("societyIdNumber"), societyIdNumber);
        };
    }

}
