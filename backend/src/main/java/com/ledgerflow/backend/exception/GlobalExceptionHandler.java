package com.ledgerflow.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {
@ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException notFoundException, HttpServletRequest httpServletRequest)
{
    ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
    problem.setDetail(notFoundException.getMessage());
    problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
    return problem;
}
    @ExceptionHandler(DuplicateException.class)
    public ProblemDetail handleDuplicate(DuplicateException duplicateException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(duplicateException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(LoginException.class)
    public ProblemDetail handleLogin(LoginException loginException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problem.setDetail(loginException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(SignupException.class)
    public ProblemDetail handleSignup(SignupException signupException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(signupException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException conflictException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(conflictException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(UnauthorizedAccessException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedAccessException unauthorizedAccessException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        problem.setDetail(unauthorizedAccessException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(DeletionRejectException.class)
    public ProblemDetail handleDeletion(DeletionRejectException deletionRejectException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(deletionRejectException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(FundingException.class)
    public ProblemDetail handleFunding(FundingException fundingException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(fundingException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(TransactionException.class)
    public ProblemDetail handleTransaction(TransactionException transactionException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setDetail(transactionException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleValidation(ConstraintViolationException validationException, HttpServletRequest httpServletRequest)
    {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setDetail(validationException.getMessage());
        problem.setInstance(URI.create(httpServletRequest.getRequestURI()));
        return problem;
    }
}
