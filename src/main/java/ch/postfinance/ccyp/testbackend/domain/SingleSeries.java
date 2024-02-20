package ch.postfinance.ccyp.testbackend.domain;

import lombok.Data;

@Data
public class SingleSeries {
     private String name;
     private Integer value;

     public SingleSeries(String name, Integer value) {
          this.name = name;
          this.value = value;
     }

     public SingleSeries() {}
}
