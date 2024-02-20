package ch.postfinance.ccyp.testbackend.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MultiSeries {
    private String name;
    private List<SingleSeries> series;
}
