package com.example.codeDrag.Service;

import com.example.codeDrag.model.CompileRequest;
import com.example.codeDrag.model.CompileResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Service
public class CompilerService {

    private static Logger logger = LoggerFactory.getLogger(CompilerService.class);
    private static final int TIMEOUT=10;

    public CompileResponse compileAndRun(CompileRequest compileRequest) {
        String code=compileRequest.getCode();
        String stdin=compileRequest.getStdin()!=null?compileRequest.getStdin():"";
        long start=System.currentTimeMillis();

        try{
            return runJava(code,stdin,start);
        } catch (Exception e) {
            return new CompileResponse("", "Internal Error: "+e.getMessage(), 0, "error");
        }
    }

    private CompileResponse runJava(String code, String stdin, long start) throws Exception {

        String className = extractClassName(code);
        if(className==null) {
            return new CompileResponse("", "No public class found", 0, "error");
        }

        Path temp= Files.createTempDirectory("codeDrag");


        File javaFile=new File(temp.toFile(), className+".java");
        javaFile.deleteOnExit();
        Files.writeString(javaFile.toPath(), code);


        ProcessBuilder pb=new ProcessBuilder("javac", javaFile.getAbsolutePath());
        pb.directory(temp.toFile());
        pb.redirectErrorStream(true);

        Process compileProcess=pb.start();

        String compileOutput=new String(compileProcess.getInputStream().readAllBytes());
        compileProcess.waitFor(TIMEOUT, TimeUnit.SECONDS);


        if (compileProcess.exitValue() != 0) {
            long elapsed = System.currentTimeMillis() - start;
            return new CompileResponse("", compileOutput, elapsed, "error");
        }


        ProcessBuilder runPb = new ProcessBuilder(
                "java", "-cp", temp.toString(), className
        );

        Process runProcess = runPb.start();


        if (!stdin.isEmpty()) {
            try (OutputStream os = runProcess.getOutputStream()) {
                os.write(stdin.getBytes());
                os.flush();
            }
        }


        String output = new String(runProcess.getInputStream().readAllBytes());
        String error  = new String(runProcess.getErrorStream().readAllBytes());


        boolean finished = runProcess.waitFor(TIMEOUT, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - start;

        if (!finished) {
            runProcess.destroyForcibly();
            return new CompileResponse("", "Time limit exceeded (10s)", elapsed, "timeout");
        }

        String status = (runProcess.exitValue() == 0) ? "success" : "error";
        return new CompileResponse(output, error, elapsed, status);
    }


    private String extractClassName(String code) {
        for (String line : code.split("\n")) {
            line = line.trim();
            if (line.startsWith("public class ")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 3) {
                    return parts[2].replace("{", "").trim();
                }
            }
        }
        return null;
    }
}
