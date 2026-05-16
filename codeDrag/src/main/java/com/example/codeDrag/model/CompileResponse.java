package com.example.codeDrag.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompileResponse {

    private String output;
    private String error;
    private long executionTime;
    private String status;

}
