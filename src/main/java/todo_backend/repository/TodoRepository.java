package todo_backend.repository;

import todo_backend.model.Todo;
import todo_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Get all todos for a specific user
    List<Todo> findByUser(User user);

    // Search by keyword - only current user's todos
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND (" +
            "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Todo> searchByKeywordAndUser(@Param("keyword") String keyword,
                                      @Param("user") User user);

    // Filter by priority - only current user's todos
    List<Todo> findByPriorityAndUser(String priority, User user);

    // Get single todo by id - only if it belongs to current user
    Optional<Todo> findByIdAndUser(Long id, User user);
}