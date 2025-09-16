package org.example.todo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/todos")
class TodoController {
    @Autowired
    private TodoRepository todoRepository;
    @GetMapping
    List<Todo> index() {
        return todoRepository.findAll();
    }
}
