import model.GameMatch;
import model.MeansOfDeathReport;
import parser.QuakeLogParser;
import model.PlayerScore;
import repository.GameRepository;
import service.ApiServer;
import service.GameStatistics;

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
            }

            //calcula e imprime ranking geral
            List<PlayerScore> ranking = GameStatistics.calculateGlobalRanking(matches);

            System.out.println("\n========================================");
            System.out.println("       RANKING GERAL DE JOGADORES       ");
            System.out.println("========================================");

            int posicao = 1;
            for (PlayerScore score : ranking) {
                System.out.printf("%2dº Lugar: %-20s | %d kills%n",
                        posicao++,
                        score.playerName(),
                        score.totalKills());
            }
            System.out.println("========================================\n");

            List<MeansOfDeathReport> deathCauses = GameStatistics.calculateGlobalMeansOfDeath(matches);

            System.out.println("========================================");
            System.out.println("      CAUSAS DE MORTE ACUMULADAS        ");
            System.out.println("========================================");

            for (MeansOfDeathReport item : deathCauses) {
                System.out.printf("• %-25s : %d mortes%n", item.means(), item.count());
            }
            System.out.println("========================================\n");
            System.out.printf("%nTotal de partidas encontradas: %d%n", matches.size());

            //Iniciando API
            GameRepository repository = new GameRepository();
            repository.saveAll(matches);

            ApiServer server = new ApiServer(repository);
            server.start(8080);

            // Mantém a aplicação ativa aguardando requisições HTTP
            System.out.println("Servidor ativo. Pressione ENTER no console para encerrar...");
            System.in.read();
            }catch (Exception e) {
            System.err.println("Erro ao processar o log: " + e.getMessage());
            e.printStackTrace();

        }
    }
}
