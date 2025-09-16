package org.example.todo;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc

public class TodoControllerTests {
    @Autowired
     private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    public void setup() {
        todoRepository.deleteAll();
    }

    @Test
    void should_response_empty_list_when_index_with_no_any_todos() throws Exception {
        MockHttpServletRequestBuilder request =get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        Todo todo = new Todo(null,"Buy milk",false);
        todoRepository.save(todo);

        MockHttpServletRequestBuilder createRequest =get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(createRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.[0].id").exists())
                .andExpect(jsonPath("$.[0].text").value("Buy milk"))
                .andExpect(jsonPath("$.[0].done").value(false));


    }

    @Test
    void should_response_201_when_create_a_todo() throws Exception {
        String requestBody = """
                {
                    "text": "Buy milk",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder createRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(createRequest)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));

    }

    @Test
    void should_reject_empty_text_when_create_a_todo() throws Exception {
        String requestBody = """
                {
                    "text": "",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder createRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(createRequest)
                .andExpect(status().isUnprocessableEntity());

    }

    @Test
    void should_reject_missing_required_text_field_when_create_a_todo() throws Exception {
        String requestBody = """
                {
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder createRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(createRequest)
                .andExpect(status().isUnprocessableEntity());

    }

    @Test
    void should_ignore_client_sent_id_when_create_a_todo() throws Exception {
        String requestBody = """
                {
                    "id": "client-sent",
                    "text": "Buy bread",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder createRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(createRequest)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(not("client-sent")))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(false));

    }

    @Test
    void should_update_both_field_when_update_a_todo_exists_with_id_123() throws Exception {
        Todo todo = new Todo("123", "Buy snacks", false);
        Todo savedTodo = todoRepository.save(todo);

        String requestBody = """
                {
                    "text": "Buy snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder updateRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/" + "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedTodo.getId()))
                .andExpect(jsonPath("$.text").value("Buy snacks"))
                .andExpect(jsonPath("$.done").value(true));

    }

    @Test
    void should_ignore_surplus_id_in_body_when_update_a_todo_exists_with_id_123() throws Exception {
        Todo todo1 = new Todo("123", "Buy snacks", false);
        Todo todo2 = new Todo("456", "Buy milk", false);
        todoRepository.save(todo1);
        todoRepository.save(todo2);
        String requestBody = """
                {
                    "id": "456",
                    "text": "Buy organic snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder updateRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/" + "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.text").value("Buy organic snacks"))
                .andExpect(jsonPath("$.done").value(true));

        MockHttpServletRequestBuilder getRequest = get("/todos/" + "456");
        mockMvc.perform(getRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("456"))
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));

    }

    @Test
    void should_reject_update_with_non_existing_id() throws Exception {
        String requestBody = """
                {
                    "text": "Buy snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder updateRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/" + "999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isUnprocessableEntity());

    }

    @Test
    void reject_incomplete_payload_when_put_a_todo_with_an_empty_JSON_object() throws Exception {
        String requestBody = """
                {
                }
                """;
        MockHttpServletRequestBuilder updateRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/" + "123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isUnprocessableEntity());

    }

    @Test
    void should_delete_todo_when_todo_exists() throws Exception {
        // Given a todo exists with id "123"
        Todo todo = new Todo("123", "Buy snacks", false);
        todoRepository.save(todo);

        // When a client DELETEs /todos/123
        MockHttpServletRequestBuilder deleteRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/todos/123");

        // Then respond 204 No Content
        mockMvc.perform(deleteRequest)
                .andExpect(status().isNoContent());

        // And the todo with id "123" is removed from storage
        MockHttpServletRequestBuilder getRequest = get("/todos/123");
        mockMvc.perform(getRequest)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_404_when_delete_non_existing_todo() throws Exception {
        // Given no todo exists with id "999"
        // (database is cleaned in @BeforeEach)

        // When a client DELETEs /todos/999
        MockHttpServletRequestBuilder deleteRequest = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/todos/999");

        // Then respond 404 Not Found
        mockMvc.perform(deleteRequest)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE")
                .header("Origin", "http://localhost:3000");

        mockMvc.perform(request)
                .andExpect(status().isOk());
//                .andExpect((result) -> result.getResponse().getHeader("Access-Control-Allow-Origin").equals("http://localhost:3000"))
//                .andExpect((result) -> result.getResponse().getHeader("Access-Control-Allow-Methods").contains("GET"))
//                .andExpect((result) -> result.getResponse().getHeader("Access-Control-Allow-Methods").contains("POST"))
//                .andExpect((result) -> result.getResponse().getHeader("Access-Control-Allow-Methods").contains("PUT"))
//                .andExpect((result) -> result.getResponse().getHeader("Access-Control-Allow-Methods").contains("DELETE"));
    }
}
