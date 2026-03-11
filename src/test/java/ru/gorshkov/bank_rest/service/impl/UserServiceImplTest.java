package ru.gorshkov.bank_rest.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.gorshkov.bank_rest.dto.CreateUserDto;
import ru.gorshkov.bank_rest.dto.ResponseUserDto;
import ru.gorshkov.bank_rest.dto.UpdateUserDto;
import ru.gorshkov.bank_rest.entity.Card;
import ru.gorshkov.bank_rest.entity.User;
import ru.gorshkov.bank_rest.entity.enums.Roles;
import ru.gorshkov.bank_rest.exception.customExceptions.DuplicateLoginException;
import ru.gorshkov.bank_rest.exception.customExceptions.UserNotFoundException;
import ru.gorshkov.bank_rest.mapper.UserMapper;
import ru.gorshkov.bank_rest.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private CreateUserDto createUserDto;
    private UpdateUserDto updateUserDto;
    private ResponseUserDto responseUserDto;

    @BeforeEach
    void setUp() {
        testUser = new User(1L, "John", "Doe", "john.doe", "encodedPassword123",
                List.of(new Card()), List.of(Roles.USER));

        createUserDto = new CreateUserDto("John", "Doe", "john.doe", "rawPassword123");

        updateUserDto = new UpdateUserDto("Jane", "Smith", "jane.smith",
                "newRawPassword456", List.of(Roles.USER, Roles.ADMIN));

        responseUserDto = new ResponseUserDto("Jane", "Smith", List.of(new Card()),
                List.of(Roles.USER, Roles.ADMIN));
    }

    @Test
    void createUser_ShouldCreateUser_WhenLoginIsUnique() {
        when(userRepository.existsByLogin("john.doe")).thenReturn(false);
        when(userMapper.toUser(createUserDto)).thenReturn(testUser);
        when(passwordEncoder.encode("rawPassword123")).thenReturn("encodedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        userService.createUser(createUserDto);

        verify(userRepository).existsByLogin("john.doe");
        verify(userMapper).toUser(createUserDto);
        verify(passwordEncoder).encode("rawPassword123");
        verify(userRepository).save(testUser);
        assertEquals("encodedPassword123", testUser.getPassword());
    }

    @Test
    void createUser_ShouldThrowDuplicateLoginException_WhenLoginAlreadyExists() {
        when(userRepository.existsByLogin("john.doe")).thenReturn(true);

        assertThrows(DuplicateLoginException.class, () -> {
            userService.createUser(createUserDto);
        });

        verify(userRepository).existsByLogin("john.doe");
        verify(userMapper, never()).toUser(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_ShouldUpdateAllFields_WhenUserExistsAndLoginIsUnique() {
        Long userId = 1L;
        when(userRepository.findUserById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByLogin("jane.smith")).thenReturn(false);
        when(userMapper.toResponseUserDto(any(User.class))).thenReturn(responseUserDto);

        ResponseUserDto result = userService.updateUser(userId, updateUserDto);

        assertNotNull(result);
        assertEquals(responseUserDto, result);

        verify(userRepository).findUserById(userId);
        verify(userRepository).existsByLogin("jane.smith");

        assertEquals("Jane", testUser.getFirstName());
        assertEquals("Smith", testUser.getLastName());
        assertEquals("jane.smith", testUser.getLogin());
        assertEquals("newRawPassword456", testUser.getPassword());
        assertEquals(List.of(Roles.USER, Roles.ADMIN), testUser.getRoles());

        verify(userMapper).toResponseUserDto(testUser);
    }

    @Test
    void updateUser_ShouldUpdateOnlyProvidedFields_WhenSomeFieldsAreNull() {
        Long userId = 1L;
        UpdateUserDto partialUpdateDto = new UpdateUserDto("Jane", null, null, null,
                null);

        when(userRepository.findUserById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.toResponseUserDto(any(User.class))).thenReturn(responseUserDto);

        ResponseUserDto result = userService.updateUser(userId, partialUpdateDto);

        assertNotNull(result);

        verify(userRepository).findUserById(userId);
        verify(userRepository, never()).existsByLogin(anyString());

        assertEquals("Jane", testUser.getFirstName());
        assertEquals("Doe", testUser.getLastName());
        assertEquals("john.doe", testUser.getLogin());
        assertEquals("encodedPassword123", testUser.getPassword());
        assertEquals(List.of(Roles.USER), testUser.getRoles());
    }

    @Test
    void updateUser_ShouldThrowDuplicateLoginException_WhenNewLoginAlreadyExists() {
        Long userId = 1L;
        UpdateUserDto duplicateLoginDto = new UpdateUserDto("Jane", "Smith", "existing.user",
                "newPassword", List.of(Roles.USER));

        when(userRepository.findUserById(userId)).thenReturn(Optional.of(testUser));
        when(userRepository.existsByLogin("existing.user")).thenReturn(true);

        assertThrows(DuplicateLoginException.class, () -> {
            userService.updateUser(userId, duplicateLoginDto);
        });

        verify(userRepository).findUserById(userId);
        verify(userRepository).existsByLogin("existing.user");
        verify(userMapper, never()).toResponseUserDto(any());
    }

    @Test
    void updateUser_ShouldAllowUpdatingToSameLogin_WhenLoginDoesNotChange() {
        Long userId = 1L;
        UpdateUserDto sameLoginDto = new UpdateUserDto("Jane", "Smith", "john.doe",
                "newPassword", List.of(Roles.USER));

        when(userRepository.findUserById(userId)).thenReturn(Optional.of(testUser));
        when(userMapper.toResponseUserDto(any(User.class))).thenReturn(responseUserDto);

        ResponseUserDto result = userService.updateUser(userId, sameLoginDto);

        assertNotNull(result);
        verify(userRepository).findUserById(userId);
        verify(userRepository, never()).existsByLogin(anyString());
        verify(userMapper).toResponseUserDto(testUser);
    }

    @Test
    void updateUser_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;
        when(userRepository.findUserById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.updateUser(userId, updateUserDto);
        });

        verify(userRepository).findUserById(userId);
        verify(userRepository, never()).existsByLogin(anyString());
        verify(userMapper, never()).toResponseUserDto(any());
    }

    @Test
    void delete_ShouldDeleteUser_WhenUserExists() {
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(true);
        doNothing().when(userRepository).deleteById(userId);

        userService.delete(userId);

        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void delete_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> {
            userService.delete(userId);
        });

        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(anyLong());
    }

    @Test
    void findUserById_ShouldReturnUser_WhenUserExists() {
        Long userId = 1L;
        when(userRepository.findUserById(userId)).thenReturn(Optional.of(testUser));

        User result = userService.findUserById(userId);

        assertNotNull(result);
        assertEquals(testUser, result);
        assertEquals(userId, result.getId());
        verify(userRepository).findUserById(userId);
    }

    @Test
    void findUserById_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        Long userId = 999L;
        when(userRepository.findUserById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.findUserById(userId);
        });

        verify(userRepository).findUserById(userId);
    }

    @Test
    void findByLogin_ShouldReturnUser_WhenUserExists() {
        String login = "john.doe";
        when(userRepository.findByLogin(login)).thenReturn(Optional.of(testUser));

        User result = userService.findByLogin(login);

        assertNotNull(result);
        assertEquals(testUser, result);
        assertEquals(login, result.getLogin());
        verify(userRepository).findByLogin(login);
    }

    @Test
    void findByLogin_ShouldThrowUserNotFoundException_WhenUserDoesNotExist() {
        String login = "nonexistent.user";
        when(userRepository.findByLogin(login)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.findByLogin(login);
        });

        verify(userRepository).findByLogin(login);
    }
}