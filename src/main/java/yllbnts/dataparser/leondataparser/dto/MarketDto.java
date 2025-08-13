package yllbnts.dataparser.leondataparser.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author yelyzavetalubenets
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MarketDto {
    private String name;
    private List<RunnerDto> runners;
}
