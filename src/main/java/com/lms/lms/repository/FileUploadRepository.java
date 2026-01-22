package com.lms.lms.repository;

import com.lms.lms.entity.FileUpload;
import com.lms.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileUploadRepository extends JpaRepository<FileUpload, Long> {
    List<FileUpload> findByUploadedBy(User user);
    List<FileUpload> findByCategoryAndRelatedEntityId(FileUpload.FileCategory category, Long relatedEntityId);
}