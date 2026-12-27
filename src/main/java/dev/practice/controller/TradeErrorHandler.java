package dev.practice.controller;

import dev.practice.business.TradeRules;
import dev.practice.exception.TradeNotFound;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class TradeErrorHandler {
    @ExceptionHandler(TradeNotFound.class)
    public ProblemDetail missing(TradeNotFound ex) {
        return ProblemDetail.forStatusAndDetail(NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(TradeRules.InvalidTrade.class)
    public ProblemDetail invalid(TradeRules.InvalidTrade ex) {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(TradeRules.CancelledTrade.class)
    public ProblemDetail cancelled() {
        return ProblemDetail.forStatusAndDetail(CONFLICT, "A cancelled trade cannot be amended");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail concurrentEdit() {
        return ProblemDetail.forStatusAndDetail(CONFLICT, "Trade changed. Refresh before retrying");
    }
}
