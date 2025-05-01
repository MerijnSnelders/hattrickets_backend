package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IStadiumRepository extends JpaRepository<StadiumEntity, Long> {
    //Optional<StadiumEntity> getStadiumById(Long id);
    Optional<StadiumEntity> getStadiumByApiId(Long apiId);
    //void saveStadium(StadiumEntity stadium);
}
