package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.RoleEntity;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EntityScan(basePackages = "fontys.sem3.individual.backend.persistence.entity")
class IUserRepositoryTest {

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void contextLoads() {
        assertNotNull(userRepository);
        assertNotNull(entityManager);
    }
    @Test
    void saveUser_shouldPersistUserCorrectly() {
        // Arrange
        UserEntity user = UserEntity.builder()
                .email("test@example.com")
                .password("password123")
                .role(RoleEntity.USER)
                .build();

        // Act
        UserEntity savedUser = userRepository.save(user);

        // Assert
        assertNotNull(savedUser.getId());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals(RoleEntity.USER, savedUser.getRole());
    }

    @Test
    void findByEmail_shouldReturnUser_whenUserExists() {
        // Arrange
        UserEntity user = UserEntity.builder()
                .email("find@example.com")
                .password("password123")
                .role(RoleEntity.USER)
                .build();
        userRepository.save(user);

        // Act
        Optional<UserEntity> foundUser = userRepository.getUserByEmail("find@example.com");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("find@example.com", foundUser.get().getEmail());
    }

    @Test
    void findByEmail_shouldReturnEmpty_whenUserDoesNotExist() {
        // Act
        Optional<UserEntity> foundUser = userRepository.getUserByEmail("nonexistent@example.com");

        // Assert
        assertFalse(foundUser.isPresent());
    }

    @Test
    void findById_shouldReturnUser_whenUserExists() {
        // Arrange
        UserEntity user = UserEntity.builder()
                .email("idtest@example.com")
                .password("password123")
                .role(RoleEntity.ADMIN)
                .build();
        UserEntity savedUser = userRepository.save(user);

        // Act
        Optional<UserEntity> foundUser = userRepository.findById(savedUser.getId());

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals(RoleEntity.ADMIN, foundUser.get().getRole());
    }
}