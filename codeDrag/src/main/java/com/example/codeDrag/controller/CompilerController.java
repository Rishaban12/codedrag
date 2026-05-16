package com.example.codeDrag.controller;

import com.example.codeDrag.Service.CompilerService;
import com.example.codeDrag.model.CompileRequest;
import com.example.codeDrag.model.CompileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/code")
@CrossOrigin("*")
public class CompilerController {

    @Autowired
    private CompilerService compilerService;

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Compiler is running");
    }

    @PostMapping("/compile")
    public ResponseEntity<CompileResponse> compile(@RequestBody CompileRequest compileRequest) {
        if(compileRequest.getCode() == null || compileRequest.getCode().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new CompileResponse("", "Code cannot be empty", 0, "error"));
        }
        CompileResponse response = compilerService.compileAndRun(compileRequest);
        return ResponseEntity.ok(response);
    }
}
