package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.persistence.IUserRepository;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class FakeUserRepositoryImpl implements IUserRepository {
    private long NEXT_ID = 1;
    private final List<UserEntity> savedUsers;

    public FakeUserRepositoryImpl() {
        this.savedUsers = new ArrayList<>();
    }

    @Override
    public Optional<UserEntity> findById(Long userId) {
        return this.savedUsers.stream()
                .filter(UserEntity -> UserEntity.getId().equals(userId))
                .findFirst();
    }

    @Override
    public UserEntity save(UserEntity user) {
        if (user.getId() == null) {
            user.setId(NEXT_ID);
            NEXT_ID++;
            this.savedUsers.add(user);
        }
        return user;
    }

    @Override
    public void update(UserEntity user) {
        Optional<UserEntity> existingUserOpt = findById(user.getId());

        if (existingUserOpt.isPresent()) {
            UserEntity existingUser = existingUserOpt.get();

            // Only update non-null fields
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                existingUser.setEmail(user.getEmail());
            }
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                existingUser.setPassword(user.getPassword());
            }
            if (user.getRole() != null) {
                existingUser.setRole(user.getRole());
            }
        } else {
            throw new IllegalArgumentException("User not found");
        }

    }

}
