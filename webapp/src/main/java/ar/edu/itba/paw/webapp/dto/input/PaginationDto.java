package ar.edu.itba.paw.webapp.dto.input;

import javax.validation.constraints.Min;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.QueryParam;

import lombok.Getter;

@Getter
public class PaginationDto {
    @Min(0)
    @DefaultValue("0")
    @QueryParam("start")
    private int start;

    @Min(1)
    @DefaultValue("10")
    @QueryParam("limit")
    private int limit;
}
