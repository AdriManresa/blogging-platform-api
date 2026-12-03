package com.manresa.blogging_platform_api.repository;

import com.manresa.blogging_platform_api.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByAuthorId(Long authorId, Pageable pageable);

    Page<Post> findByCategoryId(Long categoryId, Pageable pageable);

    List<Post> findByTitleContainingIgnoreCase(String title);

    // Para el público: trae solo los publicados y mantiene la paginación
    Page<Post> findByIsPublishedTrue(Pageable pageable);

    // Para tu panel privado: trae solo los borradores
    Page<Post> findByIsPublishedFalse(Pageable pageable);
}