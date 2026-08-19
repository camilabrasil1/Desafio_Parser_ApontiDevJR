import model.GameMatch;
import parser.QuakeLogParser;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args){
        Path logFilePath = Paths.get("games.log");
        QuakeLogParser parser = new QuakeLogParser();

        try {

            //Processa e recebe lista de partidas
            List<GameMatch> matches = parser.parse(logFilePath);

            System.out.println("========================================");
            System.out.println("      RELATÓRIO DE PARTIDAS DO QUAKE    ");
            System.out.println("========================================\n");

            for (GameMatch match: matches) {
                System.out.println(match);
                System.out.println("----------------------------------------");

                System.out.println(match);
                System.out.println("----------------------------------------");
            }

            System.out.printf("%nTotal de partidas encontradas: %d%n", matches.size());

            }catch (Exception e) {
            System.err.println("Erro ao processar o log: " + e.getMessage());
            e.printStackTrace();

        }
    }
}
