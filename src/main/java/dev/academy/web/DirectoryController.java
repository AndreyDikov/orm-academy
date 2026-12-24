package dev.academy.web;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.service.DirectoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DirectoryController {
    private final DirectoryService service;

    @GetMapping("/users")
    public List<PersonView> users() {
        return service.users();
    }

    @GetMapping("/users/{id}")
    public PersonView user(@PathVariable Long id) {
        return service.user(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonView createUser(@Valid @RequestBody Person data) {
        return service.saveUser(null, data);
    }

    @PutMapping("/users/{id}")
    public PersonView saveUser(@PathVariable Long id, @Valid @RequestBody Person data) {
        return service.saveUser(id, data);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
    }

    @GetMapping("/users/{id}/profile")
    public ProfileView profile(@PathVariable Long id) {
        return service.profile(id);
    }

    @PutMapping("/users/{id}/profile")
    public ProfileView saveProfile(@PathVariable Long id, @Valid @RequestBody Details data) {
        return service.saveProfile(id, data);
    }

    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable Long id) {
        service.deleteProfile(id);
    }

    @GetMapping("/categories")
    public List<Label> categories() {
        return service.categories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Label createCategory(@Valid @RequestBody Name data) {
        return service.saveCategory(null, data);
    }

    @PutMapping("/categories/{id}")
    public Label saveCategory(@PathVariable Long id, @Valid @RequestBody Name data) {
        return service.saveCategory(id, data);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        service.deleteCategory(id);
    }

    @GetMapping("/tags")
    public List<Label> tags() {
        return service.tags();
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public Label createTag(@Valid @RequestBody Name data) {
        return service.saveTag(null, data);
    }

    @PutMapping("/tags/{id}")
    public Label saveTag(@PathVariable Long id, @Valid @RequestBody Name data) {
        return service.saveTag(id, data);
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable Long id) {
        service.deleteTag(id);
    }
}
