package fontys.sem3.individual.backend.business;



import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.StadiumResponse;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;

public interface IStadiumService {
    StadiumResponse getStadiumById(Long id);
    StadiumResponse getStadiumByApiId(Long apiId);
    void saveStadium(StadiumEntity stadium);
    SearchStadiumResponse searchStadiums(String search, int page, int size);
}
