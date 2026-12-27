package dev.practice.controller.v1;

import dev.practice.dto.v1.ChangePriceRequest;
import dev.practice.dto.v1.CreateTradeRequest;
import dev.practice.dto.v1.TradeResponse;
import dev.practice.mapper.v1.TradeMapper;
import dev.practice.service.TradeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestController
@RequestMapping("/api/v1/trades")
public class TradeController {
    private final TradeService service;

    public TradeController(TradeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public TradeResponse book(@Valid @RequestBody CreateTradeRequest request) {
        var trade = service.book(TradeMapper.toCommand(request));
        return TradeMapper.toResponse(trade);
    }

    @GetMapping("/{id}")
    public TradeResponse get(@PathVariable long id) {
        return TradeMapper.toResponse(service.get(id));
    }

    @PatchMapping("/{id}")
    public TradeResponse amend(@PathVariable long id, @Valid @RequestBody ChangePriceRequest request) {
        return TradeMapper.toResponse(service.amend(id, request.price()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void cancel(@PathVariable long id) {
        service.cancel(id);
    }
}
