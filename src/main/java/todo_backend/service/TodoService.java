package todo_backend.service;

import todo_backend.model.Todo;
import todo_backend.model.User;
import todo_backend.repository.TodoRepository;
import todo_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    // Gets the currently logged-in user from JWT token
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<Todo> getAllTodos() {
        return todoRepository.findByUser(getCurrentUser());
    }

    // Search todos by keyword (only current user's todos)
    public List<Todo> searchTodos(String keyword) {
        return todoRepository.searchByKeywordAndUser(keyword, getCurrentUser());
    }

    // Filter todos by priority (only current user's todos)
    public List<Todo> filterByPriority(String priority) {
        return todoRepository.findByPriorityAndUser(priority, getCurrentUser());
    }

    public Todo getTodoById(Long id) {
        return todoRepository.findByIdAndUser(id, getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));
    }

    public Todo createTodo(Todo todo) {
        todo.setCompleted(false);
        todo.setUser(getCurrentUser()); // link todo to logged-in user
        return todoRepository.save(todo);
    }

    public Todo updateTodo(Long id, Todo todoDetails) {
        Todo todo = getTodoById(id); // already checks ownership
        todo.setTitle(todoDetails.getTitle());
        todo.setDescription(todoDetails.getDescription());
        todo.setPriority(todoDetails.getPriority());
        todo.setCompleted(todoDetails.getCompleted());
        todo.setDueDate(todoDetails.getDueDate());
        return todoRepository.save(todo);
    }

    public void deleteTodo(Long id) {
        Todo todo = getTodoById(id); // already checks ownership
        todoRepository.delete(todo);
    }

    public Todo toggleCompleted(Long id) {
        Todo todo = getTodoById(id); // already checks ownership
        todo.setCompleted(!todo.getCompleted());
        return todoRepository.save(todo);
    }
}