package yllbnts.dataparser.leondataparser.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import yllbnts.dataparser.leondataparser.client.LeonClient;
import yllbnts.dataparser.leondataparser.dto.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static yllbnts.dataparser.leondataparser.util.DateTimeUtil.formatUtc;

/**
 * @author yelyzavetalubenets
 **/
@Service
@RequiredArgsConstructor
public class MatchProcessingService {

    public static final int MAX_MATCHES_PER_LEAGUE = 2;
    private final LeonClient leonClient;
    private final SportsMatcher sportsMatcher;


    public List<PreMatchResult> processSport(final List<SportDto> sports, final Executor executor) {
        List<CompletableFuture<List<PreMatchResult>>> sportFutures = sports.stream()
                .map(sport -> CompletableFuture.supplyAsync(() -> processSport(sport, executor), executor))
                .toList();


        return sportFutures.stream()
                .flatMap(future -> future.join().stream())
                .toList();
    }

    private List<PreMatchResult> processSport(final SportDto sport, final Executor executor) {
        if (sport.getRegions() == null) {
            return List.of();
        }

        List<LeagueDto> leagues = sport.getRegions().stream()
                .filter(Objects::nonNull)
                .flatMap(region -> region.getLeagues() != null ? region.getLeagues().stream() : Stream.empty())
                .filter(Objects::nonNull)
                .filter(league -> league.getId() != null)
                .filter(sportsMatcher.leagueFilter())
                .toList();

        List<Long> leagueIds = leagues.stream().map(LeagueDto::getId).toList();


        Executor ioExecutor = Executors.newFixedThreadPool(3);
        List<EventDto> events = leonClient
                .getEventsByLeagues(leagueIds, ioExecutor);

        List<PreMatchResult> base = toResultsPerLeagueLimited(sport.getName(), events);

        Map<Long, CompletableFuture<List<MarketDto>>> marketFutures = base.stream()
                .collect(Collectors.toMap(PreMatchResult::getMatchId, r ->
                        CompletableFuture.supplyAsync(() -> leonClient.getEventDetails(r.getMatchId()).getMarkets(), ioExecutor)
                                .orTimeout(3, TimeUnit.SECONDS)
                                .exceptionally(ex -> {
                                    return List.of();
                                })
                ));

        return base.stream()
                .map(r -> new PreMatchResult(
                        r.getSport(), r.getLeagueName(), r.getMatchName(), r.getStartDate(), r.getMatchId(),
                        marketFutures.get(r.getMatchId()).join()))
                .toList();
    }

    private List<PreMatchResult> toResultsPerLeagueLimited(final String sport, final List<EventDto> events) {
        return events.stream()
                .filter(Objects::nonNull)
                .filter(sportsMatcher.eventFilter())
                .collect(Collectors.groupingBy(e -> e.getLeague().getId()))
                .values().stream()
                .flatMap(group -> group.stream()
                        .sorted(Comparator.comparingLong(EventDto::getKickoff))
                        .limit(MAX_MATCHES_PER_LEAGUE))
                .map(event -> {
                    final PreMatchResult preMatchResult = new PreMatchResult();
                    preMatchResult.setSport(sport);
                    preMatchResult.setLeagueName(event.getLeague().getName());
                    preMatchResult.setMatchName(event.getName());
                    preMatchResult.setStartDate(formatUtc(event.getKickoff()));
                    preMatchResult.setMatchId(event.getId());

                    return preMatchResult;
                })
                .toList();
    }
}
