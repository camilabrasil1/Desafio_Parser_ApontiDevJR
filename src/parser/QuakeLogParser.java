package parser;
import model.GameMatch;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuakeLogParser {

    private static final Pattern KILL_PATTERN = Pattern.compile(
            "Kill:\\s+\\d+\\s+\\d+\\s+\\d+:\\s+(?<killer>.+?)\\s+killed\\s+(?<victim>.+?)\\s+by\\s+(?<means>MOD_[A-Z_]+)"
    );
    private static final Pattern USER_INFO_PATTERN =Pattern.compile(
            "ClientUserinfoChanged:\\s+\\d+\\s+n\\\\(?<player>[^\\\\]+)"
    );

    public List<GameMatch> parse(Path logFilePath) throws IOException{
        List<GameMatch> matches = new ArrayList<>();
        GameMatch currentMatch = null;
        int matchCounter = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(logFilePath.toFile()))){
            String line;
            while ((line = reader.readLine()) != null){
                line = line.trim();

                //inicia jogo
                if (line.contains("InitGame:")) {
                    currentMatch = new GameMatch(++matchCounter);
                    matches.add(currentMatch);
                    continue;
                }

                //se não tem partida, pula
                if (currentMatch == null) continue;

                //eventos da partida atual
                processLineEvent(line, currentMatch);
            }
        }
        return matches;
    }

    //metodo auxiliar: interpreta o conteudo da linnha
    private void processLineEvent(String line, GameMatch match){
        if (tryAddPlayer(line, match)) return;
        tryRecordKill(line, match);
    }

    private boolean tryAddPlayer(String line, GameMatch match){
        Matcher matcher = USER_INFO_PATTERN.matcher(line);
        if (matcher.find()){
            match.addPlayer(matcher.group("player"));
            return true;
        }
        return false;
    }

    private void tryRecordKill(String line, GameMatch match){
        Matcher matcher = KILL_PATTERN.matcher(line);
        if (matcher.find()){
            match.recordKill(
                    matcher.group("killer"),
                    matcher.group("victim"),
                    matcher.group("means")
            );
        }
    }
}
