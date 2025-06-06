package fontys.sem3.individual.backend.business;


import fontys.sem3.individual.backend.persistence.entity.MatchEntity;

public interface ISeatService {
    void generateSeatsForMatch(MatchEntity match);
}
