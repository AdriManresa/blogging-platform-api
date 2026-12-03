package com.manresa.blogging_platform_api.service;

import com.manresa.blogging_platform_api.dto.post.PostRequest;
import com.manresa.blogging_platform_api.dto.post.PostResponse;
import com.manresa.blogging_platform_api.entity.Category;
import com.manresa.blogging_platform_api.entity.Post;
import com.manresa.blogging_platform_api.entity.User;
import com.manresa.blogging_platform_api.repository.CategoryRepository;
import com.manresa.blogging_platform_api.repository.PostRepository;
import com.manresa.blogging_platform_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, CategoryRepository categoryRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public PostResponse createPost(PostRequest request) {

        // A. Preparamos la caja vacía
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setTags(request.getTags());

        // B. Buscamos la Categoría usando el ID del Request y la asignamos
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("La categoría no existe con ID: " + request.getCategoryId()));
        post.setCategory(category);

        // C. Buscamos al Autor leyendo el token de seguridad y lo asignamos
        String usernameLogueado = SecurityContextHolder.getContext().getAuthentication().getName();
        User author = userRepository.findByUsername(usernameLogueado)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con username: " + usernameLogueado));
        post.setAuthor(author);

        // D. Guardamos la publicación terminada en la base de datos
        Post savedPost = postRepository.save(post);

        // E. Armamos el paquete de respuesta usando el @Builder que creaste
        return PostResponse.builder()
                .id(savedPost.getId())
                .title(savedPost.getTitle())
                .content(savedPost.getContent())
                .categoryName(savedPost.getCategory().getName())
                .authorUsername(savedPost.getAuthor().getUsername())
                .tags(savedPost.getTags())
                .createdAt(savedPost.getCreatedAt())
                .updatedAt(savedPost.getUpdatedAt())
                .isPublished(request.isPublished())
                .build();
    }

    public Page<PostResponse> getAllPosts(int page, int size) {
        // 1. Fabricamos el objeto 'pageable' usando los números que llegan del controlador
        Pageable pageable = PageRequest.of(page, size);

        // 2. Ahora sí, le pasamos esa variable a tu nuevo método
        Page<Post> posts = postRepository.findByIsPublishedTrue(pageable);

        // 3. Convertimos la página de entidades a página de DTOs (cajas de salida)
        return posts.map(post -> PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .categoryName(post.getCategory().getName())
                .authorUsername(post.getAuthor().getUsername())
                .isPublished(post.isPublished()) // Asegurarnos de mapear este campo
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build());
    }

    public PostResponse getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post no encontrado "));
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .categoryName(post.getCategory().getName())
                .authorUsername(post.getAuthor().getUsername())
                .tags(post.getTags())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
    public PostResponse updatePost(PostRequest request, long id){
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post no encontrado "));
        //modificamos los datos
        post.setTitle(request.getTitle());
       post.setContent(request.getContent());
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("La categoría no existe con ID: " + request.getCategoryId()));
        post.setCategory(category);
        // Guardamos la publicación editada en la base de datos
        Post savedPost = postRepository.save(post);
        // E. Armamos el paquete de respuesta usando el @Builder
        return PostResponse.builder()
                .id(savedPost.getId())
                .title(savedPost.getTitle())
                .content(savedPost.getContent())
                .categoryName(category.getName())
                .tags(savedPost.getTags())
                .build();
    }

    public void deletePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post no encontrado"));

        postRepository.delete(post);
    }
    public List<PostResponse> searchPostsByTitle(String title) {
        List<Post> posts = postRepository.findByTitleContainingIgnoreCase(title);

        return posts.stream()
                .map(post -> PostResponse.builder()
                        .id(post.getId())
                        .title(post.getTitle())
                        .content(post.getContent())
                        .categoryName(post.getCategory().getName())
                        .authorUsername(post.getAuthor().getUsername())
                        .tags(post.getTags())
                        .createdAt(post.getCreatedAt())
                        .updatedAt(post.getUpdatedAt())
                        .build())
                .toList();
    }
    public Page<PostResponse> getDrafts(Pageable pageable) {
        // 1. Llamamos al repositorio pasándole el pageable para que devuelva una Page
        Page<Post> draftsPage = postRepository.findByIsPublishedFalse(pageable);

        // 2. Mapeamos directamente la Page utilizando .map() en lugar de .stream().toList()
        return draftsPage.map(post -> PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .categoryName(post.getCategory().getName())
                .authorUsername(post.getAuthor().getUsername())
                .isPublished(post.isPublished())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build());
    }
}
