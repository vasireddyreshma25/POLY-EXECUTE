package com.polyexecute;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.polyexecute.model.ExecutionRequest;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:polyexec_test;DB_CLOSE_DELAY=-1",
        "polyexecute.execution.timeout-seconds=4"
})
class CodeExecutionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listsAllFiveLanguages() throws Exception {
        mockMvc.perform(get("/api/languages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void executesCSuccessfullyWithStdin() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("c");
        req.setSourceCode("""
                #include <stdio.h>
                int main(void) {
                    int a, b;
                    scanf("%d %d", &a, &b);
                    printf("C Sum=%d\\n", a + b);
                    return 0;
                }
                """);
        req.setStdinInput("14 28");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.stdout").value("C Sum=42\n"));
    }

    @Test
    void executesCppSuccessfullyWithStdin() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("cpp");
        req.setSourceCode("""
                #include <iostream>
                #include <string>
                int main() {
                    std::string s;
                    std::getline(std::cin, s);
                    std::cout << "CPP:" << s << "\\n";
                    return 0;
                }
                """);
        req.setStdinInput("PolyExecute");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.stdout").value("CPP:PolyExecute\n"));
    }

    @Test
    void executesJavaAndRecordsHistory() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("java");
        req.setSourceCode("""
                import java.util.Scanner;
                public class Main {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        System.out.println("Hi " + sc.nextLine());
                    }
                }
                """);
        req.setStdinInput("PolyExecute");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.stdout").value("Hi PolyExecute\n"));

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].language").value("java"))
                .andExpect(jsonPath("$[0].success").value(true));
    }

    @Test
    void executesPythonSuccessfullyWithStdin() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("python");
        req.setSourceCode("""
                import sys
                val = int(sys.stdin.read().strip())
                print(val * val)
                """);
        req.setStdinInput("9");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.stdout").value("81\n"));
    }

    @Test
    void executesJavaScriptSuccessfullyWithStdin() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("javascript");
        req.setSourceCode("""
                const fs = require("fs");
                const txt = fs.readFileSync(0, "utf8").trim();
                console.log(txt.toUpperCase());
                """);
        req.setStdinInput("poly");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.stdout").value("POLY\n"));
    }

    @Test
    void reportsJavaCompilationError() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("java");
        req.setSourceCode("public class Main { public static void main(String[] args) { int x = ; } }");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value("COMPILATION_ERROR"));
    }

    @Test
    void reportsPythonRuntimeError() throws Exception {
        ExecutionRequest req = new ExecutionRequest();
        req.setLanguage("python");
        req.setSourceCode("print(1 / 0)");

        mockMvc.perform(post("/api/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value("RUNTIME_ERROR"));
    }
}
