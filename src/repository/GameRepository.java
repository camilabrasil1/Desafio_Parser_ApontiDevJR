package repository;

import model.GameMatch;

import java.util.*;

public class GameRepository {
    private final Map<Integer, GameMatch> games = new LinkedHashMap<>();

    public void saveAll(List<GameMatch> matches) {
        int id = 1;
        for (GameMatch match : matches) {
            games.put(id++, match);
        }
    }
    public void seveAll(List<GameMatch> matches) {
        int id = 1;
        for (GameMatch match : matches){
            games.put(id++, match);
        }
    }

    public Map<Integer, GameMatch> findAll(){
        return games;
    }

    public Optional<GameMatch> findById(int id){
        return Optional.ofNullable(games.get(id));
    }

}
