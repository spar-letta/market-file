package com.cmis.file.model;

import com.cmis.file.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@Entity
@Table(name = "file_metadata", schema = "storage")
public class FileMetadata extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "reference_id")
    @JsonView({BaseView.FilesView.class})
    private String referenceId;

    @Column(name = "original_file_name", nullable = false)
    @JsonView({BaseView.FilesView.class})
    private String originalFilename;

    @Column(name = "content_type")
    @JsonView({BaseView.FilesView.class})
    private String contentType;

    @Column(name = "file_size")
    @JsonView({BaseView.FilesView.class})
    private long fileSize;

    @Column(name = "generated_file_name", nullable = false)
    @JsonView({BaseView.FilesView.class})
    private String generatedFilename;
}
