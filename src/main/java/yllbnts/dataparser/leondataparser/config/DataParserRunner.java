package yllbnts.dataparser.leondataparser.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import yllbnts.dataparser.leondataparser.client.LeonClient;
import yllbnts.dataparser.leondataparser.dto.PreMatchResult;
import yllbnts.dataparser.leondataparser.service.MatchProcessingService;
import yllbnts.dataparser.leondataparser.service.SportsMatcher;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * @author yelyzavetalubenets
 **/
@Component
@RequiredArgsConstructor
public class DataParserRunner implements ApplicationRunner {
    private final LeonClient leonClient;
    private final MatchProcessingService sportsService;
    private final SportsMatcher sportsMatcher;

    @Override
    public void run(ApplicationArguments args) {
        final Executor executor = Executors.newFixedThreadPool(3);
        CompletableFuture<List<PreMatchResult>> preMatchParserFutures = CompletableFuture
                .supplyAsync(() -> leonClient.getSports().stream().filter(sportsMatcher.sportFilter()).toList(), executor)
                .thenApplyAsync(sports -> sportsService.processSport(sports, executor));

        List<PreMatchResult> preMatchResults = preMatchParserFutures.join();
        preMatchResults.forEach(System.out::println);
    }
}
