package dev.practice;

import com.jayway.jsonpath.JsonPath;
import demo.v2.TradeReadV2Controller;
import dev.practice.entity.Trade;
import dev.practice.repository.TradeRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:contracttest")
@AutoConfigureMockMvc
@Import(TradeReadV2Controller.class)
class VersionContractTest {
    @Autowired MockMvc api;
    @Autowired TradeRepository trades;

    @Test
    void sameRowTwoRepresentations() throws Exception {
        String result = api.perform(post("/api/v1/trades").contentType("application/json")
                .content("""
                  {"symbol":"INFY","side":"BUY","quantity":100,"price":1500.25}
                  """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(result,"$.id")).longValue();

        api.perform(get("/api/v1/trades/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").isNumber())
                .andExpect(jsonPath("$.price").value(1500.25))
                .andExpect(jsonPath("$.unitPrice").doesNotExist())
                .andExpect(jsonPath("$.rowVersion").doesNotExist());

        api.perform(get("/api/v2/trades/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitPrice").value("1500.2500"))
                .andExpect(jsonPath("$.price").doesNotExist())
                .andExpect(jsonPath("$.rowVersion").doesNotExist());
    }

    @Test
    void staleEntityCannotOverwriteACommittedAmendment() {
        long id = trades.save(new Trade("INFY", Trade.Side.BUY, 100, BigDecimal.TEN)).getId();
        Trade first = trades.findById(id).orElseThrow();
        Trade stale = trades.findById(id).orElseThrow();
        first.changePrice(new BigDecimal("11"));
        trades.saveAndFlush(first);
        stale.changePrice(new BigDecimal("12"));
        assertThrows(OptimisticLockingFailureException.class, () -> trades.saveAndFlush(stale));
        assertEquals(0, new BigDecimal("11").compareTo(trades.findById(id).orElseThrow().getPrice()));
    }
}
