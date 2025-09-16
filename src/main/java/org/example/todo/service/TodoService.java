package org.example.todo.service;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @GetMapping
    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo create(Todo todo) {
        if (todo.getText() == null || todo.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }

        // 服务器生成自己的ID，忽略客户端发送的ID
        todo.setId(null);
        return todoRepository.save(todo);
    }

    public Todo findById(String id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));
    }

    public Todo update(String id, Todo updatedTodo) {
        if (updatedTodo.getText() == null || updatedTodo.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }

        return todoRepository.findById(id)
                .map(existingTodo -> {
                    // 忽略请求体中的ID，使用URL路径中的ID
                    existingTodo.setText(updatedTodo.getText());
                    existingTodo.setDone(updatedTodo.isDone());
                    return todoRepository.save(existingTodo);
                })
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));
    }

    public void delete(String id) {
        if (!todoRepository.existsById(id)) {
            throw new IllegalArgumentException("Todo not found with id: " + id);
        }
        todoRepository.deleteById(id);
    }
}
