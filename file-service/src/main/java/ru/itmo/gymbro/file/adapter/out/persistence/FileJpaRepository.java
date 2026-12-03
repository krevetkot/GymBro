package ru.itmo.gymbro.file.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface FileJpaRepository extends JpaRepository<FileEntity, UUID> {}
