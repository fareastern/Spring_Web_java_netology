package netology.postsapi.repository;

import netology.postsapi.exception.NotFoundException;
import netology.postsapi.model.Post;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {

    // Для потокобезопасности использую ConcurrentHashMap, AtomicLong
    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        // Создаем новый пост, когда ID = 0
        if (Objects.isNull(post.getId()) || post.getId() == 0) {
            long id = nextId.getAndIncrement();
            Post savedPost = new Post(id, post.getContent());
            posts.put(id, savedPost);
            return savedPost;
        }

        // Если ID != 0
        Post updated = posts.computeIfPresent(post.getId(), (id, existing) -> post);
        if (updated == null) {
            throw new NotFoundException("Post with id " + post.getId() + " not found");
        }
        return updated;
    }

    public void removeById(long id) {
        if (posts.remove(id) == null) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
    }
}
