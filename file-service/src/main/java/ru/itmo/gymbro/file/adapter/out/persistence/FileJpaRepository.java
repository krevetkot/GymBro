package ru.itmo.gymbro.file.adapter.out.persistence;

import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface FileJpaRepository extends JpaRepository<FileEntity, UUID> {
    List<FileEntity> findByOwnerId(long ownerId);
}
