package demo.v2;

import dev.practice.service.TradeService;
import org.springframework.web.bind.annotation.*;

// This controller is imported only by VersionContractTest.
@RestController
@RequestMapping("/api/v2/trades")
public class TradeReadV2Controller {
    private final TradeService service;

    public TradeReadV2Controller(TradeService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public TradeResponseV2 get(@PathVariable long id) {
        return TradeMapperV2.toResponse(service.get(id));
    }
}
