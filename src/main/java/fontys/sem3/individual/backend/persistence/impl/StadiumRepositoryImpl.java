package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.IStadiumJpaRepository;
import fontys.sem3.individual.backend.persistence.IStadiumRepository;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class StadiumRepositoryImpl implements IStadiumRepository {

    private final IStadiumJpaRepository jpaRepository;
    @Override
    public Optional<StadiumEntity> getStadiumById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<StadiumEntity> getStadiumByApiId(Long apiId) {
        return jpaRepository.findByApiId(apiId);
    }

    @Override
    public void saveStadium(StadiumEntity stadium) {
        jpaRepository.save(stadium);
    }
}
