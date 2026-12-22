package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.ConflictException;
import ru.practicum.shareit.exception.NotFoundException;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository repository;
    public UserServiceImpl(UserRepository repository) { this.repository = repository; }

    public UserDto create(UserDto dto) {
        if (repository.emailExists(dto.getEmail(), null)) throw new ConflictException("Email уже используется");
        return UserMapper.toDto(repository.save(UserMapper.toModel(dto)));
    }
    public UserDto update(long id, UserDto dto) {
        User user = require(id);
        if (dto.getEmail() != null) {
            if (repository.emailExists(dto.getEmail(), id)) throw new ConflictException("Email уже используется");
            user.setEmail(dto.getEmail());
        }
        if (dto.getName() != null) user.setName(dto.getName());
        return UserMapper.toDto(repository.save(user));
    }
    public UserDto get(long id) { return UserMapper.toDto(require(id)); }
    public List<UserDto> getAll() { return repository.findAll().stream().map(UserMapper::toDto).toList(); }
    public void delete(long id) { repository.deleteById(id); }
    private User require(long id) { return repository.findById(id).orElseThrow(() -> new NotFoundException("Пользователь не найден")); }
}
