package com.qaryati.qaryati.repository;

import com.qaryati.qaryati.entity.Source;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<Source, Long> {

    Page<Source> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
