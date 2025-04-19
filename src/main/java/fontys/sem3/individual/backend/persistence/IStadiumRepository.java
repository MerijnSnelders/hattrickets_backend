package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;

import java.util.Optional;

public interface IStadiumRepository {
    Optional<StadiumEntity> getStadiumById(Long id);
    Optional<StadiumEntity> getStadiumByApiId(Long apiId);
    void saveStadium(StadiumEntity stadium);
}
