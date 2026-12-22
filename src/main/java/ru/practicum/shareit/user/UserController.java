package ru.practicum.shareit.user;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService service;
    public UserController(UserService service) { this.service = service; }
    @PostMapping public UserDto create(@Valid @RequestBody UserDto dto) { return service.create(dto); }
    @PatchMapping("/{id}") public UserDto update(@PathVariable long id, @RequestBody UserDto dto) { return service.update(id, dto); }
    @GetMapping("/{id}") public UserDto get(@PathVariable long id) { return service.get(id); }
    @GetMapping public List<UserDto> getAll() { return service.getAll(); }
    @DeleteMapping("/{id}") public void delete(@PathVariable long id) { service.delete(id); }
}
