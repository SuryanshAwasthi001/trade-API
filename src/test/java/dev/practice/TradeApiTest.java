package dev.practice;

import com.jayway.jsonpath.JsonPath;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// These checks use only HTTP and the supplied Spring entry point.
// Each test books its own trade where necessary. Test data stays in the test process.
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TradeApiTest {
    @Autowired MockMvc api;

    static final String JSON = """
        {"symbol":"INFY","side":"BUY","quantity":100,"price":1500.25}
        """;
    static final String[] labels = {
        "Reject invalid input", "Book a trade", "Read back the generated ID",
        "Handle a missing trade", "Save a price change", "Cancel and block later changes"
    };
    static final String[] tips = {
        "Check POST /api/v1/trades, @Valid on the body, @NotNull and @Positive.",
        "Return 201 with a generated numeric id and status BOOKED.",
        "Read the saved row by its real ID. Return all business fields.",
        "Map GET /api/v1/trades/{id}. A 404 from an unmapped route does not count.",
        "Check PATCH, the request body and the transaction. Read the row again.",
        "Return 204 twice. Reject a later PATCH with 409. Keep the row and price."
    };
    static final boolean[] passed = new boolean[labels.length];

    private ResultActions book(String body) throws Exception {
        return api.perform(post("/api/v1/trades").contentType("application/json").content(body));
    }

    private long create() throws Exception {
        String response = book(JSON)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.status").value("BOOKED"))
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private ResultActions price(long id, String value) throws Exception {
        return api.perform(patch("/api/v1/trades/{id}", id).contentType("application/json")
            .content("{\"price\":" + value + "}"));
    }

    @Test @Order(1)
    void rejectInvalidInput() throws Exception {
        book(JSON.replace("100,", "0,")).andExpect(status().isBadRequest());
        book(JSON.replace("1500.25", "-1")).andExpect(status().isBadRequest());
        book(JSON.replace("INFY", "   ")).andExpect(status().isBadRequest());
        book(JSON.replace("BUY", "HOLD")).andExpect(status().isBadRequest());
        book(JSON.replace("100,", "null,")).andExpect(status().isBadRequest());
        book(JSON.replace("1500.25", "1500.25355")).andExpect(status().isBadRequest());
        passed[0] = true;
    }

    @Test @Order(2)
    void bookTrade() throws Exception {
        long id = create();
        assertNotEquals(id, create(), "Two new trades need distinct IDs");
        passed[1] = true;
    }

    @Test @Order(3)
    void readBackTrade() throws Exception {
        long id = create();
        api.perform(get("/api/v1/trades/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.equalTo(id), Long.class))
            .andExpect(jsonPath("$.symbol").value("INFY"))
            .andExpect(jsonPath("$.side").value("BUY"))
            .andExpect(jsonPath("$.quantity").value(100))
            .andExpect(jsonPath("$.price").value(1500.25))
            .andExpect(jsonPath("$.status").value("BOOKED"));
        passed[2] = true;
    }

    @Test @Order(4)
    void missingTradeIsHandled() throws Exception {
        api.perform(get("/api/v1/trades/99999999"))
            .andExpect(r -> assertInstanceOf(HandlerMethod.class, r.getHandler(),
                "The request must reach a mapped controller method"))
            .andExpect(status().isNotFound());
        passed[3] = true;
    }

    @Test @Order(5)
    void priceChangeSurvivesReadBack() throws Exception {
        long id = create();
        price(id, "1510.25").andExpect(status().isOk())
            .andExpect(jsonPath("$.price").value(1510.25));
        price(id, "0").andExpect(status().isBadRequest());
        api.perform(get("/api/v1/trades/{id}", id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.price").value(1510.25))
            .andExpect(jsonPath("$.quantity").value(100))
            .andExpect(jsonPath("$.status").value("BOOKED"));
        passed[4] = true;
    }

    @Test @Order(6)
    void cancelledTradeRemainsReadableAndFinal() throws Exception {
        long id = create();
        api.perform(delete("/api/v1/trades/{id}", id)).andExpect(status().isNoContent());
        api.perform(delete("/api/v1/trades/{id}", id)).andExpect(status().isNoContent());
        price(id, "1600").andExpect(status().isConflict());
        api.perform(get("/api/v1/trades/{id}", id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"))
            .andExpect(jsonPath("$.price").value(1500.25));
        passed[5] = true;
    }

    @AfterAll
    static void report() throws Exception {
        StringBuilder rows = new StringBuilder();
        int done = 0;
        String next = null;
        for (int i = 0; i < labels.length; i++) {
            if (passed[i]) done++;
            else if (next == null) next = tips[i];
            rows.append(passed[i] ? "[PASS] " : "[    ] ").append(i+1)
                .append("  ").append(labels[i]).append(System.lineSeparator());
        }
        String result = "Trade drill  " + done + "/6" + System.lineSeparator() + rows
            + (next == null ? "Next  Demo the final trade and explain the audit change." : "Next  " + next)
            + System.lineSeparator();
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "trade-progress.txt"), result);
        System.out.print(result);
    }
}
