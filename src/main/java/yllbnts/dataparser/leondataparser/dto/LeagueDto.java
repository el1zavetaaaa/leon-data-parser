package yllbnts.dataparser.leondataparser.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author yelyzavetalubenets
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LeagueDto {
    private Long id;
    private String name;
    private boolean top;
}
